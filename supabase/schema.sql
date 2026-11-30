create table public.perfiles (
  id uuid primary key references auth.users (id) on delete cascade,
  nombre text not null
);

create table public.instrumentos (
  id text primary key,
  orden int not null,
  nombre text not null,
  tipo text not null check (tipo in ('CUESTIONARIO_EDUCATIVO', 'PRUEBA_PSICOMETRICA')),
  descripcion text not null,
  rango_edad text not null,
  instrucciones text not null default '',
  minutos_estimados int not null default 0,
  estado text not null check (estado in ('DISPONIBLE', 'NO_DISPONIBLE', 'PENDIENTE_AUTORIZACION')),
  calcula_puntaje boolean not null default false
);

create table public.preguntas (
  id bigint generated always as identity primary key,
  instrumento_id text not null references public.instrumentos (id) on delete cascade,
  numero int not null,
  texto text not null,
  alternativas text[] not null,
  correcta int,
  unique (instrumento_id, numero)
);

create table public.aplicaciones (
  id bigint generated always as identity primary key,
  id_estudiante text not null,
  curso text not null,
  instrumento_id text not null references public.instrumentos (id),
  codigo text not null unique,
  codigo_generado_en timestamptz not null default now(),
  estado text not null default 'PENDIENTE'
    check (estado in ('PENDIENTE', 'EN_DESARROLLO', 'FINALIZADA', 'REVISADA')),
  fecha_creacion timestamptz not null default now(),
  fecha_inicio timestamptz,
  fecha_fin timestamptz,
  puntaje int,
  observacion text not null default '',
  creada_por text not null
);

create table public.respuestas (
  aplicacion_id bigint not null references public.aplicaciones (id) on delete cascade,
  pregunta_numero int not null,
  alternativa int not null,
  primary key (aplicacion_id, pregunta_numero)
);

create table public.registro_actividad (
  id bigint generated always as identity primary key,
  fecha timestamptz not null default now(),
  usuario text not null,
  accion text not null
);

alter table public.perfiles enable row level security;
alter table public.instrumentos enable row level security;
alter table public.preguntas enable row level security;
alter table public.aplicaciones enable row level security;
alter table public.respuestas enable row level security;
alter table public.registro_actividad enable row level security;

revoke all on public.perfiles, public.instrumentos, public.preguntas,
  public.aplicaciones, public.respuestas, public.registro_actividad from anon;
revoke insert, update, delete, truncate on public.perfiles, public.instrumentos, public.preguntas,
  public.aplicaciones, public.respuestas, public.registro_actividad from authenticated;

create function public.es_psicologo()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (select 1 from public.perfiles where id = auth.uid());
$$;

create function public.nombre_psicologo()
returns text
language sql
stable
security definer
set search_path = public
as $$
  select nombre from public.perfiles where id = auth.uid();
$$;

create policy "perfil_propio" on public.perfiles
  for select to authenticated using (id = auth.uid());
create policy "psicologo_lee_instrumentos" on public.instrumentos
  for select to authenticated using (public.es_psicologo());
create policy "psicologo_lee_preguntas" on public.preguntas
  for select to authenticated using (public.es_psicologo());
create policy "psicologo_lee_aplicaciones" on public.aplicaciones
  for select to authenticated using (public.es_psicologo());
create policy "psicologo_lee_respuestas" on public.respuestas
  for select to authenticated using (public.es_psicologo());
create policy "psicologo_lee_registro" on public.registro_actividad
  for select to authenticated using (public.es_psicologo());

create function public.generar_codigo()
returns text
language plpgsql
set search_path = public
as $$
declare
  v_alfabeto constant text := 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  v_codigo text;
begin
  loop
    v_codigo := '';
    for i in 1..6 loop
      v_codigo := v_codigo || substr(v_alfabeto, 1 + floor(random() * length(v_alfabeto))::int, 1);
    end loop;
    exit when not exists (select 1 from public.aplicaciones a where a.codigo = v_codigo);
  end loop;
  return v_codigo;
end;
$$;

create function public.registrar(p_usuario text, p_accion text)
returns void
language sql
security definer
set search_path = public
as $$
  insert into public.registro_actividad (usuario, accion) values (p_usuario, p_accion);
$$;

create function public.crear_aplicacion(p_id_estudiante text, p_curso text, p_instrumento_id text)
returns setof public.aplicaciones
language plpgsql
security definer
set search_path = public
as $$
declare
  v_inst public.instrumentos;
  v_app public.aplicaciones;
  v_id text := upper(trim(p_id_estudiante));
  v_curso text := trim(p_curso);
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  if v_id = '' or v_curso = '' then
    raise exception 'Datos incompletos' using errcode = '22023';
  end if;

  select * into v_inst from public.instrumentos where id = p_instrumento_id;
  if not found
     or v_inst.estado <> 'DISPONIBLE'
     or not exists (select 1 from public.preguntas where instrumento_id = v_inst.id) then
    raise exception 'El instrumento no se puede asignar' using errcode = '22023';
  end if;

  insert into public.aplicaciones (id_estudiante, curso, instrumento_id, codigo, creada_por)
  values (v_id, v_curso, v_inst.id, public.generar_codigo(), public.nombre_psicologo())
  returning * into v_app;

  perform public.registrar(
    public.nombre_psicologo(),
    'Creó la aplicación #' || v_app.id || ' (' || v_inst.nombre || ') para ' || v_id
  );

  return next v_app;
end;
$$;

create function public.regenerar_codigo(p_id bigint)
returns setof public.aplicaciones
language plpgsql
security definer
set search_path = public
as $$
declare
  v_app public.aplicaciones;
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;

  update public.aplicaciones
     set codigo = public.generar_codigo(), codigo_generado_en = now()
   where id = p_id and estado in ('PENDIENTE', 'EN_DESARROLLO')
  returning * into v_app;
  if not found then
    raise exception 'La aplicación no existe o ya no tiene un código activo' using errcode = '22023';
  end if;

  perform public.registrar(
    public.nombre_psicologo(),
    'Generó un nuevo código para la aplicación #' || p_id
  );

  return next v_app;
end;
$$;

create function public.guardar_observacion(p_id bigint, p_texto text)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;

  update public.aplicaciones set observacion = trim(coalesce(p_texto, '')) where id = p_id;
  if not found then
    raise exception 'La aplicación no existe' using errcode = '22023';
  end if;

  perform public.registrar(
    public.nombre_psicologo(),
    'Guardó una observación en la aplicación #' || p_id
  );
end;
$$;

create function public.marcar_revisada(p_id bigint)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;

  update public.aplicaciones set estado = 'REVISADA' where id = p_id and estado = 'FINALIZADA';
  if not found then
    raise exception 'Solo se puede revisar una aplicación finalizada' using errcode = '22023';
  end if;

  perform public.registrar(
    public.nombre_psicologo(),
    'Marcó como revisada la aplicación #' || p_id
  );
end;
$$;

create function public.registrar_actividad(p_accion text)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  if not public.es_psicologo() then
    raise exception 'No autorizado' using errcode = '42501';
  end if;
  perform public.registrar(public.nombre_psicologo(), p_accion);
end;
$$;

create function public.estudiante_validar_codigo(p_codigo text)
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

create function public.estudiante_iniciar(p_codigo text)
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
     and estado = 'PENDIENTE'
     and now() - codigo_generado_en <= interval '2 hours'
  returning * into v_app;

  if found then
    perform public.registrar('Estudiante ' || v_app.id_estudiante, 'Inició la aplicación #' || v_app.id);
  end if;
end;
$$;

create function public.estudiante_guardar_respuesta(p_codigo text, p_pregunta int, p_alternativa int)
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
   where codigo = upper(trim(p_codigo)) and estado in ('PENDIENTE', 'EN_DESARROLLO')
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

create function public.estudiante_finalizar(p_codigo text, p_respuestas jsonb)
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
   where codigo = upper(trim(p_codigo)) and estado in ('PENDIENTE', 'EN_DESARROLLO')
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

revoke all on function public.es_psicologo() from public, anon, authenticated;
revoke all on function public.nombre_psicologo() from public, anon, authenticated;
revoke all on function public.generar_codigo() from public, anon, authenticated;
revoke all on function public.registrar(text, text) from public, anon, authenticated;
revoke all on function public.crear_aplicacion(text, text, text) from public, anon, authenticated;
revoke all on function public.regenerar_codigo(bigint) from public, anon, authenticated;
revoke all on function public.guardar_observacion(bigint, text) from public, anon, authenticated;
revoke all on function public.marcar_revisada(bigint) from public, anon, authenticated;
revoke all on function public.registrar_actividad(text) from public, anon, authenticated;
revoke all on function public.estudiante_validar_codigo(text) from public, anon, authenticated;
revoke all on function public.estudiante_iniciar(text) from public, anon, authenticated;
revoke all on function public.estudiante_guardar_respuesta(text, int, int) from public, anon, authenticated;
revoke all on function public.estudiante_finalizar(text, jsonb) from public, anon, authenticated;

grant execute on function public.es_psicologo() to authenticated;
grant execute on function public.crear_aplicacion(text, text, text) to authenticated;
grant execute on function public.regenerar_codigo(bigint) to authenticated;
grant execute on function public.guardar_observacion(bigint, text) to authenticated;
grant execute on function public.marcar_revisada(bigint) to authenticated;
grant execute on function public.registrar_actividad(text) to authenticated;
grant execute on function public.estudiante_validar_codigo(text) to anon, authenticated;
grant execute on function public.estudiante_iniciar(text) to anon, authenticated;
grant execute on function public.estudiante_guardar_respuesta(text, int, int) to anon, authenticated;
grant execute on function public.estudiante_finalizar(text, jsonb) to anon, authenticated;

insert into public.instrumentos
  (id, orden, nombre, tipo, descripcion, rango_edad, instrucciones, minutos_estimados, estado, calcula_puntaje)
values
  ('habitos_estudio', 1, 'Cuestionario de hábitos de estudio', 'CUESTIONARIO_EDUCATIVO',
   'Cuestionario educativo propio, creado para demostrar el funcionamiento de la aplicación.',
   '3.º a 8.º básico',
   'Lee cada frase y elige la alternativa que mejor describe lo que haces habitualmente. No hay respuestas buenas ni malas.',
   5, 'DISPONIBLE', true),
  ('comprension_lectora', 2, 'Mini cuestionario de comprensión lectora (simulado)', 'CUESTIONARIO_EDUCATIVO',
   'Preguntas con una alternativa correcta, creadas para probar el cálculo automático de puntaje.',
   '1.º a 4.º básico',
   'Lee con calma cada texto corto y elige la alternativa correcta.',
   3, 'DISPONIBLE', true),
  ('clima_escolar_sim', 3, 'Escala de clima escolar (simulada)', 'PRUEBA_PSICOMETRICA',
   'Estructura simulada de una escala tipo Likert con ítems ficticios, sin valor clínico.',
   '5.º a 8.º básico',
   'Indica qué tan de acuerdo estás con cada afirmación. Responde con sinceridad.',
   5, 'DISPONIBLE', true),
  ('estandarizada_pendiente', 4, 'Prueba estandarizada (no incluida)', 'PRUEBA_PSICOMETRICA',
   'Requiere autorización institucional y licencia de uso, reproducción, digitalización y puntuación.',
   'Por definir',
   '',
   0, 'PENDIENTE_AUTORIZACION', false);

with frecuencia as (
  select array['Nunca', 'A veces', 'Casi siempre', 'Siempre'] as alt
)
insert into public.preguntas (instrumento_id, numero, texto, alternativas)
select 'habitos_estudio', v.numero, v.texto, f.alt
  from (values
    (1, 'Reviso mis tareas antes de entregarlas.'),
    (2, 'Estudio en un lugar tranquilo.'),
    (3, 'Pido ayuda cuando no entiendo algo.'),
    (4, 'Preparo mis útiles antes de comenzar a trabajar.'),
    (5, 'Planifico el tiempo que necesito para estudiar.'),
    (6, 'Termino mis trabajos dentro del tiempo dado.')
  ) as v (numero, texto), frecuencia f;

insert into public.preguntas (instrumento_id, numero, texto, alternativas, correcta) values
  ('comprension_lectora', 1,
   'Sofía plantó una semilla de girasol y la regó todos los días. ¿Qué hizo Sofía todos los días?',
   array['Cortó el brote', 'Regó la semilla', 'Cambió la maceta', 'Guardó la semilla'], 1),
  ('comprension_lectora', 2,
   'Pedro llegó tarde porque perdió el bus. ¿Por qué llegó tarde Pedro?',
   array['Se quedó dormido', 'Olvidó su mochila', 'Perdió el bus', 'Estaba enfermo'], 2),
  ('comprension_lectora', 3,
   'El gato duerme sobre el sillón cuando hace frío. ¿Cuándo duerme el gato sobre el sillón?',
   array['Cuando hace frío', 'Cuando llueve', 'Cuando tiene hambre', 'Cuando es de noche'], 0),
  ('comprension_lectora', 4,
   'Ana guardó sus lápices en un estuche rojo. ¿De qué color es el estuche?',
   array['Azul', 'Verde', 'Rojo', 'Amarillo'], 2);

with acuerdo as (
  select array['Muy en desacuerdo', 'En desacuerdo', 'Ni de acuerdo ni en desacuerdo', 'De acuerdo', 'Muy de acuerdo'] as alt
)
insert into public.preguntas (instrumento_id, numero, texto, alternativas)
select 'clima_escolar_sim', v.numero, v.texto, a.alt
  from (values
    (1, 'Me siento acompañado por mis compañeros en la sala.'),
    (2, 'Siento que puedo preguntar mis dudas en clase.'),
    (3, 'Me gusta venir a la escuela.'),
    (4, 'Me siento tranquilo durante los recreos.'),
    (5, 'Mis profesores me escuchan cuando necesito algo.'),
    (6, 'Siento que mi opinión es considerada en el curso.')
  ) as v (numero, texto), acuerdo a;

insert into public.perfiles (id, nombre)
select id, 'Ana Soto PIE' from auth.users where email = 'ana.soto@mpaz.cl'
on conflict (id) do update set nombre = excluded.nombre;

insert into public.perfiles (id, nombre)
select id, 'Carlos Pérez PIE' from auth.users where email = 'carlos.perez@mpaz.cl'
on conflict (id) do update set nombre = excluded.nombre;
