-- =====================================================================
-- MIGRACIÓN V2  (ejecutar DESPUÉS de schema.sql)
-- Agrega: perfil de alumno, código ligado al alumno, CRUD de materiales.
-- Se puede ejecutar más de una vez sin problemas.
-- =====================================================================

-- ---------- 1. Tabla de alumnos (perfil del alumno) -------------------
create table if not exists public.alumnos (
  id bigint generated always as identity primary key,
  identificador text not null unique,      -- ID / matrícula ficticia (ej: EST-001)
  nombre text not null,
  curso text not null,
  creado_por text not null,
  fecha_creacion timestamptz not null default now()
);

alter table public.alumnos enable row level security;
revoke all on public.alumnos from anon;
revoke insert, update, delete, truncate on public.alumnos from authenticated;

drop policy if exists "psicologo_lee_alumnos" on public.alumnos;
create policy "psicologo_lee_alumnos" on public.alumnos
  for select to authenticated using (public.es_psicologo());

-- ---------- 2. Cada aplicación queda ligada a un alumno ---------------
alter table public.aplicaciones
  add column if not exists alumno_id bigint references public.alumnos (id);

-- Alumnos de aplicaciones ya existentes
insert into public.alumnos (identificador, nombre, curso, creado_por)
select distinct on (upper(trim(a.id_estudiante)))
       upper(trim(a.id_estudiante)), 'Estudiante ' || upper(trim(a.id_estudiante)), a.curso, a.creada_por
  from public.aplicaciones a
 order by upper(trim(a.id_estudiante)), a.fecha_creacion desc
on conflict (identificador) do nothing;

update public.aplicaciones a
   set alumno_id = al.id
  from public.alumnos al
 where a.alumno_id is null and al.identificador = upper(trim(a.id_estudiante));

-- Alumnos de demostración (ficticios)
insert into public.alumnos (identificador, nombre, curso, creado_por) values
  ('EST-001', 'Camila Rojas (ficticia)', '3.° Básico A', 'Sistema'),
  ('EST-002', 'Matías Vera (ficticio)', '5.° Básico B', 'Sistema'),
  ('EST-003', 'Sofía Núñez (ficticia)', '7.° Básico A', 'Sistema')
on conflict (identificador) do nothing;

-- ---------- 3. Funciones antiguas que cambian de firma ---------------
drop function if exists public.crear_aplicacion(text, text, text);
drop function if exists public.estudiante_validar_codigo(text);
drop function if exists public.estudiante_iniciar(text);
drop function if exists public.estudiante_guardar_respuesta(text, int, int);
drop function if exists public.estudiante_finalizar(text, jsonb);

create or replace function public.normalizar_id(p text)
returns text
language sql
immutable
as $$ select upper(trim(coalesce(p, ''))) $$;

-- ---------- 4. Alumnos (psicólogo) -----------------------------------
create or replace function public.guardar_alumno(
  p_identificador text, p_nombre text, p_curso text, p_id bigint default null)
returns setof public.alumnos
language plpgsql
security definer
set search_path = public
as $$
declare
  v_ident text := public.normalizar_id(p_identificador);
  v_nombre text := trim(coalesce(p_nombre, ''));
  v_curso text := trim(coalesce(p_curso, ''));
  v_alu public.alumnos;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if v_ident = '' or v_nombre = '' or v_curso = '' then
    raise exception 'Completa identificador, nombre y curso' using errcode = '22023';
  end if;
  if exists (select 1 from public.alumnos where identificador = v_ident and id is distinct from p_id) then
    raise exception 'Ya existe un alumno con ese identificador' using errcode = '22023';
  end if;

  if p_id is null then
    insert into public.alumnos (identificador, nombre, curso, creado_por)
    values (v_ident, v_nombre, v_curso, public.nombre_psicologo())
    returning * into v_alu;
    perform public.registrar(public.nombre_psicologo(), 'Registró al alumno ' || v_ident);
  else
    update public.alumnos
       set identificador = v_ident, nombre = v_nombre, curso = v_curso
     where id = p_id
    returning * into v_alu;
    if not found then
      raise exception 'El alumno no existe' using errcode = '22023';
    end if;
    -- mantener sincronizadas sus aplicaciones (el código sigue sirviendo con el nuevo ID)
    update public.aplicaciones
       set id_estudiante = v_ident, curso = v_curso
     where alumno_id = p_id;
    perform public.registrar(public.nombre_psicologo(), 'Modificó el perfil del alumno ' || v_ident);
  end if;

  return next v_alu;
end;
$$;

create or replace function public.eliminar_alumno(p_id bigint)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_ident text;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if exists (select 1 from public.aplicaciones where alumno_id = p_id) then
    raise exception 'No se puede eliminar: el alumno tiene evaluaciones asignadas' using errcode = '22023';
  end if;
  delete from public.alumnos where id = p_id returning identificador into v_ident;
  if not found then
    raise exception 'El alumno no existe' using errcode = '22023';
  end if;
  perform public.registrar(public.nombre_psicologo(), 'Eliminó al alumno ' || v_ident);
end;
$$;

-- ---------- 5. Asignar evaluación al alumno (genera el código) -------
create or replace function public.crear_aplicacion(p_alumno_id bigint, p_instrumento_id text)
returns setof public.aplicaciones
language plpgsql
security definer
set search_path = public
as $$
declare
  v_inst public.instrumentos;
  v_alu public.alumnos;
  v_app public.aplicaciones;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;

  select * into v_alu from public.alumnos where id = p_alumno_id;
  if not found then
    raise exception 'El alumno no existe' using errcode = '22023';
  end if;

  select * into v_inst from public.instrumentos where id = p_instrumento_id;
  if not found
     or v_inst.estado <> 'DISPONIBLE'
     or not exists (select 1 from public.preguntas where instrumento_id = v_inst.id) then
    raise exception 'El instrumento no se puede asignar' using errcode = '22023';
  end if;

  insert into public.aplicaciones (id_estudiante, curso, instrumento_id, codigo, creada_por, alumno_id)
  values (v_alu.identificador, v_alu.curso, v_inst.id, public.generar_codigo(), public.nombre_psicologo(), v_alu.id)
  returning * into v_app;

  perform public.registrar(
    public.nombre_psicologo(),
    'Asignó "' || v_inst.nombre || '" al alumno ' || v_alu.identificador || ' (aplicación #' || v_app.id || ')'
  );

  return next v_app;
end;
$$;

-- ---------- 6. Materiales: crear / modificar / eliminar ---------------
create or replace function public.guardar_instrumento(
  p_nombre text, p_tipo text, p_descripcion text, p_rango_edad text, p_instrucciones text,
  p_minutos int, p_estado text, p_calcula_puntaje boolean, p_id text default null)
returns setof public.instrumentos
language plpgsql
security definer
set search_path = public
as $$
declare
  v_id text;
  v_nombre text := trim(coalesce(p_nombre, ''));
  v_calcula boolean := coalesce(p_calcula_puntaje, false);
  v_actual boolean;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if v_nombre = '' then
    raise exception 'El nombre del instrumento es obligatorio' using errcode = '22023';
  end if;
  if p_tipo not in ('CUESTIONARIO_EDUCATIVO', 'PRUEBA_PSICOMETRICA')
     or p_estado not in ('DISPONIBLE', 'NO_DISPONIBLE', 'PENDIENTE_AUTORIZACION') then
    raise exception 'Tipo o estado no válido' using errcode = '22023';
  end if;
  if coalesce(p_minutos, 0) < 0 or coalesce(p_minutos, 0) > 300 then
    raise exception 'Los minutos estimados deben estar entre 0 y 300' using errcode = '22023';
  end if;

  if p_id is null or trim(p_id) = '' then
    v_id := 'inst_' || substr(md5(random()::text || clock_timestamp()::text), 1, 8);
    insert into public.instrumentos
      (id, orden, nombre, tipo, descripcion, rango_edad, instrucciones, minutos_estimados, estado, calcula_puntaje)
    values
      (v_id, coalesce((select max(orden) from public.instrumentos), 0) + 1, v_nombre, p_tipo,
       trim(coalesce(p_descripcion, '')), trim(coalesce(p_rango_edad, '')),
       trim(coalesce(p_instrucciones, '')), coalesce(p_minutos, 0), p_estado, v_calcula);
    perform public.registrar(public.nombre_psicologo(), 'Creó el instrumento "' || v_nombre || '"');
  else
    v_id := p_id;
    select calcula_puntaje into v_actual from public.instrumentos where id = v_id;
    if not found then
      raise exception 'El instrumento no existe' using errcode = '22023';
    end if;
    if v_actual <> v_calcula and exists (
         select 1 from public.aplicaciones
          where instrumento_id = v_id and estado in ('FINALIZADA', 'REVISADA')) then
      raise exception 'Ya hay aplicaciones finalizadas: no se puede cambiar el cálculo de puntaje'
        using errcode = '22023';
    end if;
    update public.instrumentos
       set nombre = v_nombre, tipo = p_tipo,
           descripcion = trim(coalesce(p_descripcion, '')),
           rango_edad = trim(coalesce(p_rango_edad, '')),
           instrucciones = trim(coalesce(p_instrucciones, '')),
           minutos_estimados = coalesce(p_minutos, 0),
           estado = p_estado, calcula_puntaje = v_calcula
     where id = v_id;
    perform public.registrar(public.nombre_psicologo(), 'Modificó el instrumento "' || v_nombre || '"');
  end if;

  return query select * from public.instrumentos where id = v_id;
end;
$$;

create or replace function public.eliminar_instrumento(p_id text)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_nombre text;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if exists (select 1 from public.aplicaciones where instrumento_id = p_id) then
    raise exception 'No se puede eliminar: ya tiene aplicaciones. Márcalo como "No disponible".'
      using errcode = '22023';
  end if;
  delete from public.instrumentos where id = p_id returning nombre into v_nombre;
  if not found then
    raise exception 'El instrumento no existe' using errcode = '22023';
  end if;
  perform public.registrar(public.nombre_psicologo(), 'Eliminó el instrumento "' || v_nombre || '"');
end;
$$;

create or replace function public.guardar_pregunta(
  p_instrumento_id text, p_texto text, p_alternativas text[],
  p_numero int default null, p_correcta int default null)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_texto text := trim(coalesce(p_texto, ''));
  v_alt text[];
  v_n int;
  v_usado boolean;
  v_old public.preguntas;
  v_num int;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if not exists (select 1 from public.instrumentos where id = p_instrumento_id) then
    raise exception 'El instrumento no existe' using errcode = '22023';
  end if;
  if v_texto = '' then
    raise exception 'El enunciado de la pregunta es obligatorio' using errcode = '22023';
  end if;
  if p_alternativas is null or coalesce(array_length(p_alternativas, 1), 0) < 2
     or array_length(p_alternativas, 1) > 8 then
    raise exception 'Una pregunta debe tener entre 2 y 8 alternativas' using errcode = '22023';
  end if;
  if exists (select 1 from unnest(p_alternativas) as a where trim(coalesce(a, '')) = '') then
    raise exception 'Hay alternativas vacías' using errcode = '22023';
  end if;

  v_alt := array(select trim(t.a) from unnest(p_alternativas) with ordinality as t(a, n) order by t.n);
  v_n := array_length(v_alt, 1);
  if p_correcta is not null and (p_correcta < 0 or p_correcta >= v_n) then
    raise exception 'La alternativa correcta no es válida' using errcode = '22023';
  end if;

  v_usado := exists (
    select 1 from public.aplicaciones
     where instrumento_id = p_instrumento_id and estado in ('FINALIZADA', 'REVISADA'));

  if p_numero is null then
    if v_usado then
      raise exception 'El instrumento ya tiene aplicaciones finalizadas: no se pueden agregar preguntas'
        using errcode = '22023';
    end if;
    select coalesce(max(numero), 0) + 1 into v_num from public.preguntas where instrumento_id = p_instrumento_id;
    insert into public.preguntas (instrumento_id, numero, texto, alternativas, correcta)
    values (p_instrumento_id, v_num, v_texto, v_alt, p_correcta);
    perform public.registrar(public.nombre_psicologo(),
      'Agregó la pregunta ' || v_num || ' al instrumento ' || p_instrumento_id);
  else
    select * into v_old from public.preguntas
     where instrumento_id = p_instrumento_id and numero = p_numero;
    if not found then
      raise exception 'La pregunta no existe' using errcode = '22023';
    end if;
    if v_usado and (v_old.correcta is distinct from p_correcta
                    or array_length(v_old.alternativas, 1) <> v_n) then
      raise exception 'Ya hay aplicaciones finalizadas: solo puedes corregir el texto de la pregunta y de las alternativas'
        using errcode = '22023';
    end if;
    if exists (
         select 1 from public.respuestas r
           join public.aplicaciones a on a.id = r.aplicacion_id
          where a.instrumento_id = p_instrumento_id
            and r.pregunta_numero = p_numero and r.alternativa >= v_n) then
      raise exception 'Hay respuestas guardadas que usan alternativas que quieres quitar' using errcode = '22023';
    end if;
    update public.preguntas
       set texto = v_texto, alternativas = v_alt, correcta = p_correcta
     where id = v_old.id;
    perform public.registrar(public.nombre_psicologo(),
      'Modificó la pregunta ' || p_numero || ' del instrumento ' || p_instrumento_id);
  end if;
end;
$$;

create or replace function public.eliminar_pregunta(p_instrumento_id text, p_numero int)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if exists (
       select 1 from public.aplicaciones
        where instrumento_id = p_instrumento_id and estado in ('FINALIZADA', 'REVISADA')) then
    raise exception 'El instrumento ya tiene aplicaciones finalizadas: no se pueden eliminar preguntas'
      using errcode = '22023';
  end if;
  if exists (
       select 1 from public.respuestas r
         join public.aplicaciones a on a.id = r.aplicacion_id
        where a.instrumento_id = p_instrumento_id and r.pregunta_numero = p_numero) then
    raise exception 'Hay estudiantes con respuestas guardadas en esta pregunta' using errcode = '22023';
  end if;
  delete from public.preguntas where instrumento_id = p_instrumento_id and numero = p_numero;
  if not found then
    raise exception 'La pregunta no existe' using errcode = '22023';
  end if;
  perform public.registrar(public.nombre_psicologo(),
    'Eliminó la pregunta ' || p_numero || ' del instrumento ' || p_instrumento_id);
end;
$$;

-- ---------- 7. Flujo del alumno: el código debe corresponder a SU usuario
create or replace function public.estudiante_validar_codigo(p_codigo text, p_identificador text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_app public.aplicaciones;
  v_inst public.instrumentos;
begin
  select * into v_app from public.aplicaciones where codigo = upper(trim(p_codigo));
  if not found then
    return jsonb_build_object('resultado', 'NO_EXISTE');
  end if;
  if public.normalizar_id(v_app.id_estudiante) <> public.normalizar_id(p_identificador) then
    return jsonb_build_object('resultado', 'NO_COINCIDE');
  end if;
  if v_app.estado not in ('PENDIENTE', 'EN_DESARROLLO') then
    return jsonb_build_object('resultado', 'YA_USADO');
  end if;
  if now() - v_app.codigo_generado_en > interval '2 hours' then
    return jsonb_build_object('resultado', 'EXPIRADO');
  end if;

  select * into v_inst from public.instrumentos where id = v_app.instrumento_id;

  return jsonb_build_object(
    'resultado', 'VALIDO',
    'aplicacion', jsonb_build_object(
      'id', v_app.id,
      'id_estudiante', v_app.id_estudiante,
      'nombre', (select a.nombre from public.alumnos a where a.id = v_app.alumno_id),
      'curso', v_app.curso,
      'estado', v_app.estado
    ),
    'respuestas', coalesce(
      (select jsonb_object_agg(r.pregunta_numero::text, r.alternativa)
         from public.respuestas r where r.aplicacion_id = v_app.id),
      '{}'::jsonb
    ),
    'instrumento', jsonb_build_object(
      'id', v_inst.id,
      'nombre', v_inst.nombre,
      'tipo', v_inst.tipo,
      'descripcion', v_inst.descripcion,
      'rango_edad', v_inst.rango_edad,
      'estado', v_inst.estado,
      'calcula_puntaje', v_inst.calcula_puntaje,
      'instrucciones', v_inst.instrucciones,
      'minutos_estimados', v_inst.minutos_estimados,
      'preguntas', coalesce(
        (select jsonb_agg(
                  jsonb_build_object('numero', p.numero, 'texto', p.texto, 'alternativas', to_jsonb(p.alternativas))
                  order by p.numero)
           from public.preguntas p where p.instrumento_id = v_inst.id),
        '[]'::jsonb
      )
    )
  );
end;
$$;

create or replace function public.estudiante_iniciar(p_codigo text, p_identificador text)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_app public.aplicaciones;
begin
  update public.aplicaciones
     set estado = 'EN_DESARROLLO', fecha_inicio = now()
   where codigo = upper(trim(p_codigo))
     and public.normalizar_id(id_estudiante) = public.normalizar_id(p_identificador)
     and estado = 'PENDIENTE'
     and now() - codigo_generado_en <= interval '2 hours'
  returning * into v_app;

  if found then
    perform public.registrar('Estudiante ' || v_app.id_estudiante, 'Inició la aplicación #' || v_app.id);
  end if;
end;
$$;

create or replace function public.estudiante_guardar_respuesta(
  p_codigo text, p_identificador text, p_pregunta int, p_alternativa int)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_app public.aplicaciones;
  v_cantidad int;
begin
  select * into v_app
    from public.aplicaciones
   where codigo = upper(trim(p_codigo))
     and public.normalizar_id(id_estudiante) = public.normalizar_id(p_identificador)
     and estado in ('PENDIENTE', 'EN_DESARROLLO')
   for update;
  if not found then
    raise exception 'Código no válido' using errcode = '22023';
  end if;
  if v_app.estado = 'PENDIENTE' and now() - v_app.codigo_generado_en > interval '2 hours' then
    raise exception 'El código venció' using errcode = '22023';
  end if;

  select coalesce(array_length(p.alternativas, 1), 0) into v_cantidad
    from public.preguntas p
   where p.instrumento_id = v_app.instrumento_id and p.numero = p_pregunta;
  if not found or p_alternativa < 0 or p_alternativa >= v_cantidad then
    raise exception 'Respuesta no válida' using errcode = '22023';
  end if;

  if v_app.estado = 'PENDIENTE' then
    update public.aplicaciones set estado = 'EN_DESARROLLO', fecha_inicio = now() where id = v_app.id;
    perform public.registrar('Estudiante ' || v_app.id_estudiante, 'Inició la aplicación #' || v_app.id);
  end if;

  insert into public.respuestas (aplicacion_id, pregunta_numero, alternativa)
  values (v_app.id, p_pregunta, p_alternativa)
  on conflict (aplicacion_id, pregunta_numero) do update set alternativa = excluded.alternativa;
end;
$$;

create or replace function public.estudiante_finalizar(p_codigo text, p_identificador text, p_respuestas jsonb)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_app public.aplicaciones;
  v_inst public.instrumentos;
  v_faltan int;
  v_puntaje int;
begin
  select * into v_app
    from public.aplicaciones
   where codigo = upper(trim(p_codigo))
     and public.normalizar_id(id_estudiante) = public.normalizar_id(p_identificador)
     and estado in ('PENDIENTE', 'EN_DESARROLLO')
   for update;
  if not found then
    raise exception 'Código no válido' using errcode = '22023';
  end if;
  if v_app.estado = 'PENDIENTE' and now() - v_app.codigo_generado_en > interval '2 hours' then
    raise exception 'El código venció' using errcode = '22023';
  end if;

  select * into v_inst from public.instrumentos where id = v_app.instrumento_id;

  if p_respuestas is not null then
    insert into public.respuestas (aplicacion_id, pregunta_numero, alternativa)
    select v_app.id, k.key::int, k.value::int
      from jsonb_each_text(p_respuestas) k
      join public.preguntas p on p.instrumento_id = v_inst.id and p.numero = k.key::int
     where k.value::int >= 0 and k.value::int < array_length(p.alternativas, 1)
    on conflict (aplicacion_id, pregunta_numero) do update set alternativa = excluded.alternativa;
  end if;

  select count(*) into v_faltan
    from public.preguntas p
   where p.instrumento_id = v_inst.id
     and not exists (
       select 1 from public.respuestas r
        where r.aplicacion_id = v_app.id and r.pregunta_numero = p.numero
     );
  if v_faltan > 0 then
    raise exception 'Faltan % respuestas por enviar', v_faltan using errcode = '22023';
  end if;

  if v_inst.calcula_puntaje then
    select coalesce(sum(
             case when p.correcta is not null
                  then (case when r.alternativa = p.correcta then 1 else 0 end)
                  else r.alternativa
             end), 0)::int
      into v_puntaje
      from public.preguntas p
      join public.respuestas r on r.pregunta_numero = p.numero and r.aplicacion_id = v_app.id
     where p.instrumento_id = v_inst.id;
  end if;

  update public.aplicaciones
     set estado = 'FINALIZADA',
         fecha_inicio = coalesce(fecha_inicio, now()),
         fecha_fin = now(),
         puntaje = v_puntaje
   where id = v_app.id;

  perform public.registrar('Estudiante ' || v_app.id_estudiante, 'Finalizó la aplicación #' || v_app.id);
end;
$$;

-- ---------- 8. Permisos ------------------------------------------------
revoke all on function public.normalizar_id(text) from public, anon, authenticated;
revoke all on function public.guardar_alumno(text, text, text, bigint) from public, anon, authenticated;
revoke all on function public.eliminar_alumno(bigint) from public, anon, authenticated;
revoke all on function public.crear_aplicacion(bigint, text) from public, anon, authenticated;
revoke all on function public.guardar_instrumento(text, text, text, text, text, int, text, boolean, text) from public, anon, authenticated;
revoke all on function public.eliminar_instrumento(text) from public, anon, authenticated;
revoke all on function public.guardar_pregunta(text, text, text[], int, int) from public, anon, authenticated;
revoke all on function public.eliminar_pregunta(text, int) from public, anon, authenticated;
revoke all on function public.estudiante_validar_codigo(text, text) from public, anon, authenticated;
revoke all on function public.estudiante_iniciar(text, text) from public, anon, authenticated;
revoke all on function public.estudiante_guardar_respuesta(text, text, int, int) from public, anon, authenticated;
revoke all on function public.estudiante_finalizar(text, text, jsonb) from public, anon, authenticated;

grant execute on function public.guardar_alumno(text, text, text, bigint) to authenticated;
grant execute on function public.eliminar_alumno(bigint) to authenticated;
grant execute on function public.crear_aplicacion(bigint, text) to authenticated;
grant execute on function public.guardar_instrumento(text, text, text, text, text, int, text, boolean, text) to authenticated;
grant execute on function public.eliminar_instrumento(text) to authenticated;
grant execute on function public.guardar_pregunta(text, text, text[], int, int) to authenticated;
grant execute on function public.eliminar_pregunta(text, int) to authenticated;
grant execute on function public.estudiante_validar_codigo(text, text) to anon, authenticated;
grant execute on function public.estudiante_iniciar(text, text) to anon, authenticated;
grant execute on function public.estudiante_guardar_respuesta(text, text, int, int) to anon, authenticated;
grant execute on function public.estudiante_finalizar(text, text, jsonb) to anon, authenticated;

notify pgrst, 'reload schema';
