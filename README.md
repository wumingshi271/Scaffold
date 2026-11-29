# scaffold

个人 Spring Boot 脚手架项目，基于 Java 17、Spring Boot 3.2、MyBatis-Plus、Druid、Knife4j、Hutool 和 Lombok，提供统一返回、统一异常、基础配置、代码生成器和用户模块 CRUD 示例。

## 功能特性

- 统一接口返回结构：`code`、`message`、`data`
- 统一状态码：成功、参数错误、系统异常、业务异常、用户业务码
- 全局异常处理：业务异常、参数校验异常、请求体格式异常、类型转换异常、兜底异常
- MyBatis-Plus：分页插件、Mapper 扫描、下划线转驼峰、逻辑删除、自动填充创建/更新时间
- Knife4j：接口文档和在线调试
- Druid：数据库连接池和基础监控配置
- 用户模块示例：新增、删除、修改、列表、分页、单条查询
- 代码生成器：按数据库表生成 Entity、Mapper、Service、ServiceImpl、Controller、XML
- 测试环境：H2 内存数据库，不依赖本地 MySQL 即可跑测试

## 技术栈

| 模块 | 技术 |
| --- | --- |
| JDK | Java 17 |
| Web 框架 | Spring Boot 3.2.5 |
| ORM | MyBatis-Plus 3.5.9 |
| 数据库 | MySQL 8.x |
| 连接池 | Druid 1.2.20 |
| 接口文档 | Knife4j 4.1.0 |
| 工具类 | Hutool 5.8.25 |
| 构建 | Maven Wrapper |
| 测试 | JUnit 5、Spring Boot Test、H2 |

## 项目结构

```text
src/main/java/com/personal/scaffold
├── common
│   ├── constant      # 通用常量和状态码
│   ├── exception     # 业务异常和全局异常处理
│   ├── result        # 统一返回结构
│   └── util          # 通用工具类
├── config            # MyBatis-Plus、Knife4j、CORS 配置
├── generator         # 代码生成器
└── modules
    ├── controller    # 接口层
    ├── dto           # 请求参数对象
    ├── entity        # 实体类
    ├── mapper        # Mapper 接口
    └── service       # 业务层
```

## 环境要求

- JDK 17+
- Maven 3.8+，也可以直接使用项目自带 `mvnw.cmd`
- MySQL 8.x，用于 dev/prod 运行

## 配置说明

默认激活 `dev` profile。数据库配置支持环境变量覆盖：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/scaffold_dev...` | 数据库连接地址 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | 空 | 数据库密码 |

请先创建 `DB_URL` 指定的数据库。使用默认连接地址时，可以用有建库权限的账号运行以下 SQL。

```sql
CREATE DATABASE IF NOT EXISTS scaffold_dev DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

开发环境启动时执行 `classpath:sql/sys_user.sql`，在当前连接的数据库中创建 `sys_user` 表。

### 升级已有用户表

1. 停止应用和其他写入进程，并备份目标库。给已有的旧表执行一次 [密码字段升级 SQL](src/main/resources/sql/upgrade_sys_user_password.sql)。全新安装使用建表脚本自带的字段。
2. 设置目标库的 `DB_URL`、`DB_USERNAME` 和 `DB_PASSWORD`。在项目根目录运行迁移命令。

   ```powershell
   .\mvnw.cmd --% "-Dstart-class=com.personal.scaffold.migration.UserPasswordMigration" spring-boot:run
   ```

   Linux/macOS 使用 `./mvnw -Dstart-class=com.personal.scaffold.migration.UserPasswordMigration spring-boot:run`。迁移包含逻辑删除的用户，按批提交。中断后重新运行同一命令即可继续。
3. 确认迁移成功退出，且待迁移数为零，再启动新版应用。可用 `SELECT COUNT(*) FROM sys_user WHERE password_hashed = 0;` 复核。

## 本地运行

Windows PowerShell：

```powershell
$env:DB_PASSWORD="你的数据库密码"
.\mvnw.cmd spring-boot:run
```

Unix-like shell：

```bash
export DB_PASSWORD="你的数据库密码"
./mvnw spring-boot:run
```

启动后访问：

- 接口文档：`http://localhost:8080/doc.html`
- Druid 监控：`http://localhost:8080/druid/`

## 常用命令

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

## 用户接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `POST` | `/user` | 新增用户 |
| `DELETE` | `/user/{id}` | 删除用户 |
| `PUT` | `/user/{id}` | 修改用户 |
| `GET` | `/user/{id}` | 根据 ID 查询 |
| `GET` | `/user/list` | 查询全部。已弃用，新调用方使用 `/user/page` |
| `GET` | `/user/page` | 分页查询 |

兼容路径：`/user/add`、`/user/delete/{id}`、`/user/update/{id}`、`/user/get/{id}`。

查询响应只返回用户资料字段。分页按创建时间和 ID 倒序，省略页码和每页条数时分别使用 `1` 和 `10`。显式传空或越界返回业务码 `40000`。用户名在逻辑删除后仍被占用，重复使用时返回 `60002`。

## 测试

测试使用 `test` profile 和 H2 内存数据库，不需要本地 MySQL。

```powershell
.\mvnw.cmd test
```

当前测试覆盖：

- Spring 上下文启动
- 用户新增、修改、分页、逻辑删除
- 用户名重复业务异常

## 代码生成器

入口类：`com.personal.scaffold.generator.CodeGenerator`

可通过 JVM 参数配置：

```powershell
.\mvnw.cmd -DskipTests compile
java -cp target/classes com.personal.scaffold.generator.CodeGenerator
```

常用参数：

| 参数 | 环境变量 | 默认值 |
| --- | --- | --- |
| `generator.db.url` | `GENERATOR_DB_URL` | dev 数据库地址 |
| `generator.db.username` | `GENERATOR_DB_USERNAME` | `root` |
| `generator.db.password` | `GENERATOR_DB_PASSWORD` | 空 |
| `generator.author` | `GENERATOR_AUTHOR` | 当前系统用户 |
| `generator.module` | `GENERATOR_MODULE` | `modules` |
| `generator.tables` | `GENERATOR_TABLES` | `sys_user` |

示例：

```powershell
java -Dgenerator.db.password=123456 -Dgenerator.tables=sys_user -cp target/classes com.personal.scaffold.generator.CodeGenerator
```
