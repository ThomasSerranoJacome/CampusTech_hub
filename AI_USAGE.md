# Registro de uso de inteligencia artificial

Registro cronológico de cada asistencia de herramientas o agentes de IA durante el proyecto: agente/modelo, prompt utilizado, archivos intervenidos y validaciones técnicas aplicadas por el equipo.

> Cada integrante debe agregar una entrada nueva cada vez que use una herramienta de IA. No se borran entradas anteriores.

---

## Entrada 1 — Frontend inicial y documentación base

| Campo | Detalle |
|-------|---------|
| Fecha | 2026-11-30 |
| Integrante | Sebastián Jaimes — @sebastianjaimesr (Frontend y documentación) |
| Herramienta / modelo | Claude Code — Claude Opus 5.5 (`claude-opus-5-5`) |
| Rama | `feat/sebastian` |

**Prompt utilizado (resumen):**
> Se compartió el enunciado completo del proyecto CampusTech Hub y la asignación de tareas: "Crear la interfaz con HTML, CSS y JavaScript. Conectar las pantallas con la API y adaptar la navegación según el rol. Preparar el README con información aportada por todo el equipo."

**Archivos generados:**
- `frontend/index.html`, `frontend/app.html`
- `frontend/css/styles.css`
- `frontend/js/config.js`, `api.js`, `auth.js`, `mappers.js`, `ui.js`, `login.js`, `app.js`, `workshops.js`, `enrollments.js`, `users.js`
- `README.md` (estructura base con secciones `TODO` para el resto del equipo)
- `AI_USAGE.md` (este archivo)

**Decisiones técnicas propuestas por la IA:**
- Módulos ES nativos para separar responsabilidades sin frameworks.
- Un único cliente `fetch` (`api.js`) que agrega `Content-Type` y `Authorization: Bearer`, y traduce el `ErrorResponse` del backend.
- `mappers.js` aísla los nombres de campos de los DTO para adaptarse al backend con un solo cambio.
- Escape de HTML en todo dato renderizado para evitar XSS.

**Validaciones técnicas aplicadas por el equipo:**
- [ ] Revisión manual del código generado.
- [ ] Prueba del flujo de login con el ADMIN inicial contra el backend real.
- [ ] Verificación de que los nombres de campos en `mappers.js` coinciden con los `record` DTO del backend.
- [ ] Prueba de inscripción, cupo lleno (409), inscripción duplicada (409) y cancelación.
- [ ] Prueba de token vencido/ inválido (401) y acceso con rol insuficiente (403).
- [ ] Prueba de CORS desde Live Server (`http://127.0.0.1:5500`).

---

## Entrada 2 — Mejoras del frontend y modularización por rol

| Campo | Detalle |
|-------|---------|
| Fecha | 2026-12-01 |
| Integrante | Sebastián Jaimes — @sebastianjaimesr (Frontend y documentación) |
| Herramienta / modelo | Claude Code — Claude Opus 5.5 (`claude-opus-5-5`) |
| Rama | `feat/sebastian` |

**Prompt utilizado (resumen):**
> "Mejora lo que ya has hecho, o sea mi parte, porque vamos a empezar a realizar commits y debemos enviar poco a poco lo que trabajamos en nuestra rama. Deben ser 6 commits, piensa cómo distribuir el trabajo."

**Archivos intervenidos:**
- `frontend/js/auth.js`: lectura del claim `exp` del JWT y cierre automático de sesión.
- `frontend/js/api.js`: extracción de errores de validación por campo (`fieldErrors`).
- `frontend/js/ui.js`: diálogo de confirmación propio, errores por campo y esqueletos de carga.
- `frontend/js/workshops.js`: detalle del taller (`GET /api/workshops/{id}`), refresco automático de cupos y API de extensión por rol.
- `frontend/js/enrollments.js`: acciones de inscripción del USER y contador de inscripciones.
- `frontend/js/admin.js` (nuevo): acciones del ADMIN separadas del catálogo y descarga CSV de inscritos.
- `frontend/js/users.js`, `frontend/js/login.js`, `frontend/index.html`, `frontend/app.html`, `frontend/css/styles.css`, `frontend/assets/favicon.svg`.
- `README.md`: estructura actualizada y guía de pruebas.

**Validaciones técnicas aplicadas:**
- [x] Prueba en navegador contra una API simulada local (login, inscripción, cupo lleno, cancelación, panel admin, 409 por correo duplicado, 401 por token inválido).
- [ ] Repetir las pruebas contra el backend real del equipo.
- [ ] Revisión de código por otro integrante en el Pull Request.

---

## Entrada 3 — Ajuste al contrato real del backend y README final

| Campo | Detalle |
|-------|---------|
| Fecha | 2026-12-03 |
| Integrante | Sebastián Jaimes — @sebastianjaimesr (Frontend y documentación) |
| Herramienta / modelo | Claude Code — Claude Opus 5.5 (`claude-opus-5-5`) |
| Rama | `feat/sebastian` |

**Prompt utilizado (resumen):**
> "Sube los commits que faltan, verifica y comprueba que todo haya quedado bien."

**Archivos intervenidos:**
- `frontend/js/mappers.js`: `WorkshopResponse` solo trae `availableSlots`; los cupos ocupados se calculan como `maxCapacity - availableSlots`.
- `README.md`: Gradle, MySQL, propiedades de `application.properties`, administrador inicial, contratos de inscripciones y tabla del equipo, según las ramas de los integrantes.

**Validaciones técnicas aplicadas:**
- [x] Comparación de los DTO de las ramas `feat/Thomas` y `feat/junior-enrollments` con `mappers.js`.
- [x] Prueba en navegador de la rama `feat/sebastian` completa contra la API simulada.
- [ ] Prueba contra el backend real cuando las ramas se integren en `main`.

---

## Entrada 4 — Acompañamiento del módulo de talleres

| Campo | Detalle |
| --- | --- |
| Fecha | 2026-12-01 a 2026-12-02 |
| Integrante | Thomas Serrano Jácome |
| Herramienta / modelo | Codex de OpenAI, familia GPT-6 |
| Rama | `feat/Thomas` |

**Prompts utilizados (extractos)**

> «Listo, entonces ya cree mi rama, recuerdame que es lo que tengo qaue hacer y como lo vamos hacer, en qyue orden».
>
> «ok, que es dto entonces, como numero entero te refieres a Long? o a int?»

**Archivos y tipo de asistencia**

- `Workshop.java`, `WorkshopStatus.java` y `WorkshopRepository.java`. Se usó IA para explicar JPA, la generación del ID, los enums y las consultas derivadas, y para revisar el código que fui escribiendo.
- `CreateWorkshopRequest.java`, `WorkshopResponse.java`, `WorkshopService.java` y `WorkshopController.java`. La IA sugirió firmas y ejemplos pequeños, y revisó las validaciones y la separación por capas. Yo fui implementando la lógica en IntelliJ.

**Validaciones técnicas**

- Revisé los atributos y estados contra el enunciado. Guardé los avances en commits pequeños, entre ellos `3d30c41`, `b2ed952`, `5fb4c0f` y `d2a7a8e`.

## Entrada 5 — Consultas, edición, errores y Swagger

| Campo | Detalle |
| --- | --- |
| Fecha | 2026-12-03 a 2026-12-04 |
| Integrante | Thomas Serrano Jácome |
| Herramienta / modelo | Codex de OpenAI, familia GPT-6 |
| Rama | `feat/Thomas` |

**Prompts utilizados (extractos)**

> «HAZME EL FAVOR Y CAMBIALOS A ingles poprrfavor».
>
> «solo falta swagger, para documentar y probar mis cinco rutas a que te refieres coneso».

**Archivos y tipo de asistencia**

- La IA realizó el cambio de nombres a inglés en las clases de talleres a petición mía. Se revisó que los estados enviados en JSON y los nombres de columnas en PostgreSQL siguieran siendo compatibles con el proyecto.
- `WorkshopController.java`, `WorkshopService.java`, `GlobalExceptionHandler.java`, `ApiErrorResponse.java`, `OpenApiConfig.java` y `build.gradle`. La IA explicó el manejo de errores y las anotaciones de Swagger, y revisó los cambios que escribí.

**Validaciones técnicas**

- Revisé el código en IntelliJ y publiqué los avances en mi rama. El commit `61e9e01` registra la documentación de las cinco rutas.
- Probé el login y las cinco rutas en Swagger con PostgreSQL. Confirmé que el taller creado aparecía en DBeaver.

## Entrada 6 — Integración y pruebas con PostgreSQL

| Campo | Detalle |
| --- | --- |
| Fecha | 2026-12-04 |
| Integrante | Thomas Serrano Jácome |
| Herramienta / modelo | Codex de OpenAI, familia GPT-6 |
| Rama | `feat/Thomas` |

**Prompts utilizados (extractos)**

> «cuando localices esas llamadas, haz el rename tu de username a getname creo que es lo que toca hacer».
>
> «tyermina de hacer esas pruebas tu y me dices».

**Archivos y tipo de asistencia**

- La IA comparó ramas y explicó cómo resolver los conflictos de `WorkshopStatus.java`, `WorkshopRepository.java` y `Role.java`. Yo resolví los conflictos en IntelliJ e integré el módulo mediante el [PR #2 a `developer`](https://github.com/ThomasSerranoJacome/CampusTech_hub/pull/2).
- A petición mía, la IA editó `AuthService.java`, `EnrollmentService.java`, `UserService.java` y `UserRepository.java` para usar `getName()` y validar la unicidad por correo.
- La IA creó `application-example.properties` en IntelliJ mediante control del equipo. Ajustó el Compose local de desarrollo y validó el backend. También preparó este aporte al registro, el aporte al README y el diagrama a partir del catálogo de PostgreSQL.

**Validaciones técnicas**

- Compilación con Java 21 y cuatro pruebas automatizadas exitosas con H2 y con una base PostgreSQL aislada.
- En el backend local con PostgreSQL, se probaron filtros, datos inválidos, permisos, recursos inexistentes, inscripción duplicada y taller lleno. Se verificó la recuperación de cupos al cancelar.
- Se consultaron `information_schema` y `pg_constraint` en PostgreSQL para verificar los campos, tipos, claves y relaciones del diagrama.

---

## Entrada 7 — Actualización final del README y del registro de IA

| Campo | Detalle |
|-------|---------|
| Fecha | 2026-12-04 |
| Integrante | Jaime Naranjo — @250930 (Documentación final) |
| Herramienta / modelo | Claude (claude.ai, con acceso a la carpeta local del repositorio) — Claude Opus 5.5 (`claude-opus-5-5`) |
| Rama | `docs/readme-ai-usage-final` |

**Prompts utilizados (extractos):**
> «me falta hacer commits 4 (inscripciones del USER), 5 (panel ADMIN) y 6 (README y AI_USAGE). conectate con mi github y sube los cambios y haz el merge»
>
> «actualiza»

**Archivos intervenidos:**
- `README.md`: se quitó la nota de revisión pendiente; se agregaron `docs/`, el diagrama ER, la plantilla `application-example.properties`, la variable `CAMPUS_CORS_ORIGINS`, la tabla del administrador inicial, la tabla completa de integrantes y ramas y el flujo `rama → developer → main`.
- `AI_USAGE.md`: se integraron las entradas 4 a 6 de `docs/AI_USAGE-Thomas.md` para que el registro cronológico quede completo en la raíz, y se agregó esta entrada.

**Validaciones técnicas aplicadas:**
- [x] La IA comprobó con `git merge-base --is-ancestor` que los commits 4, 5 y 6 del frontend (`99704e3`, `6dd1bad`, `0234743`) ya estaban en `main`, por lo que no se repitieron.
- [x] Los datos del README se compararon con el código integrado en `main`: rutas y roles de los controladores y de `SecurityConfig`, propiedades de `application.properties`, `AdminInitializer` y `frontend/js/config.js`.
- [x] Los integrantes y las ramas se tomaron del historial de commits y de las ramas remotas del repositorio.
- [ ] Revisión del Pull Request por otro integrante antes de integrarlo.

---

## Entrada 8 — Login, inscripciones y cupos

| Campo | Detalle |
|-------|---------|
| Fecha | 2026-12-04 |
| Integrante | Junior — @jrssj |
| Herramienta / modelo | Codex de OpenAI, familia GPT-6 |
| Ramas | `feat/junior-enrollments`, `feat/campustech-login` |

**Solicitud (resumen):** Implementar la inscripción, la cancelación y el control de cupos, y probar el flujo con el login.

**Asistencia:** Codex ayudó a implementar y revisar la lógica de `EnrollmentService.java` y el inicio de sesión en `AuthService.java`.

**Validación:** Con el backend conectado a PostgreSQL, se creó un usuario y un taller de un cupo desde el panel de administrador. Al inscribirse y cancelar desde el frontend, los cupos disponibles pasaron de 1 a 0 y volvieron a 1.

---

## Entrada 9 — Verificación del frontend contra el backend integrado

| Campo | Detalle |
|-------|---------|
| Fecha | 2026-12-05 |
| Integrante | Sebastián Jaimes — @sebastianjaimesr (Frontend y documentación) |
| Herramienta / modelo | Claude Code — Claude Opus 5.5 (`claude-opus-5-5`) |
| Rama | `fix/sebastian-estado-taller` |

**Prompt utilizado (resumen):**
> "Verifica y comprueba que todo lo mío quede bien."

**Archivos intervenidos:**
- `frontend/js/admin.js`: `PUT /api/workshops/{id}` no actualiza el estado (`UpdateWorkshopRequest` no lo incluye); si el estado cambia en el formulario de edición, ahora se envía además `PATCH /api/workshops/{id}/status`.

**Validaciones técnicas aplicadas:**
- [x] Backend de `main` ejecutado localmente y probado desde el navegador: login (correcto e incorrecto), creación y edición de talleres, cambio de estado, registro de usuario y correo duplicado (409), inscripción, cancelación, mis inscripciones, lista de inscritos y token alterado (401).
- [ ] Repetir la prueba con PostgreSQL usando `compose.yml`.

---

## Plantilla para nuevas entradas

```markdown
## Entrada N — <título corto>

| Campo | Detalle |
|-------|---------|
| Fecha | AAAA-MM-DD |
| Integrante | <nombre> |
| Herramienta / modelo | <ChatGPT, Claude, Copilot…> — <modelo> |
| Rama | <rama> |

**Prompt utilizado:**
> <prompt>

**Archivos intervenidos:**
- <ruta>

**Validaciones técnicas aplicadas:**
- <qué se revisó, probó o corrigió>
```
