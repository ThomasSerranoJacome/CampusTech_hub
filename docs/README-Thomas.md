# CampusTech Hub
## Aporte de Thomas Serrano Jácome | Talleres y mentorías

**Rama** `feat/Thomas` · **Integración** [PR #2 hacia `developer`](https://github.com/ThomasSerranoJacome/CampusTech_hub/pull/2)

Implementé el módulo que permite crear, consultar, filtrar y editar los talleres y las mentorías. También documenté sus cinco rutas en Swagger y conecté la consulta de cupos con el módulo de inscripciones.

### Funciones y permisos

| Método y ruta | Rol | Resultado |
| --- | --- | --- |
| `POST /api/workshops` | `ADMIN` | `201`. Crea un taller en estado `PROGRAMADO`. |
| `GET /api/workshops` | `ADMIN`, `USER` | `200`. Lista talleres, con filtros opcionales `status` y `category`. |
| `GET /api/workshops/{id}` | `ADMIN`, `USER` | `200`. Devuelve el detalle del taller y sus cupos disponibles. |
| `PUT /api/workshops/{id}` | `ADMIN` | `200`. Actualiza los datos y valida la capacidad frente a las inscripciones existentes. |
| `PATCH /api/workshops/{id}/status` | `ADMIN` | `200`. Cambia el estado del taller. |

Los estados que expone la API son `PROGRAMADO`, `EN_CURSO`, `FINALIZADO` y `CANCELADO`. Por ejemplo, `GET /api/workshops?status=EN_CURSO&category=Backend` aplica los dos filtros juntos.

### Cómo funciona

- `WorkshopController` recibe y valida los DTO y devuelve la respuesta HTTP. `WorkshopService` aplica las reglas del negocio y `WorkshopRepository` consulta PostgreSQL mediante Spring Data JPA.
- `WorkshopResponse` devuelve la capacidad máxima y los cupos disponibles. El servicio calcula la disponibilidad restando las inscripciones vigentes a la capacidad máxima. Una cancelación libera el cupo automáticamente.
- Las actualizaciones de capacidad y estado se ejecutan en una transacción y bloquean la fila del taller. El módulo de inscripciones usa el mismo bloqueo para coordinar las operaciones. Si la capacidad solicitada es menor que los cupos ocupados, la API devuelve `409`.
- El manejo centralizado de errores devuelve `timestamp`, `status`, `error`, `message` y `path`. Swagger agrupa las rutas bajo **Workshops** y acepta el JWT en **Authorize**.

### Cómo probar

1. Arranca PostgreSQL y el backend con los valores de configuración del README general. `application-example.properties` muestra las variables que utiliza Spring.
2. Abre [Swagger UI](http://localhost:8080/swagger-ui.html), haz login con `POST /api/auth/login` y pega el `token` en **Authorize**.
3. Crea un taller con el rol `ADMIN`. Usa el `id` devuelto para consultar el detalle, actualizar sus datos y cambiar el estado. Prueba también la lista con filtros de estado y categoría.
4. Para probar los cupos, usa un taller `PROGRAMADO` e inicia sesión con una cuenta `USER`. Una inscripción válida reduce la disponibilidad en uno y su cancelación la restaura.

### Validaciones realizadas

- Las cuatro pruebas automatizadas del repositorio pasaron con Java 21, tanto con H2 como con una base PostgreSQL aislada.
- En Swagger probé las cinco rutas de talleres contra PostgreSQL y confirmé en DBeaver que el registro se guardó.
- Desde la API en PostgreSQL se verificaron el filtro combinado, `400` por datos inválidos, `403` por permisos, `404` por taller inexistente y `409` por reglas de negocio.
- En un taller de prueba con dos cupos, dos inscripciones redujeron la disponibilidad de `2` a `0`. Al cancelarlas volvió a `2`. También se verificaron la lista de asistentes, la inscripción duplicada y el rechazo al reducir la capacidad por debajo de los cupos ocupados.

Queda pendiente la prueba integral del cliente web con el equipo antes de la entrega final.
