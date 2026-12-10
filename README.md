<img width="1853" height="1064" alt="image" src="https://github.com/user-attachments/assets/73a42626-4e0e-48f3-9c36-239368986f3e" />

# CampusTech Hub

Plataforma web para administrar, publicar e inscribirse en **talleres prácticos y mentorías técnicas** dentro de un entorno académico.

---

## 1. Arquitectura

Aplicación full-stack **desacoplada**: una API REST y un cliente web estático que se comunican por HTTP con JSON.

```
┌─────────────────────────┐   fetch + JWT (Bearer)   ┌──────────────────────────┐      JPA      ┌──────────────┐
│ Frontend (HTML/CSS/JS)  │ ───────────────────────▶ │ Backend Spring Boot      │ ────────────▶ │  PostgreSQL  │
│ Live Server :5500       │ ◀─────────────────────── │ API REST :8080           │ ◀──────────── │              │
└─────────────────────────┘     JSON + CORS          └──────────────────────────┘               └──────────────┘
```

| Capa | Tecnologías |
|------|-------------|
| Backend | Java 21, Spring Boot 4 (Gradle), Spring Web MVC, Spring Data JPA, Spring Security + JWT, Bean Validation, SpringDoc OpenAPI (Swagger), Lombok |
| Base de datos | PostgreSQL |
| Frontend | HTML5, CSS3, JavaScript ES6+ (módulos nativos, `fetch`), sin frameworks |
| Control de versiones | Git y GitHub (ramas por desarrollador + Pull Requests) |

### Estructura del repositorio

```
CampusTech_hub/
├── backend/            # Proyecto Spring Boot (config, controller, dto, exception, model, repository, security, service)
├── frontend/
│   ├── index.html      # Inicio de sesión
│   ├── app.html        # Vista principal (catálogo, inscripciones, usuarios)
│   ├── assets/         # favicon.svg y campus-lab.webp
│   ├── css/styles.css
│   └── js/
│       ├── config.js       # URL de la API, estados, categorías e intervalo de refresco
│       ├── api.js          # Cliente fetch centralizado y manejo de errores HTTP
│       ├── auth.js         # Ciclo de vida del JWT (localStorage + expiración)
│       ├── mappers.js      # Conversión DTO <-> objetos de la interfaz
│       ├── ui.js           # Alertas, modales, confirmaciones y errores por campo
│       ├── login.js        # Lógica de index.html
│       ├── app.js          # Navegación por rol
│       ├── workshops.js    # Catálogo, filtros, detalle y refresco de cupos (ambos roles)
│       ├── enrollments.js  # Inscribirme / cancelar / Mis inscripciones (USER)
│       ├── admin.js        # Crear, editar, cambiar estado e inscritos (ADMIN)
│       └── users.js        # Registro interno de usuarios (ADMIN)
├── database/           # Diagrama entidad-relación (Diagrama-entidad-relacion-CampusTech.pdf)
├── docs/               # Aportes detallados por integrante (README y registro de IA)
├── compose.yml        # PostgreSQL para desarrollo local
├── README.md
└── AI_USAGE.md
```

---

## 2. Cómo ejecutar el proyecto

### 2.1 PostgreSQL con Docker Compose

1. Inicia Docker Desktop. En la raíz del repositorio, crea un archivo `.env` con una contraseña local para PostgreSQL.

   ```dotenv
   POSTGRES_PASSWORD=elige-una-clave-local
   ```

2. Desde la raíz, levanta PostgreSQL y comprueba que esté listo.

   ```bash
   docker compose up -d
   docker compose exec -T postgres pg_isready -h 127.0.0.1 -U campustech -d campustech
   ```

El [Compose](compose.yml) crea la base `campustech` y publica PostgreSQL en `127.0.0.1:5433`. En DBeaver usa ese host y puerto, la base `campustech`, el usuario `campustech` y la contraseña del `.env`. El volumen de Docker conserva los datos entre reinicios.

Spring Boot crea las tablas `users`, `workshops` y `enrollments` al arrancar. El [diagrama entidad-relación](database/Diagrama-entidad-relacion-CampusTech.pdf) está en `database/`.

### 2.2 Configuración del backend

Configura las variables de entorno en IntelliJ o en la terminal desde la que vas a ejecutar Gradle. La plantilla con todas las propiedades está en `backend/src/main/resources/application-example.properties`; `application.properties` no guarda contraseñas ni secretos en texto plano.

| Variable | Valor |
|----------|-------|
| `CAMPUS_DB_URL` | Con Compose, `jdbc:postgresql://127.0.0.1:5433/campustech` |
| `CAMPUS_DB_USER` | Usuario local de PostgreSQL. Por defecto, `campustech` |
| `CAMPUS_DB_PASSWORD` | El mismo valor que `POSTGRES_PASSWORD` en el `.env` |
| `CAMPUS_JWT_SECRET` | Clave aleatoria de al menos 32 bytes para firmar los JWT |
| `CAMPUS_JWT_EXPIRATION_MS` | Vigencia del JWT en milisegundos. Por defecto, `86400000` (24 h) |
| `CAMPUS_ADMIN_NAME` | Nombre del administrador inicial. Por defecto, `CampusTech Admin` |
| `CAMPUS_ADMIN_EMAIL` | Correo del administrador inicial. Por defecto, `admin@campustech.edu` |
| `CAMPUS_ADMIN_PASSWORD` | Contraseña elegida para el primer administrador (obligatoria la primera vez) |
| `CAMPUS_CORS_ORIGINS` | Orígenes permitidos por CORS, separados por coma. Por defecto, `http://localhost:5500,http://127.0.0.1:5500` |

### 2.3 Backend

En PowerShell, desde la raíz del repositorio, configura las variables y arranca el backend. Usa la misma contraseña del `.env` en `CAMPUS_DB_PASSWORD` y elige una contraseña para el administrador.

```powershell
$env:CAMPUS_DB_URL = 'jdbc:postgresql://127.0.0.1:5433/campustech'
$env:CAMPUS_DB_PASSWORD = 'misma-clave-del-env'
$env:CAMPUS_JWT_SECRET = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
$env:CAMPUS_ADMIN_PASSWORD = 'elige-una-clave-para-el-admin'
Set-Location backend
.\gradlew.bat bootRun
```

En macOS o Linux, exporta las mismas variables y ejecuta `./gradlew bootRun` desde `backend/`. En IntelliJ puedes ponerlas en la configuración de ejecución del backend.

La API queda en `http://localhost:8080`.

### 2.4 Frontend

1. Abre la carpeta `frontend/` en VS Code.
2. Clic derecho sobre `index.html` → **Open with Live Server** (puerto `5500`).
3. Ingresa con el usuario administrador inicial.

Si el backend corre en otro puerto, cambia `API_BASE_URL` en `frontend/js/config.js`.
El backend debe permitir por CORS el origen `http://localhost:5500` / `http://127.0.0.1:5500`.

> El frontend usa módulos ES (`type="module"`), por lo que **debe servirse desde un servidor local**; abrir el HTML con doble clic (`file://`) no funciona.

---

## 3. Usuario administrador inicial

Si la base todavía no tiene un administrador, `AdminInitializer` (un `CommandLineRunner`) lo crea al arrancar:

| Campo | Valor |
|-------|-------|
| Correo | `admin@campustech.edu` (o el valor de `CAMPUS_ADMIN_EMAIL`) |
| Contraseña | El valor que definas en `CAMPUS_ADMIN_PASSWORD` |
| Rol | `ADMIN` |

Si la contraseña está vacía o no es válida, el backend no arranca y lo indica en consola. Inicia sesión con esa cuenta para crear participantes y otros administradores desde **Gestión de usuarios** (`POST /api/users`). La plataforma no tiene registro público.

---

## 4. Documentación de la API (Swagger)

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Especificación OpenAPI: <http://localhost:8080/v3/api-docs>

Para probar endpoints protegidos: ejecuta `POST /api/auth/login`, copia el `token` y pégalo en el botón **Authorize**.

### Endpoints principales

| Método | Ruta | Rol | Descripción |
|--------|------|-----|-------------|
| POST | `/api/auth/login` | Público | Inicia sesión y devuelve el JWT |
| POST | `/api/users` | ADMIN | Registra un usuario (USER o ADMIN) |
| GET | `/api/workshops?status=&category=` | ADMIN, USER | Lista talleres con filtros |
| GET | `/api/workshops/{id}` | ADMIN, USER | Detalle de un taller |
| POST | `/api/workshops` | ADMIN | Crea un taller |
| PUT | `/api/workshops/{id}` | ADMIN | Actualiza un taller |
| PATCH | `/api/workshops/{id}/status` | ADMIN | Cambia el estado del taller |
| GET | `/api/workshops/{id}/enrollments` | ADMIN | Lista de inscritos |
| POST | `/api/workshops/{id}/enroll` | USER | Inscribirse a un taller |
| DELETE | `/api/workshops/{id}/enroll` | USER | Cancelar inscripción |
| GET | `/api/enrollments/my` | USER | Mis inscripciones |

### Contrato JSON que consume el frontend

Nombres de campo de los `record` DTO del backend. Si cambian, basta con ajustar `frontend/js/mappers.js`.

**Login (respuesta)**
```json
{ "token": "eyJ...", "type": "Bearer", "email": "ana@campus.edu", "name": "Ana Pérez", "role": "USER" }
```

**Taller (respuesta)**
```json
{
  "id": 1, "title": "APIs REST con Spring Boot", "description": "...", "mentorName": "Carlos Ruiz",
  "category": "Spring Boot", "dateTime": "2026-12-10T14:00:00",
  "maxCapacity": 30, "availableSlots": 18, "status": "PROGRAMADO"
}
```

El frontend calcula los cupos ocupados como `maxCapacity - availableSlots`. Los estados se envían en español (`PROGRAMADO`, `EN_CURSO`, `FINALIZADO`, `CANCELADO`).

**Taller (creación / edición)**
```json
{ "title": "...", "description": "...", "mentorName": "...", "category": "...", "dateTime": "2026-12-10T14:00:00", "maxCapacity": 30, "status": "PROGRAMADO" }
```

**Cambio de estado:** `{ "status": "CANCELADO" }`

**Mis inscripciones (`GET /api/enrollments/my`)**
```json
{
  "id": 7, "workshopId": 1, "workshopTitle": "APIs REST con Spring Boot", "workshopStatus": "PROGRAMADO",
  "workshopDateTime": "2026-12-10T14:00:00", "mentorName": "Carlos Ruiz", "enrolledAt": "2026-11-30T15:15:00Z"
}
```

**Inscritos de un taller (`GET /api/workshops/{id}/enrollments`)**
```json
{ "id": 7, "workshopId": 1, "userId": 2, "userName": "Ana Pérez", "userEmail": "ana@campus.edu", "enrolledAt": "2026-11-30T15:15:00Z" }
```

**Usuario (creación):** `{ "name": "...", "email": "...", "password": "...", "role": "USER" }`

**Error estándar**
```json
{ "timestamp": "2026-11-30T10:15:00", "status": 409, "error": "Conflict", "message": "El taller no tiene cupos disponibles", "path": "/api/workshops/1/enroll" }
```

---

## 5. Funcionalidades del frontend

- **Inicio de sesión:** guarda el JWT y los datos del usuario en `localStorage`; muestra el mensaje exacto del backend si las credenciales fallan. Permite mostrar/ocultar la contraseña.
- **Ciclo de vida del token:** se lee el claim `exp` del JWT; al vencer, la sesión se cierra automáticamente y se vuelve al login con el aviso "Tu sesión expiró".
- **Navegación por rol:** barra superior con nombre, rol y botón de cierre de sesión; las pestañas cambian según el rol.
  - **USER:** catálogo con botón *Inscribirme* (deshabilitado si no hay cupos, el taller no está programado o ya está inscrito), detalle del taller y *Mis inscripciones* con contador y cancelación.
  - **ADMIN:** catálogo completo, crear/editar talleres, cambio de estado con confirmación, lista de inscritos descargable en CSV para control de asistencia y *Gestión de usuarios*.
- **Cupos en tiempo real:** el catálogo se refresca cada 30 s (y al volver a la pestaña del navegador) sin interrumpir al usuario; también hay un botón *Actualizar*.
- **Manejo de errores:** `401` limpia la sesión y vuelve al login; `403` muestra acceso denegado; `400` marca en rojo los campos que rechazó el backend; `409` muestra una alerta con el `message` del servidor.
- **Accesibilidad y diseño adaptable:** navegación por teclado, `Esc` cierra modales, textos para lectores de pantalla y diseño para móvil.

### Guía rápida de pruebas del frontend

| # | Prueba | Resultado esperado |
|---|--------|--------------------|
| 1 | Login con contraseña incorrecta | Alerta con el mensaje del backend (401) |
| 2 | Login como ADMIN → Gestión de usuarios → crear un USER | Toast de éxito y usuario en la lista |
| 3 | Crear el mismo correo otra vez | Alerta 409 "ya existe" |
| 4 | ADMIN → *+ Nuevo taller* con capacidad 1 | Tarjeta nueva en estado Programado |
| 5 | Login como USER → *Inscribirme* | Cupo descontado y etiqueta "✓ Inscrito" |
| 6 | Otro USER intenta inscribirse al taller lleno | Botón "Cupo lleno" deshabilitado / 409 |
| 7 | USER → Mis inscripciones → Cancelar | Cupo liberado |
| 8 | ADMIN cambia el taller a Cancelado | El USER ya no puede inscribirse |
| 9 | ADMIN → Inscritos → Descargar CSV | Archivo con la lista de asistentes |
| 10 | Borrar o alterar el token en `localStorage` y recargar | Vuelve al login con "Tu sesión expiró" |

---

## 6. Equipo y ramas

| Integrante | Responsabilidad | Rama(s) |
|------------|-----------------|---------|
| Thomas Serrano Jácome ([@ThomasSerranoJacome](https://github.com/ThomasSerranoJacome)) | Backend: talleres (entidad, servicio, controlador y Swagger), integración con PostgreSQL y diagrama ER | `feat/Thomas` |
| Junior Quauro ([@jrssj](https://github.com/jrssj)) | Backend: inscripciones y control de cupos, login JWT y registro de cuentas; rediseño visual del frontend | `feat/junior-enrollments`, `feat/campustech-login`, `feat/campustech-frontend` |
| Nicolás Sierra Bermudez ([@NicolasSierraBermudez](https://github.com/NicolasSierraBermudez)) | Backend: seguridad (beans de autenticación, CORS y errores 401/403 en JSON) | `feat/nicolas` |
| Juan Sebastián Jaimes Rolon ([@sebastianjaimesr](https://github.com/sebastianjaimesr)) | Frontend (login, catálogo, inscripciones, panel ADMIN) y documentación base | `feat/sebastian` |
| Jaime Naranjo ([@250930](https://github.com/250930)) | Documentación final: README y registro de uso de IA | `docs/readme-ai-usage-final` |

Flujo de trabajo: cada integrante trabaja en su rama, la sube con `git push -u origin <rama>` y la integra en `developer` mediante Pull Request; `developer` se integra en `main` cuando la versión es estable. Commits con convención `feat:`, `fix:`, `refactor:`, `docs:`.

El aporte detallado del módulo de talleres está en [`docs/README-Thomas.md`](docs/README-Thomas.md).

---

## 7. Uso de inteligencia artificial

Ver [AI_USAGE.md](AI_USAGE.md): registro cronológico de cada herramienta o modelo usado, los prompts, los archivos intervenidos y las validaciones del equipo.



COMMITS DE JOFRAN JUNIOR RODRIGUEZ QUAURO

<img width="927" height="664" alt="Imagen pegada" src="https://github.com/user-attachments/assets/2538a77f-29aa-42de-8e94-3bd59ec14d80" />
