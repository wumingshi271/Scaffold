# Repository Guidelines

## Project map

- A single Maven application on Java 21 and Spring Boot 4.1.3. `ScaffoldApplication` is the entry point.
- `modules/` contains the user CRUD example. Put route binding and validation in controllers, business rules in services, and SQL in MyBatis mappers. Use constructor injection and the existing package conventions.
- `common/` owns the response envelope and exception handlers. Update OpenAPI when an HTTP contract changes. The dev profile exposes OpenAPI and redirects `/doc.html`.

## Persistence

- Use native MyBatis and one Druid business pool. Place Mapper XML files under `src/main/resources/mapper/` with the matching fully qualified namespace. Bind values with `#{}`.
- Use PostgreSQL 17 with pgvector and unaccent provisioned by the database administrator. Put schema changes in versioned Flyway migrations under `src/main/resources/db/migration/`. The migration account owns application objects. Grant the required DML and sequence privileges to `scaffold_app`.
- See `README.md` for the database variables and Compose commands. Keep production credentials external. MyBatis logging and Druid's monitoring servlet, statistics and wall filters are disabled in the shared configuration.

## User API

- Preserve `POST /user`, `PUT /user/{id}`, `DELETE /user/{id}`, `GET /user/{id}`, `GET /user/list` and `GET /user/page` and their existing add/update/delete/get aliases.
- Return `Result<T>` with `code`, `message` and `data`. Keep the existing business codes and default HTTP status. The page endpoint defaults to page 1 and size 10, accepts sizes 1–100, and sorts by creation time and ID descending.
- Active reads and mutations filter deleted rows. The username unique index includes logically deleted records. Use the same case and accent normalization for username writes and search. Preserve the submitted username in the response.
- Treat the user endpoints as unauthenticated examples. Hash passwords through the existing encoder and use explicit response fields and SQL projections to keep credentials out of responses and logs.

## Verification

- Use `.\mvnw.cmd -B verify` with the isolated test database described in the README. On Linux use `bash ./mvnw -B verify`. CI uses the same Compose image.
- Place `*Tests` under matching packages. Use real PostgreSQL for MyBatis, permissions, collation and vector tests. Add targeted service or controller regression tests when business behaviour or HTTP contracts change. Report the build and test results.
