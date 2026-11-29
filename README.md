# Scaffold

基于 Java 21、Spring Boot 4.1.3、原生 MyBatis 4.1.0、Druid 1.2.28、Flyway 和 PostgreSQL 17。当前应用提供用户 CRUD。Spring AI 2.0.3 BOM 管理后续 AI 模块的依赖版本。

## 本地启动

需要 JDK 21 和 Docker Compose。首次启动时，PostgreSQL 容器启用 pgvector 0.8.7 和 unaccent，创建 `scaffold_migrator` 和 `scaffold_app`。应用启动时，Flyway 用迁移账号建表，业务 Mapper 通过 Druid 使用应用账号。

```powershell
docker compose up -d --wait
.\mvnw.cmd spring-boot:run
```

默认使用 `dev` profile 和 `jdbc:postgresql://localhost:5432/scaffold_dev`。本地 API 文档位于 `http://localhost:8080/doc.html`。类 Unix 环境使用 `bash ./mvnw`。

| 环境变量 | 用途 |
| --- | --- |
| `DB_URL` | PostgreSQL JDBC URL，供业务连接和 Flyway 使用 |
| `DB_USERNAME`、`DB_PASSWORD` | 业务账号和密码 |
| `DB_MIGRATION_USERNAME`、`DB_MIGRATION_PASSWORD` | Flyway 账号和密码 |

`prod` profile 从外部配置读取数据库连接地址与密码。先由数据库管理员在目标库的 `public` schema 启用 `vector` 和 `unaccent`，创建迁移账号与 `scaffold_app` 角色，分别授予 `USAGE, CREATE` 和 `USAGE`。Flyway 的迁移脚本给 `scaffold_app` 授予表和序列所需权限。Compose 自带的密码仅用于本机容器。当前分支以新 PostgreSQL 数据库为起点。

## 用户接口

| 方法 | 路径 | 用途 |
| --- | --- | --- |
| POST | `/user` | 新增并返回用户 ID |
| PUT | `/user/{id}` | 修改 |
| DELETE | `/user/{id}` | 逻辑删除 |
| GET | `/user/{id}` | 查看详情 |
| GET | `/user/list` | 查询全部。旧调用方可继续使用 |
| GET | `/user/page` | 分页 |

兼容路径为 `/user/add`、`/user/update/{id}`、`/user/delete/{id}`、`/user/get/{id}`，请求方法对应上表。响应沿用 `code`、`message` 和 `data`。分页数据有 `records`、`total`、`size`、`current`、`pages`，默认请求第 1 页、每页 10 条。用户名可模糊查询，排序是创建时间和 ID 倒序。重名判断忽略大小写和重音，逻辑删除后用户名仍保留。详情、列表和分页的响应字段均不包含密码。

新模块沿用 Controller → Service → Mapper。Mapper 接口用 `@Mapper` 注册，SQL 放在 `src/main/resources/mapper/`，namespace 对应接口全名。用户 Mapper 展示生成主键、逻辑删除和 SQL 分页。建表变更新增 `src/main/resources/db/migration/` 下的 Flyway 迁移。

## 验证

先启动独立的 `scaffold_test` 库，再执行 Maven。下面的 Compose 项目使用独立容器、端口和卷。

```powershell
$env:SCAFFOLD_POSTGRES_DB = 'scaffold_test'
$env:SCAFFOLD_POSTGRES_PORT = '55432'
docker compose -p scaffold-test up -d --wait
.\mvnw.cmd -B verify
docker compose -p scaffold-test down --volumes
```

测试默认连接本机 55432 端口。需要时用 `TEST_DB_URL` 指向另一个使用相同测试账号和初始化方式的专用测试库。GitHub Actions 使用同款镜像，验证用户接口、Druid、Flyway、数据库权限和 pgvector 的绑定、读写及余弦距离排序。单独检查编译和打包时可用 `.\mvnw.cmd -B -DskipTests package`。
