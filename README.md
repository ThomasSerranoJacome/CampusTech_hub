# CampusTech Hub

Plataforma web para administrar, publicar e inscribirse en **talleres prácticos y mentorías técnicas** dentro de un entorno académico.

> ℹ️ La configuración del backend y los contratos JSON se tomaron de las ramas de cada integrante; se revisan de nuevo al integrar todo en `main`.

---

## 1. Arquitectura

Aplicación full-stack **desacoplada**: una API REST y un cliente web estático que se comunican por HTTP con JSON.

```
┌─────────────────────────┐   fetch + JWT (Bearer)   ┌──────────────────────────┐      JPA      ┌──────────────┐
│ Frontend (HTML/CSS/JS)  │ ───────────────────────▶ │ Backend Spring Boot      │ ────────────▶ │    MySQL     │
│ Live Server :5500       │ ◀─────────────────────── │ API REST :8080           │ ◀──────────── │              │
└─────────────────────────┘     JSON + CORS          └──────────────────────────┘               └──────────────┘
```

| Capa | Tecnologías |
|------|-------------|
| Backend | Java 21, Spring Boot 4 (Gradle), Spring Web MVC, Spring Data JPA, Spring Security + JWT, Bean Validation, SpringDoc OpenAPI (Swagger), Lombok |
| Base de datos | MySQL |
| Frontend | HTML5, CSS3, JavaScript ES6+ (módulos nativos, `fetch`), sin frameworks |
| Control de versiones | Git y GitHub (ramas por desarrollador + Pull Requests) |

### Estructura del repositorio

```
campustech-hub/
├── backend/            # Proyecto Spring Boot (config, controller, dto, exception, model, repository, security, service)
├── frontend/
│   ├── index.html      # Inicio de sesión
│   ├── app.html        # Vista principal (catálogo, inscripciones, usuarios)
│   ├── assets/favicon.svg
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
├── database/           # Script .sql y/o diagrama entidad-relación
├── README.md
└── AI_USAGE.md
```

---

## 2. Cómo ejecutar el proyecto

### 2.1 Base de datos

Se usa MySQL. La base `campustech_hub` se crea sola gracias a `createDatabaseIfNotExist=true` y JPA genera las tablas al arrancar (`ddl-auto=update`).

Si no tienes MySQL instalado, puedes levantarlo con Docker:

```bash
docker run --name campustech-db -e MYSQL_ROOT_PASSWORD=root -p 3306:3306 -d mysql:8
```

### 2.2 Configuración del backend

Edita `backend/src/main/resources/application.properties` con tus datos locales:

| Propiedad | Descripción | Ejemplo |
|-----------|-------------|---------|
| `spring.datasource.url` | URL JDBC de MySQL | `jdbc:mysql://localhost:3306/campustech_hub?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC` |
| `spring.datasource.username` | Usuario de MySQL | `root` |
| `spring.datasource.password` | Contraseña de MySQL | `root` |
| `app.jwt.secret` | Clave de firma del JWT (mínimo 32 caracteres) | una cadena larga y secreta |
| `app.jwt.expiration-ms` | Vigencia del token en milisegundos | `86400000` (24 h) |
| `app.admin.email` / `app.admin.password` | Administrador inicial | ver sección 3 |

No subas contraseñas reales al repositorio.

### 2.3 Backend

```bash
cd backend
./gradlew bootRun            # Windows: gradlew.bat bootRun
```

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

Se crea automáticamente al arrancar el backend si no existe (propiedades `app.admin.*`):

| Campo | Valor |
|-------|-------|
| Correo | `admin@campustech.edu` |
| Contraseña | `Admin1234*` |
| Rol | `ADMIN` |

Cambia esta contraseña fuera del entorno de desarrollo.

Con esta cuenta se registran, desde **Gestión de usuarios**, los demás participantes y administradores. No existe registro público.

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

| Integrante | Responsabilidad | Rama |
|------------|-----------------|------|
| Thomas Serrano ([@ThomasSerranoJacome](https://github.com/ThomasSerranoJacome)) | Backend: talleres (entidad, servicio y controlador) | `feat/Thomas` |
| Junior | Backend: inscripciones y control de cupos | `feat/junior-enrollments` |
| Nicolás | Backend: configuración, CORS y manejo de errores | `feat/nicolas` |
| Sebastián Jaimes ([@sebastianjaimesr](https://github.com/sebastianjaimesr)) | Frontend y documentación | `feat/sebastian` |

Flujo de trabajo: cada integrante trabaja en su rama, la sube con `git push -u origin <rama>` e integra a `main` mediante Pull Request. Commits con convención `feat:`, `fix:`, `refactor:`, `docs:`.

---

## 7. Uso de inteligencia artificial

Ver [AI_USAGE.md](AI_USAGE.md).
