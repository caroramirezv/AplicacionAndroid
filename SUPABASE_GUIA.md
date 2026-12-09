# Backend con Supabase + Retrofit

Toda la app usa ahora una base de datos **online** (Supabase, PostgreSQL) consumida con
**Retrofit**. Se eliminó Room/SQLite y el catálogo de instrumentos que estaba escrito en el código.

## Qué se guarda en Supabase

| Tabla | Contenido |
|---|---|
| `perfiles` | Nombre de cada psicólogo (la cuenta y la contraseña las maneja *Supabase Auth*). |
| `instrumentos` y `preguntas` | El catálogo completo (4 instrumentos, 16 preguntas). |
| `aplicaciones` | Cada actividad: estudiante, curso, código, estado, fechas, puntaje y observación. |
| `respuestas` | Las alternativas que marca el estudiante. |
| `registro_actividad` | La trazabilidad que ves en Ajustes. |

## Cómo está protegido

- **Psicólogos:** inician sesión con *Supabase Auth* (correo y contraseña, con hash y JWT).
  Solo quien tiene un perfil puede leer o modificar datos (reglas RLS).
- **Estudiantes:** no tienen cuenta. Entran con el código y la app llama a funciones de la
  base (`estudiante_validar_codigo`, `estudiante_guardar_respuesta`, `estudiante_finalizar`)
  que solo permiten operar sobre **esa** aplicación.
- **Nadie con la clave pública puede leer las tablas directamente**: todas las escrituras
  pasan por funciones que validan las reglas (instrumento asignable, código vigente de 2 horas,
  todas las respuestas completas, etc.).
- **El puntaje lo calcula el servidor**, porque el estudiante nunca recibe cuál es la
  alternativa correcta.

## Flujo en la app

```
Pantalla → ViewModel → Repositorio → SupabaseApi (Retrofit) → Supabase (API REST + PostgreSQL)
```

| Archivo | Qué hace |
|---|---|
| `data/remote/SupabaseConfig.kt` | URL y clave pública (**las pegas tú**). |
| `data/remote/SupabaseClient.kt` | Crea Retrofit y agrega `apikey` y el token de sesión. |
| `data/remote/SupabaseApi.kt` | Todos los endpoints. |
| `data/remote/Dtos.kt`, `Mapeos.kt` | JSON de ida y vuelta, y conversión a tus modelos. |
| `data/remote/Sesion.kt` | Guarda el token del psicólogo. |
| `data/repository/UsuarioRepository.kt` | Login con Supabase Auth. |
| `data/repository/AplicacionRepository.kt` | Aplicaciones, instrumentos, registro y flujo del estudiante. |
| `data/repository/Llamadas.kt` | Manejo de errores y renovación automática de la sesión. |
| `supabase/schema.sql` | Tablas, seguridad, funciones y datos de ejemplo. |
| `supabase/reiniciar.sql` | Borra todo lo anterior para empezar de cero. |

## Paso 1: crear el proyecto

1. Entra a **supabase.com**, crea una cuenta gratis y presiona **New project**.
2. Ponle nombre, una contraseña para la base y la región más cercana (por ejemplo *South America (São Paulo)*).
3. Espera 1 o 2 minutos a que termine de crearse.

## Paso 2: crear las 2 cuentas de psicólogo (antes del SQL)

1. Menú izquierdo → **Authentication** → **Users** → **Add user** → **Create new user**.
2. Crea estas dos cuentas, **marcando "Auto Confirm User"**:

| Correo | Contraseña | Nombre que mostrará la app |
|---|---|---|
| `ana.soto@mpaz.cl` | `ana1234` | Ana Soto PIE |
| `carlos.perez@mpaz.cl` | `carlos1234` | Carlos Pérez PIE |

## Paso 3: crear la base de datos

1. Menú izquierdo → **SQL Editor** → **New query**.
2. Pega **todo** el contenido de `supabase/schema.sql` y presiona **Run**.
3. En **Table Editor** debes ver 6 tablas: `instrumentos` con 4 filas, `preguntas` con 16 y `perfiles` con 2.

Si `perfiles` quedó vacía es porque ejecutaste el SQL antes de crear las cuentas.
Crea las cuentas y vuelve a ejecutar **solo los dos últimos `insert into public.perfiles`** del final del archivo.

Si necesitas empezar de cero: ejecuta `supabase/reiniciar.sql` y luego `schema.sql`.

## Paso 3b: ACTUALIZACIÓN V2 (obligatorio con esta versión de la app)

Después de ejecutar `supabase/schema.sql`, abre el **SQL Editor**, pega TODO el contenido de
`supabase/migracion_v2.sql` y presiona **Run**. Se puede ejecutar más de una vez sin problema.

Qué agrega: tabla `alumnos` (perfil del alumno), código ligado al alumno (ID + código),
y las funciones para crear/modificar/eliminar instrumentos y preguntas.
Incluye 3 alumnos ficticios de prueba: `EST-001`, `EST-002`, `EST-003`.

## Paso 3c: ACTUALIZACIÓN V3 — acceso solo con código

En un proyecto existente que ya tiene V2, ejecuta únicamente `supabase/migracion_v3_codigo.sql` en SQL Editor. No ejecutes reiniciar.sql ni schema.sql de nuevo. Esta migración conserva los alumnos, evaluaciones y respuestas existentes.

Para una base nueva, ejecuta schema.sql, migracion_v2.sql y migracion_v3_codigo.sql en ese orden. La versión V3 recupera el ID asociado al código en el servidor; la app lo usa internamente para iniciar, guardar y finalizar las evaluaciones. No compartas códigos con terceros: el código es la credencial de acceso.

## Cómo se cubre la rúbrica

| Criterio | Dónde está |
|---|---|
| Navegación segura | `AppNavHost.kt`: guarda de sesión por rol, redirección al login si la sesión se pierde, confirmación al salir con atrás, pantallas del alumno solo con código validado |
| Perfil alumno y psicólogo | `PerfilPsicologo.kt`, `Alumnos.kt`, `PerfilAlumno.kt` (vista del psicólogo) y cabecera de perfil en `InicioEstudiante.kt` |
| Psicólogo crea/modifica materiales | `Instrumentos.kt` + `EditorInstrumento.kt` (instrumentos y preguntas) |
| Asignar evaluación y generar código | `NuevaAplicacion.kt` (elige alumno registrado) |
| Ver y analizar resultados | `Resultados.kt` + `Analisis.kt` (resumen, por pregunta, por alumno) |
| Alumno ingresa con su código | `AccesoEstudiante.kt`: solo código; el servidor recupera el alumno asociado |
| Alumno completa y registra respuestas | `CuestionarioEstudiante.kt` → `estudiante_guardar_respuesta` / `estudiante_finalizar` |
| Conexión con base de datos | Supabase (Retrofit + PostgREST), todo en `data/` |

## Paso 4: cerrar el registro público (recomendado)

En **Authentication** busca la opción **Allow new users to sign up** y desactívala. Así nadie
puede crearse una cuenta por su cuenta. (Aunque lo hicieran, sin perfil de psicólogo no pueden ver nada.)

## Paso 5: pegar la URL y la clave en la app

1. **Project Settings → API Keys** (o el botón **Connect**).
2. Copia la **Project URL** y la **publishable key** (`sb_publishable_...`). Si solo ves la clave
   antigua `anon` (empieza con `eyJ`), también funciona.
3. Pégalas en `data/remote/SupabaseConfig.kt`. La URL **debe terminar en `/`**:

```kotlin
object SupabaseConfig {
    const val URL = "https://xxxx.supabase.co/"
    const val CLAVE_PUBLICA = "sb_publishable_xxxxxxxx"
}
```

## Paso 6: ejecutar y probar

1. **Sync Now** en Android Studio (cambiaron las dependencias) y luego **Run**. El emulador necesita internet.
2. Pruebas sugeridas:

| Prueba | Resultado esperado |
|---|---|
| Login con `ana.soto@mpaz.cl` / `ana1234` | Entra al panel |
| Contraseña incorrecta | "Credenciales incorrectas" |
| Instrumentos | Se cargan los 4 desde la base |
| Nueva aplicación | Se crea y muestra el código de 6 caracteres |
| Acceso estudiante con ese código | Entra al cuestionario; el progreso queda guardado |
| Salir a mitad y volver a entrar con el código | Retoma desde la primera pregunta sin responder |
| Finalizar el cuestionario | Estado **Finalizada** y puntaje calculado por el servidor |
| Volver a usar el mismo código | "Este código ya fue utilizado." |
| Historial | Muestra las aplicaciones reales, con observación y respuestas |
| Ajustes | La trazabilidad muestra lo hecho por el psicólogo **y por el estudiante** |

3. Para ver los datos: **Table Editor** en Supabase.

## Errores comunes

| Síntoma | Causa y solución |
|---|---|
| "No se pudo conectar con el servidor" | El emulador no tiene internet, la URL está mal, o el proyecto está **pausado** (los gratuitos se pausan tras ~1 semana sin uso: *Restore* en el panel). |
| Login: "Credenciales incorrectas" con la clave correcta | La cuenta no existe o no se marcó *Auto Confirm User*. |
| Login: "Esta cuenta no tiene permisos de psicólogo" | Falta la fila en `perfiles` (ver Paso 3). |
| "Error del servidor (401)" al abrir la app | Clave pública mal copiada. |
| "Error del servidor (404)" | No se ejecutó `schema.sql` o la URL no termina en `/`. |
| Crash al abrir | `URL` sin `https://` o sin `/` final: Retrofit la rechaza. |
| "Tu sesión expiró" | La sesión dura 1 hora y se renueva sola; si falla, cierra sesión y entra de nuevo. |

## Preguntas probables en la defensa

- **¿Por qué Retrofit?** Convierte una interfaz Kotlin en llamadas HTTP y el JSON en clases (con Gson).
- **¿Por qué `suspend` y `Result`?** Las llamadas de red son lentas y fallan: corrutinas para no congelar la pantalla y `Result` para manejar errores sin que la app se caiga.
- **¿Por qué funciones en la base en vez de escribir directo en las tablas?** Para que las reglas de negocio (código vigente, respuestas completas, cálculo del puntaje) no dependan de la app: el servidor las impone siempre.
- **¿Cómo se protegen los datos?** *Row Level Security*: el rol anónimo no puede leer ninguna tabla; el psicólogo autenticado solo puede leer si tiene perfil; y toda escritura pasa por funciones.
- **¿Cómo entra el estudiante sin cuenta?** El código temporal actúa como credencial de una sola aplicación y vence a las 2 horas o al finalizar.
- **Limitaciones:** el código tiene 6 caracteres (un atacante podría intentar adivinar; en producción se limitaría la cantidad de intentos) y la clave pública viaja dentro de la app, lo cual es normal en Supabase porque la seguridad está en las reglas de la base.

## Nota sobre tu app

- La pantalla **Detalle** sigue conectada a Supabase (código, observación, marcar revisada), pero igual que en tu versión no se llega a ella desde Historial; Historial usa su diálogo de anotación y revisión de respuestas.
