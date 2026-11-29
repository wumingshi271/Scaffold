# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build, Test, and Run

```powershell
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run        # Start app (requires DB_PASSWORD env var)
.\mvnw.cmd test                    # Run tests (uses H2, no MySQL needed)
.\mvnw.cmd clean package           # Full build
.\mvnw.cmd compile -DskipTests     # Compile only, skip tests

# Unix-like shells — use ./mvnw instead of .\mvnw.cmd
```

Before running, set `DB_PASSWORD` env var. Dev profile auto-creates the database and `sys_user` table from `src/main/resources/sql/sys_user.sql`.

After startup: API docs at `http://localhost:8080/doc.html`, Druid monitor at `http://localhost:8080/druid/`.

## Architecture

**Layered architecture** with a unified response pattern:

```
Controller (REST) → Service (business logic) → Mapper (MyBatis-Plus BaseMapper)
     ↓                      ↓
  Result<T>             SysUser entity (Model from MP)
  UserDTO (input)       Exceptions throw BusinessException(ResultCode)
```

**Unified responses** — Every endpoint returns `Result<T>` (`com.personal.scaffold.common.result.Result`):
- `Result.success(data)` → `{ "code": 20000, "message": "ok", "data": ... }`
- `Result.fail(code, msg)` → `{ "code": 40000, "message": "...", "data": null }`

**Status codes** are defined in `ResultCode` enum: `SUCCESS` (20000), `PARAM_ERROR` (40000), `SYSTEM_ERROR` (50000), `BUSINESS_ERROR` (60000), plus domain-specific codes.

**Exception-driven error handling** — Business logic throws `BusinessException(ResultCode)`. The `@RestControllerAdvice` GlobalExceptionHandler catches it and 6 other exception types (validation, binding, type mismatch, missing params, unreadable body, and a catch-all `Exception`), returning `Result.fail()`.

**MyBatis-Plus conventions:**
- Entities use `@TableName`, `@TableId(type = AUTO)`, `@TableLogic` (logical delete via `is_deleted`), `@TableField(fill = ...)` (auto-fill createTime/updateTime)
- Mappers extend `BaseMapper<T>`, Services extend `IService<T>` / `ServiceImpl<M, T>` — basic CRUD is inherited, no SQL needed
- `PaginationInnerInterceptor` enables `.page()` for automatic physical pagination
- `MetaObjectHandler` bean auto-fills timestamps on insert/update
- Mapper XML files go under `src/main/resources/mapper/` with namespace matching the mapper interface

**Config classes** in `com.personal.scaffold.config`:
- `MybatisPlusConfig` — pagination plugin + auto-fill handler
- `CorsConfig` — permissive CORS (all origins/methods/headers)
- `Knife4jConfig` — OpenAPI 3 / Swagger settings

## Profile-Based Configuration

- `application.yml` — shared base, activates `dev` by default
- `application-dev.yml` — Druid monitor on, Knife4j on, SQL auto-init `always`
- `application-prod.yml` — docs/monitor off, larger pool, tighter settings
- `application-test.yml` — H2 in-memory datasource (auto-applied in tests)

Test classes do NOT need extra configuration; `application-test.yml` overrides the datasource automatically.

## Testing

Tests use JUnit 5 + Spring Boot Test with H2. DDL for H2 lives at `src/test/resources/schema.sql`. Test classes use `*Tests` suffix. Spring context is `@Transactional` so DB changes are rolled back. Run with `.\mvnw.cmd test` — no local MySQL needed.

## Code Generator

Entry point: `com.personal.scaffold.generator.CodeGenerator` (standalone `main()`, not a Spring bean).

```powershell
.\mvnw.cmd compile -DskipTests
java -cp target/classes com.personal.scaffold.generator.CodeGenerator
```

Configure via JVM system properties (take priority) or environment variables:

| JVM property | Env var | Default |
|---|---|---|
| `generator.db.url` | `GENERATOR_DB_URL` | dev DB URL |
| `generator.db.username` | `GENERATOR_DB_USERNAME` | `root` |
| `generator.db.password` | `GENERATOR_DB_PASSWORD` | empty |
| `generator.author` | `GENERATOR_AUTHOR` | system user |
| `generator.module` | `GENERATOR_MODULE` | `modules` |
| `generator.tables` | `GENERATOR_TABLES` | `sys_user` |

Example: `java -Dgenerator.db.password=123456 -Dgenerator.tables=sys_user -cp target/classes com.personal.scaffold.generator.CodeGenerator`

## Key Dependencies

| Dependency | Role |
|---|---|
| Spring Boot 3.2.5 | Web framework |
| MyBatis-Plus 3.5.9 | ORM (CRUD, pagination, code gen) |
| Druid 1.2.20 | Connection pool + SQL monitoring |
| Knife4j 4.1.0 | OpenAPI 3 / Swagger UI (`/doc.html`) |
| Hutool 5.8.25 | General-purpose utils |
| Lombok | Boilerplate reduction |
| Freemarker | Template engine (used by code generator) |
| H2 | In-memory database for tests |
