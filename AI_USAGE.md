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
