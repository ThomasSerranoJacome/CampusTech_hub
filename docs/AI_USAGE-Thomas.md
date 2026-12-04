## Entrada 4 - Acompañamiento del módulo de talleres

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

## Entrada 5 - Consultas, edición, errores y Swagger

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

## Entrada 6 - Integración y pruebas con PostgreSQL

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
