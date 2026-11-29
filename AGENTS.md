# Repository Guidelines

## Project map

- This repository is a single Maven application for a Java 17 Spring Boot 3.2.5 REST scaffold. `pom.xml` defines dependency versions. Java paths below are relative to `src/main/java/com/personal/scaffold`.
- `ScaffoldApplication` is the Spring Boot entry point. `modules/` contains the `sys_user` CRUD example. Use its `controller`, `dto`, `entity`, `mapper`, `service`, and `service/impl` packages as the starting point for new CRUD work.
- `common/` owns `Result<T>`, `ResultCode`, `BusinessException`, `GlobalExceptionHandler`, and shared constants and utilities. `config/` wires MyBatis-Plus, CORS, and OpenAPI.
- `generator/CodeGenerator` is a separate `main` that reads MySQL table metadata and writes Java sources and mapper XML under the current project directory. Run it only for the intended tables with the module runtime classpath, and review its generated files.

## Where to make changes

- Put routes, request binding, and `@Valid` in the controller. Define input constraints in DTOs, business rules and query construction in the service implementation, and table mappings in entities. Inject Spring dependencies through constructors. Use 4-space indentation, `PascalCase` for classes, `camelCase` for members, and lowercase packages. Follow existing layer names and update OpenAPI annotations when the documented contract changes.
- `UserMapper` extends `BaseMapper<SysUser>`, and `UserServiceImpl` extends `ServiceImpl<UserMapper, SysUser>`. Reuse their CRUD methods for standard operations. `src/main/resources/mapper/UserMapper.xml` currently contains only the namespace. Place custom SQL in `src/main/resources/mapper/*.xml` with the matching fully qualified Mapper namespace. Check `@MapperScan` in `config/MybatisPlusConfig.java` when adding Mapper packages.
- For schema changes, check `modules/entity/SysUser.java`, `src/main/resources/sql/sys_user.sql` (MySQL dev), and `src/test/resources/schema.sql` (H2). Keep relevant columns, constraints, and defaults aligned. `MybatisPlusConfig` installs MySQL pagination and fills `createTime` on insert and `updateTime` on insert and update.

## Current user API contracts

- `modules/controller/UserController.java` is the route source. The routes are `POST /user`, `PUT /user/{id}`, `DELETE /user/{id}`, `GET /user/{id}`, `GET /user/list`, and `GET /user/page`. Preserve the existing same-method aliases `/user/add`, `/user/update/{id}`, `/user/delete/{id}`, and `/user/get/{id}` unless the task changes compatibility.
- Return `Result<T>` with `code`, `message`, and `data`. `code` is the JSON business code. `GlobalExceptionHandler` returns the envelope with Spring MVC's default HTTP status. `20000` means success, `40000` invalid input, `50000` unexpected failure, `60000` generic business failure, `60001` user missing, and `60002` user already exists. Use `BusinessException` and `ResultCode` for expected business failures.
- Create and update use the same `UserDTO` and require both `username` and `password`. Create returns the generated ID. The page endpoint accepts `pageNum` (default `1`), `pageSize` (default `10`, range `1`–`100`), and an optional partial `username`. Results currently sort by `createTime` descending.
- User deletion sets `is_deleted` to `1`, and standard MyBatis-Plus reads filter deleted rows. The unique index on `username` still covers deleted rows. When changing username or deletion behavior, check the service pre-check, the database constraint, and the behavior on duplicate inserts together.
- Treat the user endpoints as unauthenticated CRUD examples. The module currently copies passwords directly into `SysUser` and returns that entity from read endpoints. For credential-related changes, use a safe storage strategy and explicit response fields. Keep credential values out of response payloads and logs.

## Profiles and runtime configuration

- `src/main/resources/application.yml` holds shared settings and activates `dev` by default. `application-dev.yml` sets HTTP port `8080`, configures a Druid pool for MySQL, and runs `classpath:sql/sys_user.sql` at startup. The script explicitly selects `scaffold_dev`. Check both `DB_URL` and the SQL script when changing the target schema.
- Use `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for database overrides. Keep real credentials in external configuration. `application-prod.yml` disables the Druid monitoring servlet, web stats filter, and Knife4j enhancement. For production changes, verify API documentation exposure, CORS, and SQL logging explicitly. `CorsConfig` applies globally and shared MyBatis settings print SQL to stdout.
- Tests opt into the `test` profile with `@ActiveProfiles("test")`. `src/test/resources/application-test.yml` uses an H2 in-memory database in MySQL compatibility mode and initializes it from `src/test/resources/schema.sql`. H2 tests check application behavior. MySQL-specific SQL and deployment settings require separate verification.

## Build and verification

- From the repository root on Windows, use `.\mvnw.cmd test` to test, `.\mvnw.cmd spring-boot:run` to start against the selected profile, `.\mvnw.cmd clean package` to build the executable JAR in `target/`, and `.\mvnw.cmd clean` to remove generated build output. Use `./mvnw` on Unix-like shells.
- `ScaffoldApplicationTests` checks startup. `UserServiceTests` covers the create, update, page, and logical-delete flow and duplicate usernames. It runs in a test transaction that rolls back after each test. It calls the service directly, so HTTP mappings, request validation, and response serialization need controller-level coverage when those contracts change.
- Place `*Tests` classes under the matching package in `src/test/java`. Add focused service or controller tests when business rules or API contracts change. Run the test suite before submitting changes and report the result.
- Use concise imperative commit messages. Pull requests should explain the change, list test results, link related issues, and show API examples when endpoint behavior changes.
