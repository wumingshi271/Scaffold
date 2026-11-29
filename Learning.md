# Spring Boot 零基础完全学习指南

> 本文保留 Spring Boot 3.2、MyBatis-Plus 和 MySQL 版本的学习示例。当前分支的 PostgreSQL 项目以 [README](README.md) 为准。

> 以 `scaffold` 脚手架项目为教材，逐文件、逐注解、逐概念细致讲解。

---

# 目录

- [第一章：项目概览与运行](#第一章项目概览与运行)
- [第二章：Maven 与 pom.xml——项目蓝图详解](#第二章maven-与-pomxml项目蓝图详解)
- [第三章：Spring Boot 核心——启动入口与配置体系](#第三章spring-boot-核心启动入口与配置体系)
- [第四章：分层架构——一次请求的完整旅程](#第四章分层架构一次请求的完整旅程)
- [第五章：Controller 层——REST 接口设计](#第五章controller-层rest-接口设计)
- [第六章：统一返回与异常处理](#第六章统一返回与异常处理)
- [第七章：参数校验——Jakarta Bean Validation](#第七章参数校验jakarta-bean-validation)
- [第八章：MyBatis-Plus ORM——数据库操作（基础）](#第八章mybatis-plus-orm数据库操作基础)
- [第九章：MyBatis-Plus——分页、自动填充与逻辑删除](#第九章mybatis-plus分页自动填充与逻辑删除)
- [第十章：Druid——数据库连接池](#第十章druid数据库连接池)
- [第十一章：Knife4j 接口文档与 CORS 跨域](#第十一章knife4j-接口文档与-cors-跨域)
- [第十二章：测试——验证代码正确性](#第十二章测试验证代码正确性)
- [第十三章：代码生成器与工具类](#第十三章代码生成器与工具类)
- [第十四章：综合总结——项目全景与缺失能力](#第十四章综合总结项目全景与缺失能力)

---

# 第一章：项目概览与运行

## 1.1 什么是"脚手架"？

你的项目名叫 `scaffold`，意为"脚手架"。在建筑工地上，脚手架是工人干活时站的临时铁架——房子盖好就拆掉。在编程中，**脚手架项目就是一个提前搭好的模板**，它提供了：

1. **项目结构**——代码放哪、配置放哪、测试放哪，都是事先约定好的
2. **技术选型**——用哪个 Web 框架、哪个 ORM、哪个连接池，全部帮你选好了
3. **通用代码**——统一返回格式、统一异常处理、分页工具等，不用每次都重写
4. **示例模块**——一个完整的"用户增删改查"功能，告诉你业务代码应该怎么写

你拿到脚手架后，只需要在这个基础上添加自己的业务逻辑即可，不用从零搭建。

## 1.2 项目目录总览

```
scaffold/
├── pom.xml                                 ← Maven项目定义文件（项目"蓝图"）
├── mvnw / mvnw.cmd                         ← Maven Wrapper 启动脚本
├── README.md                               ← 项目说明文档
├── .gitignore                              ← Git忽略规则
├── src/
│   ├── main/java/com/personal/scaffold/
│   │   ├── ScaffoldApplication.java        ← Spring Boot 启动入口
│   │   ├── common/                         ← 通用代码包
│   │   │   ├── constant/                   ←  常量与状态码
│   │   │   ├── exception/                  ←  异常处理
│   │   │   ├── result/                     ←  统一返回格式
│   │   │   └── util/                       ←  工具类
│   │   ├── config/                         ← 配置类
│   │   ├── generator/                      ← 代码生成器
│   │   └── modules/                        ← 业务模块（示例：用户管理）
│   │       ├── controller/                 ←  接口层（接收HTTP请求）
│   │       ├── dto/                        ←  请求参数对象
│   │       ├── entity/                     ←  数据库实体类
│   │       ├── mapper/                     ←  操作数据库的接口
│   │       └── service/                    ←  业务逻辑层
│   ├── main/resources/
│   │   ├── application.yml                 ← 主配置文件
│   │   ├── application-dev.yml             ← 开发环境配置
│   │   ├── application-prod.yml            ← 生产环境配置
│   │   ├── mapper/                         ← MyBatis XML映射文件
│   │   └── sql/                            ← 建表SQL脚本
│   └── test/                               ← 测试代码
│       ├── java/                           ←  测试Java源码
│       └── resources/                      ←  测试专用配置和SQL
└── target/                                 ← 编译输出目录（自动生成，不提交Git）
```

## 1.3 如何启动项目

这个项目使用 **Maven**（读音"梅文"）来管理。Maven 是 Java 生态中最主流的"构建工具"（Build Tool），它的作用是：

- **管理依赖**：自动下载项目需要的第三方库（Spring、MyBatis 等）
- **编译代码**：把 `.java` 文件变成 `.class` 字节码
- **运行测试**：执行所有测试用例
- **打包部署**：把整个项目打成一个可执行的 JAR 文件

项目自带 `mvnw.cmd`（Windows）和 `mvnw`（Mac/Linux），这叫做 **Maven Wrapper**（Maven 包装器）。它的好处是：**你不需要在电脑上单独安装 Maven**，脚本会自动下载正确版本的 Maven。

启动步骤（Windows PowerShell）：

```powershell
# 第一步：设置数据库密码环境变量（改成你本地MySQL的root密码）
$env:DB_PASSWORD="你的MySQL密码"

# 第二步：启动项目
.\mvnw.cmd spring-boot:run
```

命令解析：
- `.\mvnw.cmd`：运行 Maven Wrapper 脚本
- `spring-boot:run`：Maven 的一个"目标"（goal），意思是"启动 Spring Boot 应用"

执行后，Maven 会依次完成：
1. **下载依赖**：从 Maven 中央仓库下载 `pom.xml` 中声明的所有第三方库（第一次运行比较慢）
2. **编译代码**：把 `src/main/java` 下的所有 `.java` 文件编译成 `.class` 文件
3. **启动内嵌 Tomcat**：Spring Boot 内置了一个 Tomcat Web 服务器（默认监听 8080 端口）
4. **执行 SQL 初始化**：自动创建数据库和表（因为 dev 环境配置了 `sql.init.mode: always`）

启动成功后，你会看到类似这样的日志：

```
Tomcat started on port 8080 (http) with context path '/'
Started ScaffoldApplication in 3.456 seconds
```

然后访问：
- **`http://localhost:8080/doc.html`**——Knife4j 生成的接口文档页面，可以在网页上直接测试所有 API
- **`http://localhost:8080/druid/`**——Druid 数据库监控面板（用户名 `admin`，密码 `123456`）

---

# 第二章：Maven 与 pom.xml——项目蓝图详解

## 2.1 pom.xml 是什么？

`pom.xml` 位于项目根目录，全称 **Project Object Model**（项目对象模型）。它是整个项目的"身份证"和"购物清单"——记录了项目叫什么、用哪个 Java 版本、依赖哪些第三方库、怎么打包。

把 `pom.xml` 理解为：你去超市前写的购物清单。每一样东西（依赖）都有精确的名称和数量（版本号），Maven 就是这个帮你跑腿买齐东西的人。

打开 `pom.xml`，我们从第一行开始逐段解读。

## 2.2 项目身份信息（GAV坐标）

```xml
<groupId>com.personal</groupId>
<artifactId>scaffold</artifactId>
<version>0.0.1-SNAPSHOT</version>
<name>scaffold</name>
<description>个人SpringBoot脚手架</description>
```

Maven 世界里，每个项目用三个坐标唯一定位，简称 **GAV**：

| 坐标 | 全称 | 含义 | 本项目值 |
|------|------|------|----------|
| **G** | groupId | 组织/公司/团队的唯一标识，通常用倒置域名 | `com.personal` |
| **A** | artifactId | 项目/模块的名称 | `scaffold` |
| **V** | version | 版本号 | `0.0.1-SNAPSHOT` |

关于版本号 `0.0.1-SNAPSHOT`：
- `0.0.1`：主版本.次版本.修订版本（语义化版本）
- `SNAPSHOT`：快照版，表示还在开发中、不稳定。与之对应的是 `RELEASE`（正式发布版）。`SNAPSHOT` 版本的 jar 包每次构建时 Maven 都会去检查有没有更新；`RELEASE` 版本则只在本地没有缓存时才下载。

## 2.3 父 POM——继承的力量

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
    <relativePath/>
</parent>
```

这是整个项目**最重要的一行配置**。它的含义是：当前项目的 `pom.xml` **继承**了 `spring-boot-starter-parent:3.2.5` 这个父 POM。

**为什么要继承？** 父 POM 里预定义了大量配置，包括：
- **几百个第三方库的版本号**：你不用手动指定 Spring、Jackson、Hibernate 等库的版本，父 POM 已经帮你选好了兼容的版本组合
- **编译插件配置**：`maven-compiler-plugin` 已经配置好 Java 17
- **测试插件配置**：`maven-surefire-plugin`（运行测试的插件）已经配置好
- **打包插件配置**：`spring-boot-maven-plugin` 的默认配置
- **资源过滤规则**：哪些文件需要做变量替换

这就是 Spring Boot **"约定优于配置"（Convention over Configuration）**哲学的核心：只要你遵守约定（继承这个父 POM），就不需要写大段配置。

## 2.4 Java 版本与属性变量

```xml
<properties>
    <java.version>17</java.version>
    <mybatis.plus.version>3.5.9</mybatis.plus.version>
    <druid.version>1.2.20</druid.version>
    <knife4j.version>4.1.0</knife4j.version>
    <hutool.version>5.8.25</hutool.version>
    <freemarker.version>2.3.32</freemarker.version>
</properties>
```

`<properties>` 标签定义**变量**（也叫属性）。这些变量可以在 `pom.xml` 其他地方通过 `${变量名}` 引用。这样做的好处是：**集中管理版本号**——如果将来要升级 MyBatis-Plus，只需要改一处。

`java.version` 告诉编译器使用 Java 17。其它几个变量分别是项目中用到的第三方库的版本号。

## 2.5 依赖列表——14 个依赖逐一详解

依赖（Dependency）就是你的项目要用到的第三方库。每个依赖由 `groupId:artifactId:version` 三坐标定位。下面逐一讲解 14 个依赖的作用。

---

### 依赖1：spring-boot-starter-web

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```

注意它**没有写版本号**——因为父 POM 已经管理了版本。

这个依赖是 Spring Boot Web 开发的"全家桶"，它内部包含了：

| 包含的库 | 作用 |
|----------|------|
| **spring-boot-starter** | 最基础的 starter，包含自动配置、日志、YAML解析等核心能力 |
| **spring-boot-starter-tomcat** | 内嵌的 Tomcat Web 服务器（不需要外置 Tomcat） |
| **spring-webmvc** | Spring MVC 框架（处理 HTTP 请求的框架） |
| **jackson-databind** | JSON 序列化/反序列化（Java对象 ↔ JSON 互转） |

**什么是 Starter？** Spring Boot 的 `starter-*` 是一种"一站式依赖包"，把一个领域的常用库打包在一起，你引入一个 starter 就拥有了整套工具。比如 `starter-web` 引入了 Web 开发需要的所有东西。starter 本身不包含代码，只是把已有的库打包成一个方便的依赖集合。

---

### 依赖2：spring-boot-starter-validation

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
```

提供 **Jakarta Bean Validation**（参数校验）功能。引入后，你可以在 Java 类的字段上加注解来校验数据：

```java
@NotBlank(message = "用户名不能为空")  // 不能是null，也不能全是空格
@Size(max = 50, message = "用户名长度不能超过50个字符")  // 字符串最大长度
private String username;
```

这个依赖包含的是 Hibernate Validator（Jakarta Bean Validation 规范的实现）。

---

### 依赖3-6：MyBatis-Plus 四件套

```xml
<!-- 1) MyBatis-Plus 的 Spring Boot 3 集成包 -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
</dependency>

<!-- 2) MyBatis-Plus 扩展包（分页插件、自动填充、逻辑删除等） -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-extension</artifactId>
</dependency>

<!-- 3) SQL 解析器（分页插件需要它来解析和改写SQL） -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-jsqlparser</artifactId>
</dependency>

<!-- 4) 代码生成器（根据数据库表自动生成 Java 代码） -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-generator</artifactId>
</dependency>
```

**MyBatis-Plus 是什么？** 它是 MyBatis 的增强工具。MyBatis 是 Java 最流行的 ORM（对象关系映射）框架之一。ORM = Object Relational Mapping，即把 Java 对象和数据库表对应起来。

四个包各自的作用：

| 包 | 作用 |
|----|------|
| mybatis-plus-spring-boot3-starter | 核心包，集成 Spring Boot 3，提供 `BaseMapper`（自带增删改查）、`IService`/`ServiceImpl` 等基类 |
| mybatis-plus-extension | 扩展功能：分页插件 `PaginationInnerInterceptor`、自动填充 `MetaObjectHandler`、逻辑删除 `@TableLogic` |
| mybatis-plus-jsqlparser | JSqlParser SQL解析库，分页插件需要它来解析原始 SQL 并添加 `LIMIT` 子句 |
| mybatis-plus-generator | 代码生成器，连接数据库 → 读取表结构 → 生成 Entity/Mapper/Service/Controller 整套代码 |

---

### 依赖7：mysql-connector-j

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

MySQL 官方提供的 JDBC 驱动。Java 程序通过它来连接和操作 MySQL 数据库。

`<scope>runtime</scope>` 的含义：这个库**只在运行时需要**。编译代码时不需要它（你写的代码里不会直接引用这个 jar 的类），但程序启动连接数据库时必须有它。这样做可以减少编译时的类路径，也避免了意外的编译期依赖。

---

### 依赖8：druid-spring-boot-3-starter

```xml
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>druid-spring-boot-3-starter</artifactId>
</dependency>
```

阿里巴巴开源的数据库连接池。**连接池**是一个管理数据库连接的工具——它预先创建一批连接并保持活跃状态，有请求时直接从池里拿一个用，用完归还，避免了反复创建/销毁连接的开销。

Druid 除了连接池功能外，还提供：
- **SQL 监控**：记录每条 SQL 的执行时间、频率等
- **SQL 防火墙**：防止 SQL 注入攻击
- **内置监控页面**：通过 `/druid/` 访问可视化监控面板

---

### 依赖9：knife4j-openapi3-jakarta-spring-boot-starter

```xml
<dependency>
    <groupId>com.github.xiaoymin</groupId>
    <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
</dependency>
```

**Knife4j**（刀4j）是一个为 Java 项目生成在线 API 文档的工具。它基于 Swagger/OpenAPI 3 规范，提供：

- 自动扫描 Controller 注解，生成接口文档
- 网页版交互式文档（`/doc.html`），可以直接在页面上测试 API
- 支持导出离线文档

**Swagger** 和 **OpenAPI 3** 的关系：OpenAPI 是一个描述 REST API 的规范标准；Swagger 是一套实现这个规范的工具。Knife4j 是 Swagger UI 的增强版（由国内开发者维护，更适合中文场景）。

---

### 依赖10：lombok

```xml
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

Lombok 是一个"偷懒"工具——它用注解帮你自动生成 Java 中的样板代码（getter/setter/toString/构造方法等）。

`<optional>true</optional>` 的含义：这个依赖是可选的。如果其他项目引用了本项目作为依赖，不会自动传递 Lombok。更重要的是，Lombok 只在**编译时**工作（生成代码然后注入到字节码中），运行时完全不需要它，所以打包时会被排除（见 `spring-boot-maven-plugin` 的 excludes 配置）。

项目中用到的 Lombok 注解及作用：

| 注解 | 作用 | 生成什么 |
|------|------|----------|
| `@Data` | 全能注解 | `@Getter` + `@Setter` + `@ToString` + `@EqualsAndHashCode` + `@RequiredArgsConstructor` |
| `@Getter` | 只生成 getter | 所有字段的 get 方法 |
| `@Slf4j` | 日志注解 | `private static final Logger log = LoggerFactory.getLogger(类名.class);` |

---

### 依赖11：hutool-all

```xml
<dependency>
    <groupId>cn.hutool</groupId>
    <artifactId>hutool-all</artifactId>
</dependency>
```

**Hutool**（谐音"糊涂"）是一个国产 Java 工具类库，像"瑞士军刀"一样提供了大量常用工具方法：
- 日期时间处理（项目中用它处理 `Date` 的格式化和解析）
- 字符串处理（`StrUtil.isNotBlank()` 判断字符串非空）
- 集合操作、文件IO、加密解密、网络请求等等

`-all` 表示引入全部模块。项目较小的时候这样做方便；大型项目建议只引入需要的模块以减小包体积。

---

### 依赖12：freemarker

```xml
<dependency>
    <groupId>org.freemarker</groupId>
    <artifactId>freemarker</artifactId>
</dependency>
```

Apache FreeMarker 是一个**模板引擎**。它能够根据模板文件 + 数据模型生成文本输出（HTML、Java 代码等）。在这个项目中，它被 MyBatis-Plus 代码生成器用作模板引擎——代码生成器读取数据库表结构后，用 FreeMarker 模板生成 Entity.java、Mapper.java 等文件。

---

### 依赖13：spring-boot-starter-test

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

测试全家桶。`<scope>test</scope>` 表示这个依赖**只在测试时**可用——`src/main/java` 里的代码不能引用它，`src/test/java` 里的可以。

内部包含：
- **JUnit 5**（Jupiter）：Java 最主流的单元测试框架
- **Spring Boot Test**：提供 `@SpringBootTest` 注解，可以启动完整的 Spring 容器来测试
- **AssertJ**：流畅的断言库（`assertThat(x).isEqualTo(y)`）
- **Mockito**：Mock 框架（模拟对象）

---

### 依赖14：h2

```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

H2 是一个纯 Java 实现的内存数据库。`<scope>test</scope>` 表示只在测试时使用。

它的优势：**不需要安装 MySQL 就能跑测试**。测试启动时，H2 在内存中创建一个虚拟数据库，测试结束就销毁。详见第十二章。

---

## 2.6 构建插件

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
            <configuration>
                <excludes>
                    <exclude>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                    </exclude>
                </excludes>
            </configuration>
        </plugin>
    </plugins>
</build>
```

`spring-boot-maven-plugin` 是 Spring Boot 的 Maven 插件，负责：

1. **打 Fat JAR**（也叫 Uber JAR）：把项目代码 + 所有依赖的 jar 包都打进一个大 jar 里，可以直接用 `java -jar scaffold.jar` 运行，不需要单独配置 classpath
2. **排除 Lombok**：`<excludes>` 配置明确排除了 Lombok。为什么？因为 Lombok 的工作在编译阶段就完成了（生成了 getter/setter 等字节码），运行时不需要 Lombok 的 jar 包。排除它可以减小最终 jar 的体积。

---

# 第三章：Spring Boot 核心——启动入口与配置体系

## 3.1 启动类详解

打开 `ScaffoldApplication.java`：

```java
package com.personal.scaffold;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ScaffoldApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScaffoldApplication.class, args);
    }

}
```

**就这 13 行代码，启动了一个完整的 Web 服务器**（含 Tomcat、Spring MVC、数据库连接池等）。这就是 Spring Boot 的核心价值——用极少的代码启动一个功能齐全的应用。

### `main` 方法

```java
public static void main(String[] args) {
    SpringApplication.run(ScaffoldApplication.class, args);
}
```

这是标准的 Java 程序入口。`SpringApplication.run()` 是 Spring Boot 的核心启动方法，它做了以下事情：

1. **创建 Spring 容器**（`ApplicationContext`）：这就是"Spring 的世界"——所有的 Bean（Java 对象）都在容器里创建和管理
2. **自动配置**：根据 classpath 上的 jar 包，自动创建合适的 Bean（比如发现了 `mysql-connector-j`，就自动配置 `DataSource`）
3. **组件扫描**：扫描 `ScaffoldApplication` 所在包及其子包下的所有 `@Service`、`@RestController`、`@Configuration` 等注解的类，并将它们注册为 Bean
4. **启动内嵌 Web 服务器**（Tomcat），监听 8080 端口

### `@SpringBootApplication` 注解详解

这是整个 Spring Boot 中**最重要的一个注解**。它实际上是一个"组合注解"——等于同时标注了三个注解：

```
@SpringBootApplication
= @SpringBootConfiguration
  + @EnableAutoConfiguration
  + @ComponentScan
```

| 子注解 | 作用 | 大白话 |
|--------|------|--------|
| `@SpringBootConfiguration` | 标记这是 Spring Boot 的配置类 | "这里是一个配置入口" |
| `@EnableAutoConfiguration` | **开启自动配置**：Spring Boot 根据 classpath 上有什么 jar，自动猜测你需要什么 Bean | "看到 jar 包自动帮你干活" |
| `@ComponentScan` | **组件扫描**：自动扫描当前包及子包下所有带 `@Component`、`@Service`、`@Repository`、`@Controller` 等注解的类 | "自动找到你写的代码" |

**自动配置是怎么"猜测"的？**

以数据源（DataSource）为例：Spring Boot 发现 classpath 上有 `mysql-connector-j`（MySQL驱动）和 `druid-spring-boot-3-starter`（Druid连接池），于是自动创建了一个 `DruidDataSource` Bean，并读取 `application-dev.yml` 中的数据库连接 URL、用户名、密码来配置它。你不需要写任何一行 Java 配置代码。

**组件扫描的范围是什么？**

Spring 扫描 `ScaffoldApplication` 所在包（`com.personal.scaffold`）及其所有子包。所以 `com.personal.scaffold.modules.controller.UserController` 能被扫描到，而 `com.other.xxx` 就扫描不到。

这就是为什么所有的业务代码都要放在启动类所在包的**同级或子级**——否则 Spring 找不到它们。

## 3.2 配置文件体系

Spring Boot 的配置写在 `src/main/resources/` 下的 YAML（`.yml`）或 Properties（`.properties`）文件中。

**什么是 YAML？** YAML（发音"呀美尔"，Yet Another Markup Language）是一种人类友好的数据序列化格式。和 Properties 对比：

```properties
# Properties 格式（用 . 和 = 表达层级）
spring.datasource.url=jdbc:mysql://localhost:3306/scaffold_dev
spring.datasource.username=root
```

```yaml
# YAML 格式（用缩进表达层级）
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/scaffold_dev
    username: root
```

YAML 用**缩进**（空格，不允许用Tab）表示层级关系，更直观。本项目全部使用 YAML。

## 3.3 主配置文件 application.yml 逐行解读

```yaml
spring:
  application:
    name: scaffold
  profiles:
    active: dev
```

| 配置项 | 含义 |
|--------|------|
| `spring.application.name` | 应用名称，用于日志、监控等场景识别 |
| `spring.profiles.active` | **激活哪个 Profile**：这里设为 `dev`，意味着 Spring 会加载 `application.yml` + `application-dev.yml` |

---

```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/*.xml
  type-aliases-package: com.personal.scaffold.modules.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: isDeleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

| 配置项 | 含义 |
|--------|------|
| `mapper-locations` | MyBatis XML 映射文件的位置。`classpath*:/mapper/*.xml` 表示扫描 classpath 下所有 jar 包中 `/mapper/` 目录下的 `.xml` 文件 |
| `type-aliases-package` | 实体类的包路径。MyBatis 在 XML 中引用实体时可以写短类名（`SysUser`）而不是全限定名（`com.personal.scaffold.modules.entity.SysUser`） |
| `map-underscore-to-camel-case` | **下划线转驼峰**：数据库字段 `user_name` 自动映射到 Java 属性 `userName`。设为 `true` 后不用手动写映射 |
| `log-impl` | SQL 日志输出方式：`StdOutImpl` 把 SQL 打印到控制台（适合开发调试，生产环境应该关掉） |
| `logic-delete-field` | 逻辑删除的标记字段名 |
| `logic-delete-value` | 逻辑删除的值（`1` = 已删除） |
| `logic-not-delete-value` | 未删除的值（`0` = 未删除） |

**什么是逻辑删除？** 普通删除（物理删除）会从数据库中彻底删除这一行数据。逻辑删除只是把 `is_deleted` 字段设为 `1`，数据还在。这样做的好处是数据可恢复，也便于审计。第九章会详细讲。

## 3.4 Profile 机制——一套代码，多套环境

在真实开发中，至少有三个环境：

| 环境 | 说明 | 谁来部署 |
|------|------|----------|
| **dev（开发）** | 程序员的本地电脑 | 你自己 |
| **test（测试）** | 测试服务器 | 测试团队 |
| **prod（生产）** | 线上用户正在用的服务器 | 运维团队 |

每个环境的数据配置完全不同：
- 开发环境：连本地 MySQL，打印详细日志，开启调试工具
- 测试环境：连测试服务器的 MySQL，日志级别适中
- 生产环境：连生产 MySQL（或云数据库），不打印 SQL 日志，必须关闭 Druid 监控和 Knife4j 文档（安全考虑）

**Profile 就是用来区分这些环境的**。你写一套代码，通过切换 Profile 来适配不同环境的配置。

Spring Boot 的 Profile 加载规则是：
1. 先加载 `application.yml`（主配置，所有环境共享的配置）
2. 再加载 `application-{profile}.yml`（特定环境的配置，覆盖或补充主配置的同名项）

本项目激活的是 `dev`，所以加载顺序是：`application.yml` → `application-dev.yml`。

### dev 环境配置详解（application-dev.yml）

```yaml
server:
  port: 8080
```

`server.port`：Tomcat 监听的端口号，默认就是 8080。改了这里就改了服务端口。

---

```yaml
spring:
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: ${DB_URL:jdbc:mysql://localhost:3306/scaffold_dev?useSSL=false&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true&serverTimezone=Asia/Shanghai&characterEncoding=utf-8}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:}
```

| 配置项 | 含义 |
|--------|------|
| `type` | 指定连接池的类型为 Druid |
| `driver-class-name` | JDBC 驱动类名。`com.mysql.cj.jdbc.Driver` 是 MySQL 8.x 的驱动 |
| `url` | 数据库连接地址 |
| `username` | 数据库用户名 |
| `password` | 数据库密码 |

### 环境变量占位符语法 `${变量名:默认值}`

这是非常重要的一种写法。`${DB_URL:jdbc:mysql://...}` 的含义是：

1. **先查环境变量** `DB_URL`：如果系统设置了 `DB_URL` 环境变量，就用它的值
2. **如果没有设置**：使用冒号后面的默认值

为什么要这样设计？因为密码不能写死在配置文件里（尤其提交到 Git 后所有人都能看到）。正确的做法是：

```powershell
# 启动前设置环境变量，密码不写入文件
$env:DB_PASSWORD="我的真实密码"
.\mvnw.cmd spring-boot:run
```

### 数据库 URL 参数解析

```
jdbc:mysql://localhost:3306/scaffold_dev
  ?useSSL=false
  &allowPublicKeyRetrieval=true
  &createDatabaseIfNotExist=true
  &serverTimezone=Asia/Shanghai
  &characterEncoding=utf-8
```

| 参数 | 含义 |
|------|------|
| `useSSL=false` | 开发环境不使用 SSL 加密（生产应该开启） |
| `allowPublicKeyRetrieval=true` | 允许客户端从服务器获取公钥（MySQL 8 新认证方式需要） |
| `createDatabaseIfNotExist=true` | **如果数据库不存在则自动创建**（dev 专用，prod 不应该有这个） |
| `serverTimezone=Asia/Shanghai` | 设置时区为东八区（中国标准时间），避免时间存错 |
| `characterEncoding=utf-8` | 字符编码为 UTF-8，保证中文不乱码 |

---

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 100MB
```

| 配置项 | 含义 |
|--------|------|
| `max-file-size` | 单个上传文件的最大大小（10MB） |
| `max-request-size` | 整个请求的最大大小（100MB，因为一次请求可能包含多个文件） |

---

```yaml
spring:
  sql:
    init:
      mode: always
      schema-locations: classpath:sql/sys_user.sql
```

- `sql.init.mode: always`：**每次启动都执行 SQL 初始化脚本**。其他可选值：`never`（不执行）、`embedded`（仅在嵌入式数据库如 H2 时执行）
- `schema-locations`：SQL 脚本的位置（`classpath:sql/sys_user.sql` 即 `src/main/resources/sql/sys_user.sql`）

这个配置使得开发环境下每次启动项目都会自动建库建表，不需要手动操作数据库。

---

```yaml
knife4j:
  enable: true
```

Knife4j（API文档）在开发环境开启，生产环境关闭。注意 `knife4j` 和 Spring Boot 的 `spring:` 是平级的，说明这是 Knife4j 框架自己定义的配置前缀。

### prod 环境对比（application-prod.yml）

生产环境与开发环境的关键区别：

| 配置 | dev | prod | 原因 |
|------|-----|------|------|
| pool `max-active` | 20 | 50 | 生产并发用户多，需要更多连接 |
| pool `initial-size` | 5 | 10 | 生产启动时就多准备一些连接 |
| `slow-sql-millis` | 2000ms | 1000ms | 生产对性能要求更严格 |
| Druid 监控页 | ON | OFF | 安全：不能把数据库监控暴露到公网 |
| Knife4j 文档 | ON | OFF | 安全：不能让外人看到 API 文档 |
| `createDatabaseIfNotExist` | 有 | 无 | 生产数据库应该由 DBA 预先创建 |
| URL 默认库名 | `scaffold_dev` | `scaffold_prod` | 不同环境用不同数据库 |

## 3.5 Spring 容器与 Bean 的概念

在继续之前，需要理解两个 Spring 核心概念：

**Spring 容器（ApplicationContext）：**
可以想象成一个大工厂。你告诉它"我需要什么"，它就会把创建好的对象给你。你不需要用 `new` 来创建对象——Spring 帮你创建、管理、装配。

**Bean：**
被 Spring 容器管理的对象就叫 Bean。一个类只要标注了 `@Service`、`@RestController`、`@Configuration`、`@Bean` 等注解，Spring 就会创建它的实例并放入容器。其他需要它的地方（比如 Controller 需要 Service），Spring 会自动注入。

```java
// 这是一个 Bean
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
    // ...
}

// 这另一个 Bean 需要前者时，通过构造函数声明即可
@RestController
public class UserController {
    private final UserService userService;

    // Spring 自动把 UserService 的 Bean 传入这个构造函数
    public UserController(UserService userService) {
        this.userService = userService;
    }
}
```

**IoC（控制反转）和 DI（依赖注入）：**

- **IoC（Inversion of Control，控制反转）：** 以前是你控制对象的创建（`new UserService()`），现在是 Spring 控制。控制权反转了。
- **DI（Dependency Injection，依赖注入）：** Spring 把 Controller 需要的 Service 自动传进去，就像"注入"了一样。

IoC 是思想，DI 是实现方式。日常开发中这两个词经常混用。

---

# 第四章：分层架构——一次请求的完整旅程

## 4.1 三层架构模型

几乎所有 Web 后端项目都遵循**三层架构**（Three-Tier Architecture）：

```
┌──────────────────────────────────────────────┐
│                  浏览器 / Postman               │
└──────────────────┬───────────────────────────┘
                   │  HTTP 请求 (GET /user/1)
                   ▼
┌──────────────────────────────────────────────┐
│  Controller 层 （接口层/表现层）                 │
│  职责：接收 HTTP 请求，参数校验，调用 Service，  │
│        返回 JSON 响应                           │
│  文件：UserController.java                     │
└──────────────────┬───────────────────────────┘
                   │ 调用 userService.getUser(id)
                   ▼
┌──────────────────────────────────────────────┐
│  Service 层 （业务逻辑层）                       │
│  职责：核心业务逻辑，校验业务规则，               │
│        调用 Mapper，抛业务异常                    │
│  文件：UserService.java / UserServiceImpl.java │
└──────────────────┬───────────────────────────┘
                   │ 调用 baseMapper.selectById(id)
                   ▼
┌──────────────────────────────────────────────┐
│  Mapper 层 （数据访问层 / DAO 层）              │
│  职责：操作数据库，执行 SQL（增删改查）           │
│  文件：UserMapper.java / UserMapper.xml        │
└──────────────────┬───────────────────────────┘
                   │  SQL 操作
                   ▼
┌──────────────────────────────────────────────┐
│              MySQL 数据库                       │
│              表：sys_user                       │
└──────────────────────────────────────────────┘
```

**黄金规则：每一层只和它下面的一层交互**
- Controller 只能调用 Service
- Service 只能调用 Mapper
- Controller 不应该直接调用 Mapper

这样做的好处是**职责清晰**：改了数据库表结构，只需要改 Mapper 层；加了新的业务规则，只需要改 Service 层；换了前端框架，Controller 层不需要动。

## 4.2 模型对象分类——Entity vs DTO vs Result

在这个架构中，数据在不同层之间传输，但**不同层使用不同的对象类型**：

| 类型 | 位置 | 作用 | 示例 |
|------|------|------|------|
| **Entity（实体）** | Mapper ↔ Service | 与数据库表一一对应 | `SysUser` |
| **DTO（数据传输对象）** | Controller ← 前端 | 定义 API 接收的参数格式 | `UserDTO`, `UserPageQueryDTO` |
| **Result（返回体）** | Controller → 前端 | 统一包装所有响应 | `Result<T>` |

**为什么要分三种？直接用一个 SysUser 不行吗？**

- Entity 的 `password` 字段（密码）不能通过 API 返回给前端
- API 输入的字段（如分页查询的 `pageNum`）不是数据库的字段
- 统一返回格式（`{code, message, data}`）需要一个额外的包装层

分离的好处：**数据库结构和 API 契约可以独立演化**。今天数据库加了新字段，不影响已有 API。

## 4.3 一次完整的"新增用户"请求走读

以下是 `POST /user` 请求的完整数据流，帮助你建立全局视角：

### 步骤1：前端发送请求

```
POST /user
Content-Type: application/json

{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "phone": "13800000000"
}
```

### 步骤2：UserController 接收

```java
@PostMapping({"", "/add"})
public Result<Long> add(@Valid @RequestBody UserDTO userDTO) {
    return Result.success(userService.createUser(userDTO));
}
```

- `@PostMapping({"", "/add"})` 把这个方法映射到 `POST /user` 和 `POST /user/add` 两个路径
- `@RequestBody` 告诉 Spring：把 HTTP 请求的 JSON body 反序列化为 `UserDTO` 对象
- `@Valid` 触发参数校验（第七章详讲）
- 调用 `userService.createUser(userDTO)`，传入 DTO，获得新用户的 ID

### 步骤3：UserServiceImpl 处理业务逻辑

```java
public Long createUser(UserDTO userDTO) {
    checkUsernameUnique(userDTO.getUsername(), null);  // 检查用户名是否已存在
    SysUser sysUser = new SysUser();
    BeanUtils.copyProperties(userDTO, sysUser);  // 把 DTO 的属性复制到 Entity
    save(sysUser);  // 调用 IService 的 save() 方法插入数据库
    return sysUser.getId();  // 返回自增生成的 ID
}
```

- `BeanUtils.copyProperties(source, target)` 是 Spring 提供的方法，把两个对象中**同名字段的值**从 source 复制到 target
- `save()` 是从父类 `ServiceImpl` 继承来的方法，它自动生成 `INSERT INTO sys_user (...) VALUES (...)` 并执行

### 步骤4：MyBatis-Plus 执行 SQL

MyBatis-Plus 自动生成并执行的 SQL（控制台可以看到）：

```sql
INSERT INTO sys_user (username, password, nickname, phone, create_time, update_time)
VALUES ('zhangsan', '123456', '张三', '13800000000', '2026-06-24 15:30:00', '2026-06-24 15:30:00')
```

注意 `create_time` 和 `update_time` 是自动填充的（第九章讲解），`id` 是数据库自增的，都无需手动设置。

### 步骤5：返回 JSON 响应

Controller 收到 `userService.createUser()` 返回的 `Long` 值（假设是 `1`），包装为：

```java
Result.success(1L)
// → { "code": 20000, "message": "操作成功", "data": 1 }
```

Jackson 自动把 `Result` 对象序列化为 JSON 字符串，通过 HTTP Response 返回给前端。

---

# 第五章：Controller 层——REST 接口设计

## 5.1 @RestController 注解

```java
@RestController
@RequestMapping("/user")
@Tag(name = "用户接口")
public class UserController {
```

**`@RestController`** = `@Controller` + `@ResponseBody`：
- `@Controller` 告诉 Spring：这是一个控制器 Bean，请扫描并管理它
- `@ResponseBody` 告诉 Spring：这个类里所有方法的返回值都直接序列化为 JSON，不跳转页面

**`@RequestMapping("/user")`** 设定这个 Controller 的**路径前缀**为 `/user`。后面每个方法的路径都会拼接在这个前缀后面。比如 `@PostMapping("/add")` 实际路径是 `/user/add`。

**`@Tag(name = "用户接口")`** 是 Swagger（OpenAPI 3）的注解，在 Knife4j 文档页面上显示分组名称。

## 5.2 构造函数注入

```java
private final UserService userService;

public UserController(UserService userService) {
    this.userService = userService;
}
```

这是**构造函数注入**——Spring 创建 UserController 时，发现构造函数参数里需要 `UserService`，就自动从容器中找到 `UserService` 的 Bean 传进来。`final` 确保这个引用不会被修改。

为什么用构造函数注入而不是 `@Autowired` 字段注入？

```java
// 不推荐的写法（字段注入）
@Autowired
private UserService userService;
```

构造函数注入的优点：
1. `final` 保证不可变性（更安全）
2. 依赖明确：一看构造函数就知道这个类需要哪些依赖
3. 单元测试方便：可以直接 `new UserController(mockUserService)` 而不用启动 Spring

## 5.3 HTTP 方法注解

Spring 提供了以下注解来映射 HTTP 方法，这些都是 `@RequestMapping` 的快捷方式：

| 注解 | HTTP 方法 | CRUD 操作 | 示例 |
|------|-----------|-----------|------|
| `@PostMapping` | POST | Create（创建） | `@PostMapping("/add")` |
| `@GetMapping` | GET | Read（读取） | `@GetMapping("/{id}")` |
| `@PutMapping` | PUT | Update（更新） | `@PutMapping("/{id}")` |
| `@DeleteMapping` | DELETE | Delete（删除） | `@DeleteMapping("/{id}")` |

这些注解可以接受**一个路径数组**（`{}` 里面放多个路径字符串）：

```java
@PostMapping({"", "/add"})     // 同时响应 POST /user 和 POST /user/add
@GetMapping({"/{id}", "/get/{id}"})  // 同时响应 GET /user/1 和 GET /user/get/1
```

为什么要提供多个路径？这是为了兼容不同的 API 风格偏好：
- RESTful 风格：`POST /user`，`GET /user/1`
- 传统风格：`POST /user/add`，`GET /user/get/1`

## 5.4 接收请求参数

### @PathVariable——路径变量

```java
@DeleteMapping({"/{id}", "/delete/{id}"})
public Result<?> delete(@PathVariable Long id) {
```

`@PathVariable` 提取 URL 路径中的变量。比如访问 `DELETE /user/5`：
- `{id}` 匹配到 `5`
- `@PathVariable Long id` 将 `"5"` 转换为 `Long` 类型并赋值给 `id` 参数

注意这里 `@PathVariable` 没有写 `("id")`，这是因为**方法参数名和路径变量名相同**时，可以省略 name 属性。

### @RequestBody——请求体

```java
@PostMapping({"", "/add"})
public Result<Long> add(@Valid @RequestBody UserDTO userDTO) {
```

`@RequestBody` 获取 HTTP 请求 body 中的内容，并用 Jackson 将 JSON 反序列化为指定的 Java 对象：

```
输入 JSON:                     反序列化为:
{                                UserDTO {
  "username": "zhangsan",  →      username = "zhangsan"
  "password": "123456",    →      password = "123456"
  "nickname": "张三",       →      nickname = "张三"
  "phone": "13800000000"   →      phone = "13800000000"
}                                }
```

Jackson 的工作原理：通过 Lombok `@Data` 生成的 setter 方法设置字段值，或者通过反射直接访问字段。它支持 String→Long、String→Boolean 等自动类型转换。

## 5.5 返回数据

```java
public Result<Long> add(...)              // 返回具体类型
public Result<?> delete(...)               // 返回通配符类型（没有有意义的数据）
public Result<IPage<SysUser>> page(...)    // 返回泛型嵌套类型
```

- `Result<Long>`：告诉前端和文档，`data` 字段里是一个 `Long` 类型的值（新增用户的 ID）
- `Result<?>`：`?` 是 Java 通配符，意思是"data 里没东西（null）"。用于删除和修改操作——操作成功，但没有数据需要返回
- `Result<IPage<SysUser>>`：`data` 里是一个分页结果对象

**特别注意**：`page()` 方法的参数 `UserPageQueryDTO` 没有 `@RequestBody` 注解。因为它是 GET 请求，GET 请求的 body 在一些 HTTP 客户端中不被支持。Spring 会自动把 URL 中的查询参数绑定到 DTO 的属性上：

```
GET /user/page?pageNum=1&pageSize=10&username=zhang
```

Spring 自动将 `pageNum=1` → `queryDTO.setPageNum(1L)`，`pageSize=10` → `queryDTO.setPageSize(10L)`。

## 5.6 @Valid 注解

出现在两个地方：

```java
public Result<Long> add(@Valid @RequestBody UserDTO userDTO) {      // POST / PUT
public Result<IPage<SysUser>> page(@Valid UserPageQueryDTO queryDTO) {  // GET
```

`@Valid` 告诉 Spring：在调用这个方法之前，先对参数对象做校验。校验规则定义在 DTO 的字段注解上（第七章详细讲）。

## 5.7 @Operation 注解

```java
@Operation(summary = "新增用户")
@PostMapping({"", "/add"})
```

来自 OpenAPI 3（Swagger），在 Knife4j 文档页面上显示这个接口的中文说明。`summary` 是简短摘要，还有 `description` 可以写更长的说明。

---

# 第六章：统一返回与异常处理

这是本项目的**最核心、最精彩**的部分。它定义了"API和前端之间如何沟通"的完整协议。

## 6.1 Result<T>——统一返回结构

```java
@Data
public class Result<T> implements Serializable {
    private int code;
    private String message;
    private T data;
```

| 字段 | 类型 | 含义 | 示例 |
|------|------|------|------|
| `code` | `int` | 状态码，给**程序**读取 | `20000`（成功）, `40000`（参数错误）, `50000`（系统异常） |
| `message` | `String` | 提示信息，给**人**阅读 | `"操作成功"`, `"用户名不能为空"` |
| `data` | `T`（泛型） | 实际的业务数据，类型灵活 | `1`（ID）, `{...}`（用户对象）, `null`（操作类接口） |

**`<T>` 泛型**让 `data` 字段的类型可以变化：`Result<Long>` 时 data 是 Long，`Result<SysUser>` 时 data 是 SysUser。

**`implements Serializable`**：序列化接口。当需要把对象存入 Redis 缓存或在网络间传输时，Java 需要序列化机制。`Result` 实现了它以备不时之需（虽然大多数场景不需要，但这是个好习惯）。

### 构造函数设为 private

```java
private Result() {}
private Result(int code, String message, T data) {
    this.code = code;
    this.message = message;
    this.data = data;
}
```

`private` 意味着外部不能直接 `new Result(...)`。只能通过下面的静态工厂方法创建。

### 静态工厂方法

```java
public static <T> Result<T> success()          // 无数据成功
public static <T> Result<T> success(T data)     // 带数据成功
public static <T> Result<T> fail(int code, String message)   // 失败（手动指定code和msg）
public static <T> Result<T> fail(ResultCode code)            // 失败（用状态码枚举）
```

**静态工厂方法比构造函数的优势：**
- 语义清晰：`Result.success(data)` 读起来就像一句话
- 封装了创建逻辑：`success()` 自动填好 `SUCCESS` 的 code 和 message

## 6.2 ResultCode——状态码枚举

```java
@Getter
public enum ResultCode {
    SUCCESS(20000, "操作成功"),
    PARAM_ERROR(40000, "参数校验失败"),
    SYSTEM_ERROR(50000, "系统异常"),
    BUSINESS_ERROR(60000, "业务异常"),
    USER_NOT_EXIST(60001, "用户不存在"),
    USER_ALREADY_EXIST(60002, "用户已存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
```

**枚举（enum）** 是 Java 的一种特殊类，用于定义**固定的一组常量**。每个枚举值（`SUCCESS`、`PARAM_ERROR`...）都是 `ResultCode` 类型的一个实例，包含 `code` 和 `message` 两个属性。

**状态码编号规则：**

| 范围 | 含义 | 英文 |
|------|------|------|
| 20000 | 成功 | Success |
| 40000 | 客户端错误（参数不对） | Client Error |
| 50000 | 服务器内部错误 | Server Error |
| 60000 | 业务逻辑错误 | Business Error |
| 60001+ | 具体业务错误（如用户不存在） | Specific Business Error |

这个设计参考了 HTTP 状态码的理念（200=OK, 400=Bad Request, 500=Internal Server Error），但定义在业务层面。

**Lombok `@Getter`** 只生成 getter——枚举的值是不可变的（`final`），不需要 setter。

**构造函数是 private 的**（默认）：枚举的实例在类内部已经定义好了，外部不能 `new ResultCode(...)`。

## 6.3 BusinessException——自定义异常

```java
@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());     // 把 "用户不存在" 传给父类 RuntimeException 的 message
        this.code = resultCode.getCode();   // 保存 60001
    }

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.BUSINESS_ERROR.getCode();  // 默认 60000
    }
}
```

**为什么继承 `RuntimeException`？**
Java 有两类异常：
- **Checked Exception**（受检异常）：必须在方法签名上用 `throws` 声明，调用方必须 try-catch 或继续 throws
- **Unchecked Exception**（不受检异常，即 `RuntimeException` 及其子类）：不需要声明 throws

`BusinessException` 是 `RuntimeException`，你在任何地方抛出它都不需要修改方法签名。它会在调用栈中一路向上传递，直到被全局异常处理器捕获。

**两个构造函数提供灵活性：**
- `BusinessException(ResultCode.USER_NOT_EXIST)`：用预定义的状态码，code 和 message 都来自枚举
- `BusinessException("自定义错误信息")`：临时抛一个业务异常，code 默认为 60000

**`super(resultCode.getMessage())`**：调用父类 `RuntimeException` 的构造函数，设置异常的 message。所以 `e.getMessage()` 返回的是 `"用户不存在"`。

## 6.4 GlobalExceptionHandler——全局异常处理

这就是 **"统一返回"的最终保障**。无论程序的哪个角落抛了异常，这个类都能捕获并返回一个格式统一的 JSON 错误响应。

```java
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
```

**`@Slf4j`**：Lombok 注解，自动生成 `private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);`，可以直接写 `log.warn(...)` 或 `log.error(...)`。

**`@RestControllerAdvice`**：这是一个"全局拦截器"注解。它是 `@ControllerAdvice` + `@ResponseBody` 的组合——告诉 Spring："这个类里的方法能拦截所有 Controller 抛出的异常，且返回值序列化为 JSON"。

下面逐一看 8 个异常处理器：

---

### 处理器1：BusinessException

```java
@ExceptionHandler(BusinessException.class)
public Result<?> business(BusinessException e) {
    log.warn("业务异常: {}", e.getMessage());
    return Result.fail(e.getCode(), e.getMessage());
}
```

- `@ExceptionHandler(BusinessException.class)` 告诉 Spring：这个方法专门捕获 `BusinessException` 类型的异常
- `log.warn(...)`：业务异常是预期内的（用户不存在、用户名重复），只需要**警告**级别（warn），不需要错误级别（error）
- `Result.fail(e.getCode(), e.getMessage())`：用异常中保存的 code 和 message 构造错误响应

---

### 处理器2-3：参数校验异常

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public Result<?> methodArgumentNotValid(MethodArgumentNotValidException e) {
    return Result.fail(ResultCode.PARAM_ERROR.getCode(), fieldErrorMessage(e));
}

@ExceptionHandler(BindException.class)
public Result<?> bind(BindException e) {
    return Result.fail(ResultCode.PARAM_ERROR.getCode(), fieldErrorMessage(e));
}
```

这两个异常都表示"参数校验未通过"：
- `MethodArgumentNotValidException`：`@Valid` 校验 `@RequestBody` 时失败（POST/PUT 请求体 JSON 参数不合法）
- `BindException`：`@Valid` 校验 GET 请求的参数时失败

两者都调用私有方法 `fieldErrorMessage(e)` 来提取具体哪个字段校验失败了：

```java
private String fieldErrorMessage(BindException e) {
    List<FieldError> errors = e.getBindingResult().getFieldErrors();
    StringBuilder sb = new StringBuilder();
    errors.forEach(error -> sb.append(error.getField()).append(":").append(error.getDefaultMessage()).append(";"));
    return sb.toString();
}
```

`FieldError` 包含两个关键信息：
- `getField()`：哪个字段失败（如 `"username"`）
- `getDefaultMessage()`：注解中定义的 message（如 `"用户名不能为空"`）

最终返回给前端的 message 类似：`"username:用户名不能为空; phone:手机号格式不正确;"`

---

### 处理器4-6：其他参数错误

```java
@ExceptionHandler(ConstraintViolationException.class)
public Result<?> constraintViolation(ConstraintViolationException e) { ... }

@ExceptionHandler(MissingServletRequestParameterException.class)
public Result<?> missingServletRequestParameter(MissingServletRequestParameterException e) {
    return Result.fail(ResultCode.PARAM_ERROR.getCode(), e.getParameterName() + ":不能为空");
}

@ExceptionHandler(MethodArgumentTypeMismatchException.class)
public Result<?> methodArgumentTypeMismatch(MethodArgumentTypeMismatchException e) {
    return Result.fail(ResultCode.PARAM_ERROR.getCode(), e.getName() + ":参数类型错误");
}
```

| 异常 | 触发场景 | 示例 |
|------|----------|------|
| `ConstraintViolationException` | 方法参数校验失败 | Controller 方法参数上有 `@NotBlank` 等注解 |
| `MissingServletRequestParameterException` | 缺少必需的请求参数 | 接口要求 `?name=xxx`，但前端没传 |
| `MethodArgumentTypeMismatchException` | 参数类型转换失败 | 传了 `/user/abc`，但 `{id}` 要求是 Long |

### 处理器7：HttpMessageNotReadableException

```java
@ExceptionHandler(HttpMessageNotReadableException.class)
public Result<?> httpMessageNotReadable(HttpMessageNotReadableException e) {
    return Result.fail(ResultCode.PARAM_ERROR.getCode(), "请求体格式错误");
}
```

触发场景：请求体 JSON 格式错误（比如少写了引号或大括号）。Jackson 无法解析时抛出。

### 处理器8：Exception——兜底

```java
@ExceptionHandler(Exception.class)
public Result<?> all(Exception e) {
    log.error("系统异常", e);
    return Result.fail(ResultCode.SYSTEM_ERROR);
}
```

这是**最后一道防线**——`Exception.class` 是所有异常的父类。上面 7 个处理器都没有匹配的异常会落入这里。它记录完整的错误堆栈（`log.error("系统异常", e)`），返回 `50000` 的通用系统错误。

**重要**：这个兜底处理器保证了**前端不会收到 Spring Boot 默认的错误页面**（白标签错误页），而是总收到格式一致的 `{"code":50000, "message":"系统异常", "data":null}`。

### DispatcherServlet 的异常分发机制

当 Controller 内部抛出异常时，Spring MVC 的 `DispatcherServlet` 会按照**异常继承树**从子类到父类查找匹配的 `@ExceptionHandler`：

```
BusinessException  → 匹配 handler 1（BusinessException）
NullPointerException  → 跳过 handler 1-7，匹配 handler 8（Exception）
```

所以处理器之间的顺序不重要——Spring 会自动选择最精确匹配的那个。

## 6.5 CommonConstant——常量类

```java
public class CommonConstant {
    public static final Integer DEFAULT_PAGE_NUM = 1;
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    public static final Integer NOT_DELETED = 0;
    public static final Integer DELETED = 1;

    private CommonConstant() {}
}
```

- `public static final`：类级别的常量，所有地方用 `CommonConstant.DEFAULT_PAGE_NUM` 引用
- `private` 构造函数：阻止外部 `new CommonConstant()`——这个类不需要实例化，纯粹是存放常量的地方
- `Integer` 而非 `int`：虽然用包装类型有微小的性能开销，但这允许这些常量用于需要对象的场景（泛型、集合等）

---

# 第七章：参数校验——Jakarta Bean Validation

## 7.1 为什么要校验？

思考一个问题：Service 层能不能假设前端传来的数据一定是合法的？

**不能。** 前端可以被绕过（任何人打开浏览器开发者工具就能改 JavaScript），不能信任客户端传过来的任何数据。

所以后端必须在数据进入业务逻辑之前做校验。Spring 的做法是：在 Controller 接收参数时就校验，不合法直接拒绝，不进 Service。

## 7.2 UserDTO 上的校验注解

```java
@Data
public class UserDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过50个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password;

    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    @Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
    private String phone;
}
```

逐一讲解每个注解：

### @NotBlank

```java
@NotBlank(message = "用户名不能为空")
```

来自 `jakarta.validation.constraints.NotBlank`。校验规则：

| 值 | 是否通过 |
|-----|----------|
| `"zhangsan"` | 通过 |
| `null` | 不通过 |
| `""`（空字符串） | 不通过 |
| `"   "`（全是空格） | 不通过 |

`@NotBlank` 是最严格的"非空"校验。与之对比还有两个相关注解：
- `@NotNull`：只拒绝 `null`，但允许空字符串 `""`
- `@NotEmpty`：拒绝 `null` 和空字符串 `""`，但允许全是空格 `"   "`

### @Size

```java
@Size(max = 50, message = "用户名长度不能超过50个字符")
```

限制字符串长度（或者集合大小）。常用属性：
- `max`：最大长度
- `min`：最小长度
- `message`：校验失败时显示的错误信息

### @Pattern

```java
@Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
```

用正则表达式（regex）校验字符串格式。逐个拆解 `^$|^1\\d{10}$`：

| 部分 | 含义 |
|------|------|
| `^$` | 空字符串也可以（手机号是可选的） |
| `\|` | 或者 |
| `^1\\d{10}$` | 以 `1` 开头，10 位数字，然后结束（即`1` + 10位数字 = 11位手机号） |

为什么 Java 里写 `\\d` 而不是 `\d`？因为 Java 字符串中 `\` 本身是转义字符，`\\` 代表一个字面意义上的 `\`。所以 `\\d` 在 Java 里表示一个真正的 `\d`（正则中的数字匹配符）。

如果字段为 `null`，`@Pattern` **不会校验**（自动放行）。如果字段不为 null 且不匹配正则，才报错。这个设计很实用——可选字段填了就校验格式，不填也无妨。

### 数值校验注解 @Min / @Max

这两个出现在 `UserPageQueryDTO` 中：

```java
@Data
@Schema(description = "用户分页查询参数")
public class UserPageQueryDTO {
    @Min(value = 1, message = "页码不能小于1")
    private Long pageNum = CommonConstant.DEFAULT_PAGE_NUM.longValue();  // 默认值 1

    @Min(value = 1, message = "每页条数不能小于1")
    @Max(value = 100, message = "每页条数不能超过100")
    private Long pageSize = CommonConstant.DEFAULT_PAGE_SIZE.longValue();  // 默认值 10

    private String username;
}
```

- `@Min(value = 1)`：值必须 >= 1
- `@Max(value = 100)`：值必须 <= 100（防止前端传 `pageSize=99999` 把数据库打爆）

字段的默认值 `=` 在 Java 层面生效：如果前端不传 `pageNum` 参数，Spring 不会覆盖掉这个默认值，直接使用 `1`。

**`@Schema`** 是 Knife4j/Swagger 的注解，`description` 会显示在接口文档页面上作为字段说明。

## 7.3 @Valid 的触发机制

```java
public Result<Long> add(@Valid @RequestBody UserDTO userDTO) { ... }
public Result<IPage<SysUser>> page(@Valid UserPageQueryDTO queryDTO) { ... }
```

**`@Valid`** 标注在方法参数上，告诉 Spring：

1. 在调用这个方法之前，先检查这个参数的校验注解
2. 如果校验失败，**不执行方法体**，直接抛出异常（POST 请求体抛 `MethodArgumentNotValidException`）
3. 全局异常处理器捕获该异常，转换为 `Result.fail(40000, "username:用户名不能为空;...")`

整个过程是自动的——你只需要在 DTO 上加注解，在 Controller 参数上加 `@Valid`，剩下的全由 Spring 和 GlobalExceptionHandler 处理。

---

# 第八章：MyBatis-Plus ORM——数据库操作（基础）

## 8.1 ORM 是什么？

**ORM = Object Relational Mapping（对象关系映射）**

对比有 ORM 和没有 ORM 的区别：

没有 ORM（原生 JDBC）：
```java
// 你要手写 SQL，手动取每个字段，手动类型转换
Connection conn = dataSource.getConnection();
PreparedStatement ps = conn.prepareStatement("INSERT INTO sys_user (username, password) VALUES (?, ?)");
ps.setString(1, user.getUsername());
ps.setString(2, user.getPassword());
ps.executeUpdate();
```

有 ORM（MyBatis-Plus）：
```java
// 一句话搞定
userMapper.insert(sysUser);
```

ORM 的核心价值：**把 Java 对象和数据库行自动互转**，你不用手写拼接 SQL 和获取字段的代码。

## 8.2 SysUser——实体类详解

```java
@Data
@TableName("sys_user")
@Schema(description = "系统用户")
public class SysUser {
```

`@TableName("sys_user")`：明确指定这个类映射到 `sys_user` 这张表。如果不写这个注解，MyBatis-Plus 会默认把类名转换为下划线作为表名（`SysUser` → `sys_user`），结果是相同的。

### 主键注解 @TableId

```java
@TableId(type = IdType.AUTO)
private Long id;
```

- `@TableId`：标记这个字段是**主键**（PRIMARY KEY）
- `type = IdType.AUTO`：主键的生成策略为**数据库自增**——由 MySQL 的 `AUTO_INCREMENT` 生成

其他常用的 `IdType`：

| 类型 | 含义 |
|------|------|
| `AUTO` | 数据库自增（最常用） |
| `ASSIGN_ID` | 雪花算法生成 Long ID（分布式系统常用） |
| `ASSIGN_UUID` | 生成 UUID 字符串 |
| `INPUT` | 手动输入（自己 set ID） |
| `NONE` | 不处理（全局配置决定） |

### 字段填充注解 @TableField(fill = ...)

```java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createTime;

@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updateTime;
```

- `FieldFill.INSERT`：仅在**插入**时自动填充 `createTime`
- `FieldFill.INSERT_UPDATE`：在**插入和更新**时都自动填充 `updateTime`

这样就可以保证每次新增和修改时，时间字段自动设置为当前时间，不用手动处理。具体的填充逻辑定义在 `MybatisPlusConfig.java` 中（第九章讲解）。

### 逻辑删除注解 @TableLogic

```java
@TableLogic(value = "0", delval = "1")
private Integer isDeleted;
```

- `value = "0"`：未删除的值
- `delval = "1"`：已删除的值

MyBatis-Plus 会自动做到：
- **查询时**自动加上 `WHERE is_deleted = 0`（查不到已删除的记录）
- **删除时**把 `DELETE` 语句改为 `UPDATE SET is_deleted = 1`
- **更新时**只操作 `is_deleted = 0` 的记录

这一切对开发者是透明的——你调 `deleteById(id)`，MyBatis-Plus 自动执行逻辑删除。

### Swagger 文档注解 @Schema

```java
@Schema(description = "用户ID")
@Schema(description = "用户名")
// ...
```

`@Schema` 来自 OpenAPI 3，标注在字段上后，Knife4j 的接口文档中会显示对应的中文说明。

## 8.3 UserMapper——零代码 CRUD

```java
@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
}
```

就这 3 行！**一个方法都没写**，但这个 Mapper 已经拥有了以下所有能力：

### BaseMapper<SysUser> 提供的内置方法

| 方法 | 对应 SQL | 说明 |
|------|----------|------|
| `insert(T entity)` | `INSERT INTO sys_user (...)` | 插入一条记录 |
| `deleteById(Serializable id)` | `UPDATE ... SET is_deleted=1` | 根据主键逻辑删除 |
| `deleteBatchIds(Collection ids)` | `UPDATE ... SET is_deleted=1 WHERE id IN (...)` | 批量逻辑删除 |
| `updateById(T entity)` | `UPDATE sys_user SET ... WHERE id=?` | 根据主键更新 |
| `selectById(Serializable id)` | `SELECT * FROM sys_user WHERE id=? AND is_deleted=0` | 根据主键查询 |
| `selectBatchIds(Collection ids)` | `SELECT * FROM ... WHERE id IN (...)` | 批量根据主键查询 |
| `selectList(Wrapper<T> wrapper)` | `SELECT * FROM ... WHERE ...` | 根据条件查询多条 |
| `selectPage(Page<T> page, Wrapper<T> wrapper)` | `SELECT * ... LIMIT ...` | 分页查询 |
| `selectCount(Wrapper<T> wrapper)` | `SELECT COUNT(*) FROM ...` | 统计数量 |

**这怎么实现的？** MyBatis-Plus 使用了 Java 的**动态代理**技术。你看到的 `UserMapper` 只是一个接口，运行时 MyBatis-Plus 会动态生成这个接口的实现类。实现类通过反射读取实体类的注解（`@TableName`, `@TableId` 等），自动拼出正确的 SQL。

`@Mapper` 注解告诉 MyBatis：这个接口是一个 Mapper，请为它生成动态代理。

> **补充**：`MybatisPlusConfig` 上有 `@MapperScan("com.personal.scaffold.modules.mapper")`，它和 `@Mapper` 注解作用一样，都是"告诉 MyBatis 哪些接口是 Mapper"。两者保留一个即可，本项目两个都有（不影响功能，但 `@MapperScan` 可以省略）。

## 8.4 UserMapper.xml——预留自定义 SQL

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper
        PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="com.personal.scaffold.modules.mapper.UserMapper">
</mapper>
```

这个 XML 文件目前是空的——因为所有基本操作都被 `BaseMapper` 覆盖了。但它是一个**预留位置**：将来如果需要写复杂的 SQL（多表关联查询、统计报表等），可以在 `<mapper></mapper>` 标签内添加 `<select>`、`<insert>`、`<update>`、`<delete>` 等元素。

- `namespace` 必须和 Mapper 接口的全限定名一致——这是 MyBatis 把 XML 和 Java 接口绑定的方式
- `DTD` 声明是固定的模板写法，用于 XML 的语法校验

## 8.5 UserService / UserServiceImpl——业务逻辑层

### IService 接口继承

```java
public interface UserService extends IService<SysUser> {
    Long createUser(UserDTO userDTO);
    void updateUser(Long id, UserDTO userDTO);
    void deleteUser(Long id);
    SysUser getUser(Long id);
    IPage<SysUser> pageUsers(UserPageQueryDTO queryDTO);
}
```

`extends IService<SysUser>` 继承了丰富的内置方法（`save()`, `getById()`, `list()`, `page()` 等）。接口中新定义的 5 个方法是本项目特有的业务逻辑。

### ServiceImpl 实现类继承

```java
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
```

`extends ServiceImpl<UserMapper, SysUser>` 是 MyBatis-Plus 提供的基类，把 Mapper 接口和实体类关联起来。它内部持有 `UserMapper` 的引用（叫 `baseMapper`），`this.save()` 实际上调用的是 `baseMapper.insert()`。

### 逐方法讲解

**createUser——新增用户**

```java
public Long createUser(UserDTO userDTO) {
    checkUsernameUnique(userDTO.getUsername(), null);
    SysUser sysUser = new SysUser();
    BeanUtils.copyProperties(userDTO, sysUser);
    save(sysUser);
    return sysUser.getId();
}
```

1. `checkUsernameUnique(...)`：检查用户名是否已存在（含重复则抛异常）
2. `new SysUser()`：创建一个空的实体对象
3. `BeanUtils.copyProperties(userDTO, sysUser)`：把 DTO 的属性值复制到实体（二者有同名字段 `username`, `password`, `nickname`, `phone`）
4. `save(sysUser)`：MyBatis-Plus 自动生成 INSERT SQL，执行后 `sysUser.getId()` 就拿到了数据库自增生成的 ID
5. `return sysUser.getId()`：返回新用户的 ID 给 Controller

**updateUser——修改用户**

```java
public void updateUser(Long id, UserDTO userDTO) {
    SysUser oldUser = getById(id);
    if (oldUser == null) {
        throw new BusinessException(ResultCode.USER_NOT_EXIST);
    }
    checkUsernameUnique(userDTO.getUsername(), id);
    SysUser sysUser = new SysUser();
    BeanUtils.copyProperties(userDTO, sysUser);
    sysUser.setId(id);
    updateById(sysUser);
}
```

1. `getById(id)` 验证用户是否存在（逻辑删除的记录查不到）
2. `checkUsernameUnique(userDTO.getUsername(), id)`：检查新用户名是否已被其他人占用（排除自己）
3. 复制属性后，**必须手动 `setId(id)`**：DTO 里没有 ID 字段，如果不设置，`updateById` 不知道更新哪条记录
4. `updateById(sysUser)`：根据主键更新

**deleteUser——删除用户**

```java
public void deleteUser(Long id) {
    if (!removeById(id)) {
        throw new BusinessException(ResultCode.USER_NOT_EXIST);
    }
}
```

`removeById(id)` 返回 `boolean`：删除成功返回 `true`，要删的记录不存在返回 `false`。由于本项目配置了逻辑删除，这条语句实际执行的是 `UPDATE sys_user SET is_deleted = 1 WHERE id = ?`。

**getUser——根据ID查询**

```java
public SysUser getUser(Long id) {
    SysUser sysUser = getById(id);
    if (sysUser == null) {
        throw new BusinessException(ResultCode.USER_NOT_EXIST);
    }
    return sysUser;
}
```

`getById` 自动处理了逻辑删除（查不到 `is_deleted=1` 的记录）。

**pageUsers——分页查询**

```java
public IPage<SysUser> pageUsers(UserPageQueryDTO queryDTO) {
    LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
            .like(StrUtil.isNotBlank(queryDTO.getUsername()), SysUser::getUsername, queryDTO.getUsername())
            .orderByDesc(SysUser::getCreateTime);
    return page(new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize()), wrapper);
}
```

1. `LambdaQueryWrapper` 构造查询条件（下一节详解）
2. `new Page<>(pageNum, pageSize)` 创建分页请求
3. `page(...)` 执行分页查询，返回 `IPage<SysUser>`（包含当前页记录列表、总条数、总页数等）

**checkUsernameUnique——用户名唯一性校验**

```java
private void checkUsernameUnique(String username, Long excludeId) {
    LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username)
            .ne(excludeId != null, SysUser::getId, excludeId);
    if (count(wrapper) > 0) {
        throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
    }
}
```

1. `.eq(SysUser::getUsername, username)`：条件 `username = ?`
2. `.ne(excludeId != null, SysUser::getId, excludeId)`：**条件性**处理——新增时 `excludeId` 是 `null`，这条等于没加；修改时 `excludeId` 是当前用户 ID，条件变为 `id != ?`（排除自己）
3. `count(wrapper)` 统计符合条件的有几条
4. 如果 > 0，说明用户名已被占用

## 8.6 LambdaQueryWrapper——类型安全的查询

对比传统方式（手写 SQL 字符串）：

```java
// 传统 MyBatis-Plus QueryWrapper（字符串方式）
wrapper.eq("username", "zhangsan").like("nickname", "张");

// LambdaQueryWrapper（方法引用方式）
wrapper.eq(SysUser::getUsername, "zhangsan").like(SysUser::getNickname, "张");
```

**为什么 Lambda 方式更好？**

传统方式用字符串 `"username"` ——如果你重命名了数据库字段或实体字段，编译器不会报错，只会在运行时找不到字段而报错。Lambda 方式用 `SysUser::getUsername`（方法引用），重构字段名时编译器会同步修改这里，IDE 的"查找引用"功能也能找到。

**条件性方法**：
```java
.like(StrUtil.isNotBlank(queryDTO.getUsername()), SysUser::getUsername, queryDTO.getUsername())
```

`.like(condition, field, value)` 的第一个参数是 `boolean condition`。只有当 `condition` 为 `true` 时，LIKE 条件才会被添加到 SQL 中。如果用户没有输入 `username` 搜索关键词，就不会加 WHERE 条件，查询所有用户。

`StrUtil.isNotBlank()` 来自 Hutool，判断字符串既不是 `null` 也不是空字符串也不是纯空格。

同理，`.ne(excludeId != null, SysUser::getId, excludeId)` 在 excludeId 为 null 时跳过这个条件。

---

# 第九章：MyBatis-Plus——分页、自动填充与逻辑删除

## 9.1 MybatisPlusConfig 配置类详解

```java
@Configuration
@MapperScan("com.personal.scaffold.modules.mapper")
public class MybatisPlusConfig {
```

**`@Configuration`**：告诉 Spring 这是一个配置类（里面可以包含 `@Bean` 方法）。Spring 会创建这个类的实例，并把它里面的 `@Bean` 方法返回值注册到容器中。

**`@MapperScan("com.personal.scaffold.modules.mapper")`**：告诉 MyBatis 在这个包路径下扫描 `@Mapper` 接口。如果每个 Mapper 已经标注了 `@Mapper`，这个扫描是冗余的（但多一个也不会有问题）。

---

### 分页插件

```java
@Bean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
    return interceptor;
}
```

**`@Bean`**：告诉 Spring——"这个方法的返回值是一个 Bean，请把它放进容器"。

**什么是拦截器/插件？**

MyBatis-Plus 的插件机制允许在 SQL 执行的过程中插入额外的逻辑。`PaginationInnerInterceptor` 是一个内拦截器，专门处理分页。

**它是怎么工作的？**

当你调用 `userService.page(new Page<>(1, 10), wrapper)` 时：

1. 拦截器拦截到这个调用
2. 从 `Page` 对象读取 pageNum=1, pageSize=10
3. 执行一条 `SELECT COUNT(*) FROM sys_user WHERE ...` 获取总条数
4. 在原始查询 SQL 末尾加上 `LIMIT 0, 10` 获取第一页数据
5. 把结果和总数封装进 `IPage` 对象

`DbType.MYSQL` 告诉插件：用 MySQL 的 `LIMIT offset, size` 语法。不同数据库的分页语法不同（Oracle 用 `ROWNUM`，SQL Server 用 `OFFSET FETCH`）。

---

### 自动填充 MetaObjectHandler

```java
@Bean
public MetaObjectHandler metaObjectHandler() {
    return new MetaObjectHandler() {
        @Override
        public void insertFill(MetaObject metaObject) {
            LocalDateTime now = LocalDateTime.now();
            this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
            this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
        }

        @Override
        public void updateFill(MetaObject metaObject) {
            this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        }
    };
}
```

这是通过**匿名内部类**创建的 Bean：

```java
return new MetaObjectHandler() {  // 创建了一个 MetaObjectHandler 的匿名子类实例
    @Override  // 重写了两个方法
    public void insertFill(...) { ... }
};
```

`MetaObjectHandler` 有两个需要重写的方法：

- `insertFill(MetaObject metaObject)`：**每次插入**记录时调用
- `updateFill(MetaObject metaObject)`：**每次更新**记录时调用

**`strictInsertFill` / `strictUpdateFill`**：MyBatis-Plus 的填充方法。"strict" 的含义是——**只有当目标字段当前为 null 时才填充**。这样如果你手动设置了时间字段（如从旧数据迁移），MyBatis-Plus 不会覆盖你的值。

---
**配合实体类的注解**

自动填充需要实体的配合：

```java
// SysUser.java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createTime;

@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updateTime;
```

工作流程：
1. 你调用 `userService.save(sysUser)` 插入一条记录
2. MyBatis-Plus 发现 `createTime` 上有 `FieldFill.INSERT`
3. 调用 `metaObjectHandler.insertFill()`
4. `insertFill()` 把 `createTime` 和 `updateTime` 都设为当前时间
5. MyBatis-Plus 生成 INSERT SQL，包含这两个自动填充的值

更新时同理，只填充 `updateTime`。

---

## 9.2 逻辑删除深入

在主配置 `application.yml` 中：

```yaml
mybatis-plus:
  global-config:
    db-config:
      logic-delete-field: isDeleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

在实体 `SysUser.java` 中：

```java
@TableLogic(value = "0", delval = "1")
private Integer isDeleted;
```

实体上的 `@TableLogic` 会覆盖全局配置——但本项目两者值相同，所以谁优先都一样。

**逻辑删除的实际效果演示：**

当你调用 `removeById(5L)`：
```sql
-- MyBatis-Plus 实际执行:
UPDATE sys_user SET is_deleted = 1 WHERE id = 5 AND is_deleted = 0
```

当你调用 `selectById(5L)`（这条记录已经被逻辑删除）：
```sql
SELECT id, username, ... FROM sys_user WHERE id = 5 AND is_deleted = 0
-- 结果为空，因为 is_deleted = 1，不满足条件
```

当你调用 `updateById(user)`（修改一条已删除的记录）：
```sql
UPDATE sys_user SET ... WHERE id = 5 AND is_deleted = 0
-- 影响行数为 0，更新失败
```

**所以逻辑删除 = 数据还在，但对业务代码来说是"不可见"的。**

---

# 第十章：Druid——数据库连接池

## 10.1 为什么需要连接池？

**建立数据库连接非常昂贵**。一次 MySQL 连接需要：
1. DNS 解析主机名
2. TCP 三次握手（网络往返）
3. MySQL 认证握手（用户名密码验证）

这个过程大约 10-50 毫秒。如果没有连接池，每个 HTTP 请求都要经历这个过程。

**连接池的思路**：提前建立一批连接（比如 10 个），保持活跃，有请求时直接拿一个用，用完归还。请求结束连接不关闭。

## 10.2 核心参数解读

```yaml
druid:
  initial-size: 5        # 启动时创建 5 个连接
  min-idle: 5            # 至少保持 5 个空闲连接
  max-active: 20         # 最多 20 个活跃连接（= 同时最多处理 20 个数据库操作）
  max-wait: 60000        # 连接不够用时，最多等 60 秒，超时就报错
```

| 参数 | 含义 | 建议 |
|------|------|------|
| `initial-size` | 启动时创建的连接数 | 设置等于 min-idle，避免启动后还要慢慢创建 |
| `min-idle` | 池中最小空闲连接数 | 太少会频繁创建/销毁，太大会占用数据库连接 |
| `max-active` | 最大活跃连接数 | 你的数据库 `max_connections` 要大于这个值 × 应用服务器数量 |
| `max-wait` | 获取连接的最大等待时间（毫秒） | 设置合理的超时，避免请求无限等待 |

## 10.3 连接健康检查

```yaml
druid:
  validation-query: SELECT 1
  test-while-idle: true
  test-on-borrow: false
  test-on-return: false
  time-between-eviction-runs-millis: 60000
  min-evictable-idle-time-millis: 300000
```

连接可能因为各种原因"假死"（MySQL 重启、网络中断、防火墙超时），所以在使用连接之前需要验证它是否还活着。

| 参数 | 含义 |
|------|------|
| `validation-query` | 检测连接是否有效的 SQL（`SELECT 1` 是最简单轻量的） |
| `test-while-idle` | 空闲时检测（推荐开启，主动淘汰死连接） |
| `test-on-borrow` | 每次借出连接时检测（不推荐：太耗性能，空闲检测已足够） |
| `test-on-return` | 每次归还连接时检测（不推荐：归还走快速通道，不应增加开销） |
| `time-between-eviction-runs-millis` | 每 60 秒执行一次"连接驱逐"检查 |
| `min-evictable-idle-time-millis` | 空闲超过 5 分钟的连接可以被驱逐（销毁） |

驱逐一词来自 "eviction"（驱逐），指把长时间不用的连接关闭。

## 10.4 SQL 监控与防火墙

```yaml
druid:
  filters: stat,wall

  filter:
    stat:
      enabled: true
      log-slow-sql: true         # 记录慢SQL
      slow-sql-millis: 2000       # 超过2000毫秒就算"慢"
    wall:
      enabled: true
      config:
        delete-allow: true         # 允许 DELETE 语句
        drop-table-allow: false    # 禁止 DROP TABLE
```

| 组件 | 作用 |
|------|------|
| **stat** | SQL 统计：每条 SQL 的执行次数、总耗时、平均耗时、慢 SQL 日志 |
| **wall** | SQL 防火墙：防止 SQL 注入攻击 |

**SQL 注入攻击演示（理解 wall 的价值）：**

假设前端有个登录功能，后端写这样的 SQL：
```java
"SELECT * FROM sys_user WHERE username = '" + username + "' AND password = '" + password + "'"
```

如果攻击者在用户名输入框输入：`' OR '1'='1`

最终生成的 SQL 变成：
```sql
SELECT * FROM sys_user WHERE username = '' OR '1'='1' AND password = ''
```

`'1'='1'` 永远为真，攻击者绕过了密码验证！

Druid 的 wall 过滤器会检测到这种危险写法并阻止执行。不过，使用 MyBatis-Plus 的参数化查询（`#{}`占位符）天然防 SQL 注入——所以 wall 是"额外的一道防线"。

## 10.5 监控面板配置

```yaml
stat-view-servlet:
  enabled: true
  url-pattern: /druid/*
  login-username: admin
  login-password: 123456
  reset-enable: false       # 禁止访问者清空统计数据

web-stat-filter:
  enabled: true
  url-pattern: /*           # 监控所有 URL
  exclusions: '*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*'  # 排除静态资源
```

- `stat-view-servlet`：Druid 内置的监控页面 Servlet，访问 `/druid/` 就能看到
- `web-stat-filter`：统计 HTTP 请求（哪些 URL 被访问了、响应时间等），排除静态资源避免噪音
- 生产环境下这两项都应该 `enabled: false`——不能让外人看到数据库监控

---

# 第十一章：Knife4j 接口文档与 CORS 跨域

## 11.1 Knife4j——自动生成 API 文档

```java
@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        .title("脚手架接口文档")
                        .version("1.0.0"));
    }
}
```

- `@Configuration` + `@Bean`：返回一个 `OpenAPI` Bean，Spring 将其纳入管理
- `new OpenAPI()` 创建 OpenAPI 3 规范的根对象
- `.info(...)` 设置文档的基本信息（标题和版本号）

配合这些注解，Knife4j 自动生成文档：

| 位置 | 注解 | 效果 |
|------|------|------|
| Controller 类上 | `@Tag(name = "用户接口")` | 文档中分组标题 |
| Controller 方法上 | `@Operation(summary = "新增用户")` | 接口说明 |
| Entity/DTO 字段上 | `@Schema(description = "用户名")` | 字段说明 |

Knife4j **不只是一个静态文档页面**——它还是**在线测试工具**。在 `http://localhost:8080/doc.html` 上，你可以：
- 看每个接口的 URL、参数、响应格式
- 直接在网页上填写参数并**发送请求**
- 看到真实的响应结果

这比用 Postman 更方便，因为文档和测试是一体的。

开关控制：`knife4j.enable: true`（dev）/ `false`（prod）。

## 11.2 CORS——跨域资源共享

```java
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.addAllowedOriginPattern("*");
        corsConfiguration.addAllowedHeader("*");
        corsConfiguration.addAllowedMethod("*");
        corsConfiguration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);

        return new CorsFilter(source);
    }
}
```

### 什么是跨域？

浏览器有**同源策略**（Same-Origin Policy）安全机制——一个网页只能请求同源的数据。两个 URL 同源是指：协议、域名、端口号三者完全相同。

| 页面地址 | 请求API | 是否同源？ |
|----------|---------|------------|
| `http://myapp.com:3000` | `http://myapp.com:8080/user/list` | 不同源（端口不同） |
| `http://myapp.com` | `http://api.myapp.com` | 不同源（域名不同） |
| `https://myapp.com` | `http://myapp.com` | 不同源（协议不同） |

典型场景：前端开发时用 Vite/Webpack 开发服务器运行在 `localhost:3000`，后端在 `localhost:8080`。浏览器会拦截前端对后端的请求（这个拦截只在浏览器中发生，curl/Postman 不受影响）。

### CORS 配置逐行讲解

| 配置 | 含义 |
|------|------|
| `addAllowedOriginPattern("*")` | 允许**任何来源**的网页调用这个 API |
| `addAllowedHeader("*")` | 允许请求携带任何自定义 HTTP 头 |
| `addAllowedMethod("*")` | 允许所有 HTTP 方法（GET/POST/PUT/DELETE/OPTIONS...） |
| `setAllowCredentials(true)` | 允许携带 Cookie 和认证信息（不能和 `*` origin 同时用，但项目中用的是 pattern `"*"`，两者可以共存） |
| `registerCorsConfiguration("/**", ...)` | 对所有路径生效 |

**CORS 的工作原理（简化版）：**

浏览器在跨域请求之前，会先发一个**预检请求**（Preflight），方法是 `OPTIONS`：
```
OPTIONS /user HTTP/1.1
Origin: http://localhost:3000
Access-Control-Request-Method: POST
```

后端返回允许的 CORS 头：
```
HTTP/1.1 200 OK
Access-Control-Allow-Origin: *
Access-Control-Allow-Methods: *
Access-Control-Allow-Headers: *
```

浏览器看到这些响应头后，才决定允许真正的 POST 请求发出。

**安全提醒**：`"*"` 对开发很方便，生产环境应该改为具体的前端域名（如 `https://myapp.com`）。

---

# 第十二章：测试——验证代码正确性

## 12.1 测试架构概览

```
src/test/
├── java/com/personal/scaffold/
│   ├── ScaffoldApplicationTests.java           ← 验证Spring容器能否启动
│   └── modules/service/
│       └── UserServiceTests.java               ← 验证UserService的业务逻辑
└── resources/
    ├── application-test.yml                    ← 测试专用配置
    └── schema.sql                              ← 测试专用建表语句（H2兼容）
```

**测试的核心思路**：测试代码不应依赖外部环境（MySQL），应该在任何人的电脑上都能运行。本项目用 H2 内存数据库替代 MySQL 来实现这一点。

## 12.2 测试配置详解

```yaml
spring:
  datasource:
    driver-class-name: org.h2.Driver
    url: jdbc:h2:mem:scaffold;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1
    username: sa
    password:
    druid:
      validation-query: SELECT 1
      test-while-idle: true
  sql:
    init:
      mode: always

mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.nologging.NoLoggingImpl
```

| 配置 | 含义 |
|------|------|
| `org.h2.Driver` | H2 数据库驱动（替代 MySQL 驱动） |
| `jdbc:h2:mem:scaffold` | H2 在**内存**中创建数据库，名字叫 `scaffold` |
| `MODE=MySQL` | H2 进入 MySQL 兼容模式（支持 `AUTO_INCREMENT`、反引号等） |
| `DATABASE_TO_LOWER=TRUE` | 表名和列名转为小写（模拟 MySQL 行为） |
| `DB_CLOSE_DELAY=-1` | JVM 退出前不关闭数据库（避免 Spring 上下文销毁过程中的连接错误） |
| `sa` / 空密码 | H2 默认的管理员账号 |
| `NoLoggingImpl` | 测试时关闭 SQL 日志（测试输出已经很多了，没必要再刷 SQL） |

## 12.3 测试专用建表 SQL

```sql
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(11),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);
```

和 `src/main/resources/sql/sys_user.sql` 的区别：

| 差异 | MySQL 版本 | H2 版本 |
|------|-----------|---------|
| UNIQUE 定义 | `UNIQUE KEY uk_... (username)` | `CONSTRAINT uk_... UNIQUE (username)` |
| 注释 | `COMMENT '用户ID'` 等 | 无 COMMENT |
| ON UPDATE | `ON UPDATE CURRENT_TIMESTAMP` | 无（H2 不支持） |
| 数据库创建 | `CREATE DATABASE ... USE ...` | 不需要（H2 自动管理） |

## 12.4 ScaffoldApplicationTests——启动验证测试

```java
@SpringBootTest
@ActiveProfiles("test")
class ScaffoldApplicationTests {
    @Test
    void contextLoads() {
    }
}
```

| 注解 | 含义 |
|------|------|
| `@SpringBootTest` | 启动**完整的 Spring 应用上下文**（所有 Bean 都创建，像真实启动一样） |
| `@ActiveProfiles("test")` | 激活 `test` Profile，加载 `application-test.yml` |
| `@Test` | JUnit 5 的测试方法标记 |
| `contextLoads()` | 方法体是空的！测试的目标就是验证 Spring 容器能否成功启动 |

这是一个"冒烟测试"：如果连启动都失败（比如有配置错误、缺少依赖），这个测试就失败了。它是项目健康的第一个信号。

## 12.5 UserServiceTests——集成测试详解

```java
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTests {
    @Autowired
    private UserService userService;
```

| 注解 | 含义 |
|------|------|
| `@Transactional` | **关键的测试注解**：每个测试方法执行后**自动回滚**，数据库恢复原状 |
| `@Autowired` | 字段注入。注意这里没有用构造函数注入（测试类不是 Bean，不需要） |

### @Transactional 在测试中的特殊行为

在正常业务代码中，`@Transactional` 提交事务。但在**测试类**上，`@Transactional` 的默认行为是**回滚**（rollback）。这意味着：

```java
@Test
void createUserRejectsDuplicateUsername() {
    userService.createUser(userDTO("duplicate", "123456", null, null));  // 插入一条
    // 测试结束后这条数据被回滚，下一个测试看不到它
}
```

每个测试方法执行完，Spring 会自动回滚，保证测试之间**相互独立**。

### 测试方法1：CRUD + 分页完整流程

```java
@Test
void createUpdatePageAndDeleteUser() {
    // 1. 创建用户
    UserDTO createDTO = userDTO("zhangsan", "123456", "张三", "13800000000");
    Long id = userService.createUser(createDTO);
    SysUser created = userService.getUser(id);

    // 2. 断言创建结果
    assertThat(created.getUsername()).isEqualTo("zhangsan");
    assertThat(created.getCreateTime()).isNotNull();

    // 3. 修改用户
    UserDTO updateDTO = userDTO("lisi", "abcdef", "李四", "13900000000");
    userService.updateUser(id, updateDTO);

    // 4. 断言修改结果
    SysUser updated = userService.getUser(id);
    assertThat(updated.getUsername()).isEqualTo("lisi");
    assertThat(updated.getNickname()).isEqualTo("李四");

    // 5. 分页查询
    UserPageQueryDTO queryDTO = new UserPageQueryDTO();
    queryDTO.setUsername("li");
    IPage<SysUser> page = userService.pageUsers(queryDTO);
    assertThat(page.getRecords()).extracting(SysUser::getUsername).contains("lisi");

    // 6. 删除用户
    userService.deleteUser(id);
    assertThatThrownBy(() -> userService.getUser(id)).isInstanceOf(BusinessException.class);
}
```

这个测试方法完整模拟了一个用户的生命周期：创建 → 读取 → 修改 → 分页查找 → 删除 → 验证已删除。

**断言语句详解：**

```java
assertThat(created.getUsername()).isEqualTo("zhangsan");
// 白话：断言"创建的用户名"等于"zhangsan"

assertThat(created.getCreateTime()).isNotNull();
// 白话：断言创建时间不为空（说明自动填充生效了）

assertThat(page.getRecords())               // 分页结果的记录列表
    .extracting(SysUser::getUsername)       // 提取每条记录的 username 字段
    .contains("lisi");                       // 断言列表中包含"lisi"

assertThatThrownBy(() -> userService.getUser(id))  // 断言调用 getUser 会抛异常
    .isInstanceOf(BusinessException.class);          // 异常类型是 BusinessException
```

**AssertJ 断言风格**：`assertThat(实际值).操作(期望值)`，读起来像一句话，比 JUnit 原生的 `assertEquals(expected, actual)` 更直观。

### 测试方法2：用户名重复校验

```java
@Test
void createUserRejectsDuplicateUsername() {
    userService.createUser(userDTO("duplicate", "123456", null, null));

    assertThatThrownBy(() -> userService.createUser(userDTO("duplicate", "abcdef", null, null)))
            .isInstanceOf(BusinessException.class);
}
```

先创建一个用户名为 `"duplicate"` 的用户，然后尝试再次创建同名用户，断言抛出了 `BusinessException`。这验证了 `checkUsernameUnique` 逻辑的正确性。

### 辅助方法

```java
private UserDTO userDTO(String username, String password, String nickname, String phone) {
    UserDTO userDTO = new UserDTO();
    userDTO.setUsername(username);
    userDTO.setPassword(password);
    userDTO.setNickname(nickname);
    userDTO.setPhone(phone);
    return userDTO;
}
```

这是一个工厂方法——减少测试代码中的重复。传 `null` 给 `nickname` 和 `phone` 是因为这两个字段是可选的。

## 12.6 运行测试

```powershell
.\mvnw.cmd test
```

这个命令会：
1. 编译 `src/main/java` 和 `src/test/java`
2. 自动激活 `test` profile（因为测试类上有 `@ActiveProfiles("test")`）
3. 用 H2 内存数据库运行所有测试
4. 输出测试结果：`Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`
5. 在 `target/surefire-reports/` 生成 XML 测试报告

**不需要本地 MySQL**——这是测试配置最大的便利。

---

# 第十三章：代码生成器与工具类

## 13.1 CodeGenerator——自动生成代码

```java
public class CodeGenerator {
    private static final String DEFAULT_PARENT_PACKAGE = "com.personal.scaffold";

    public static void main(String[] args) {
```

注意：`CodeGenerator` **不是 Spring Bean**（没有 `@Service` 等注解），它是一个独立的 Java 程序，有自己的 `main` 方法。它直接连接数据库，读完表结构生成文件后就退出。

### 参数获取

```java
String url = property("generator.db.url", "GENERATOR_DB_URL",
        "jdbc:mysql://localhost:3306/scaffold_dev?...");
String username = property("generator.db.username", "GENERATOR_DB_USERNAME", "root");
String password = property("generator.db.password", "GENERATOR_DB_PASSWORD", "");
// ...
String tables = property("generator.tables", "GENERATOR_TABLES", "sys_user");

List<String> tableNames = Arrays.stream(tables.split(","))
        .map(String::trim)
        .filter(table -> !table.isEmpty())
        .toList();
```

表格名称的处理流程：
1. `tables` 的值是 `"sys_user"` 或 `"sys_user,sys_role"`（逗号分隔）
2. `tables.split(",")` → `["sys_user", "sys_role"]`
3. `.map(String::trim)` → 去掉前后空格
4. `.filter(table -> !table.isEmpty())` → 过滤掉空字符串（防止用户多写了逗号）
5. `.toList()` → 转为 List 集合

### FastAutoGenerator 配置

```java
FastAutoGenerator.create(url, username, password)
    .globalConfig(builder -> builder
            .author(author)                                               // @author 注释的作者名
            .outputDir(Paths.get(projectDir, "src", "main", "java")...)  // 输出目录
            .dateType(DateType.TIME_PACK)                                 // 使用 java.time.LocalDateTime
            .disableOpenDir())                                            // 生成完不自动打开文件夹
    .packageConfig(builder -> builder
            .parent(DEFAULT_PARENT_PACKAGE)                               // 父包名
            .moduleName(moduleName)                                       // 模块名（子包）
            .pathInfo(Collections.singletonMap(OutputFile.xml, ...)))     // XML 输出路径
    .strategyConfig(builder -> builder
            .addInclude(tableNames)                                       // 要生成哪些表
            .entityBuilder()
            .enableLombok()                                               // 实体类加 @Data
            .enableTableFieldAnnotation()                                 // 字段加 @TableField
            .logicDeleteColumnName("is_deleted")                          // 逻辑删除字段名
            .idType(IdType.AUTO)                                          // 主键策略
            .naming(NamingStrategy.underline_to_camel)                    // 表名转驼峰
            .columnNaming(NamingStrategy.underline_to_camel)              // 列名转驼峰
            .mapperBuilder()
            .enableMapperAnnotation()                                     // Mapper上加 @Mapper
            .serviceBuilder()
            .formatServiceFileName("%sService")                           // Service命名格式
            .controllerBuilder()
            .enableRestStyle())                                           // 生成 @RestController
    .templateEngine(new FreemarkerTemplateEngine())                       // 用Freemarker渲染模板
    .execute();                                                           // 执行生成
```

**建造者模式（Builder Pattern）**：通过链式调用 `.xxxConfig(builder -> builder.xxx())` 来配置生成器，最后 `.execute()` 触发执行。这是 Java 中常见的"流式 API"设计风格。

### 参数优先级

```java
private static String property(String key, String envKey, String defaultValue) {
    String value = System.getProperty(key);     // 1. 先查 JVM 系统属性（-D 参数）
    if (value != null && !value.isBlank()) {
        return value;
    }
    value = System.getenv(envKey);               // 2. 再查环境变量
    if (value != null && !value.isBlank()) {
        return value;
    }
    return defaultValue;                          // 3. 最后用默认值
}
```

**优先级**：`-D` 参数 > 环境变量 > 硬编码默认值。这和 YAML 中的 `${ENV:default}` 是同样的设计模式。

### 使用方法

```powershell
# 编译（跳过测试，因为生成器不需要测试）
.\mvnw.cmd compile -DskipTests

# 运行代码生成器
java -Dgenerator.db.password=123456 -Dgenerator.tables=sys_user,sys_role -cp target/classes com.personal.scaffold.generator.CodeGenerator
```

`-cp target/classes` 设置 classpath（Java 的类路径），告诉 JVM 去哪里找编译好的 `.class` 文件。

## 13.2 DateUtil——工具类

```java
public final class DateUtil {
    private static final DateTimeFormatter NORM_DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);  // "yyyy-MM-dd HH:mm:ss"

    private DateUtil() {}  // 私有构造函数，防止实例化

    public static String format(Date date) { ... }
    public static String format(LocalDateTime dateTime) { ... }
    public static LocalDateTime now() { ... }
    public static Date parse(String dateTime) { ... }
}
```

| 设计元素 | 含义 |
|----------|------|
| `public final class` | 不可被继承 |
| `private DateUtil() {}` | 不可被实例化（这个类只有静态方法，不需要对象） |
| `static` 方法 | 直接通过 `DateUtil.format(...)` 调用 |
| `DateTimeFormatter.ofPattern(...)` | 创建一个日期格式化器（"yyyy-MM-dd HH:mm:ss" 格式） |

**方法重载（Overloading）**：`format(Date)` 和 `format(LocalDateTime)` 方法名相同、参数类型不同——编译器根据参数类型自动选择正确的版本。前者用于旧的 `java.util.Date`，后者用于新的 `java.time.LocalDateTime`。

**null 安全**：每个方法第一行都 `if (date == null) return null;`——调用方不会因为传 null 而遭遇 NullPointerException。

## 13.3 Lombok——减少样板代码

整个项目中使用的 Lombok 注解汇总：

| 注解 | 使用位置 | 生成效果 |
|------|----------|----------|
| `@Data` | `SysUser`, `UserDTO`, `UserPageQueryDTO`, `Result` | 生成所有字段的 getter/setter，以及 `toString()`, `equals()`, `hashCode()` |
| `@Getter` | `ResultCode`, `BusinessException` | 只生成 getter（无 setter——这些类的字段是 final 不可变的） |
| `@Slf4j` | `GlobalExceptionHandler` | 生成 `log` 静态变量，可直接用 `log.warn(...)` |

Lombok 在**编译时**工作——通过 Java 的注解处理器机制，在源代码编译成字节码之前插入生成的代码。所以编译后的 `.class` 文件中包含了所有 getter/setter 方法，运行时不需要 Lombok 的 jar 包。

## 13.4 构造函数注入回顾

在 `UserController` 中：

```java
private final UserService userService;

public UserController(UserService userService) {
    this.userService = userService;
}
```

Spring 创建 Controller 时会检查构造函数参数，发现需要 `UserService`，于是从容器中找到它并传入。这是 Spring **依赖注入（DI）** 的标准做法。

---

# 第十四章：综合总结——项目全景与缺失能力

## 14.1 完整架构图

```
                        ┌──────────────────────────┐
                        │   浏览器 / Postman / App    │
                        └─────────────┬────────────┘
                                      │ HTTP 请求
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│                    CorsConfig（跨域过滤）                      │
└─────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│                   UserController（接口层）                     │
│  - 接收 HTTP 请求（路径映射、参数提取）                          │
│  - @Valid 参数校验                                           │
│  - 调用 UserService                                          │
│  - 返回 Result<T>（序列化为 JSON）                             │
└─────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│              UserServiceImpl（业务逻辑层）                      │
│  - 校验业务规则（用户名唯一性）                                  │
│  - 抛出 BusinessException                                    │
│  - 调用 MyBatis-Plus 的 save/getById/page/...                │
│  - BeanUtils 做 DTO ↔ Entity 转换                            │
└─────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│              UserMapper extends BaseMapper<SysUser>          │
│  - MyBatis-Plus 动态代理自动生成 SQL                           │
│  - 分页拦截器添加 LIMIT                                       │
│  - 自动填充 createTime / updateTime                           │
│  - 逻辑删除改写 DELETE → UPDATE                               │
│  - 下划线转驼峰自动映射                                        │
└─────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│                DruidDataSource（连接池）                       │
│  - 管理数据库连接（创建、复用、健康检查、驱逐）                     │
│  - stat 过滤器记录 SQL 统计                                    │
│  - wall 过滤器防 SQL 注入                                     │
└─────────────────────────────────────────────────────────────┘
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│                     MySQL 数据库                               │
│                      表：sys_user                              │
└─────────────────────────────────────────────────────────────┘

                    错误处理（任何层都可以抛出异常）
                                      │
                                      ▼
┌─────────────────────────────────────────────────────────────┐
│            GlobalExceptionHandler（全局异常处理）              │
│  - 捕获 8 种异常类型                                          │
│  - 统一转换为 Result.fail(code, message)                      │
│  - 保证前端永远收到统一格式的 JSON                               │
└─────────────────────────────────────────────────────────────┘
```

## 14.2 本项目目前缺少的能力

这个脚手架是一个很好的起点，但要用于真实项目的生产环境，还需要补充：

| 缺失能力 | 说明 | 常见方案 |
|----------|------|----------|
| **用户认证与授权** | 当前没有登录机制，任何人都能调所有接口 | Spring Security + JWT |
| **密码加密** | 密码以明文存储（`UserDTO.password` 直接存入数据库） | BCrypt / PasswordEncoder |
| **数据库版本管理** | 每次改表结构都是手写 SQL | Flyway 或 Liquibase |
| **缓存** | 没有缓存层，每次请求都查数据库 | Redis + Spring Cache |
| **日志管理** | SQL 日志直接打控制台，没有持久化或集中收集 | Logback 配置 + 日志收集系统 |
| **容器化** | 没有 Dockerfile，不能打包为容器部署 | Docker / Docker Compose |
| **CI/CD** | 没有持续集成/部署流水线 | GitHub Actions / Jenkins |
| **API 版本管理** | 没有 `/api/v1/user` 这样的版本路径 | URL 版本前缀 |
| **国际化（i18n）** | 所有提示信息都是硬编码中文 | Spring MessageSource |
| **限流** | 没有防止恶意刷接口的机制 | 令牌桶 / Redis 计数 |
| **单元测试（纯逻辑测试）** | 目前的测试是集成测试（启动整个 Spring），没有不启动 Spring 的纯单元测试 | Mockito |

## 14.3 知识图谱总结

本项目涉及的技术栈和知识点一览：

```
Spring Boot 基础
├── @SpringBootApplication
├── application.yml / Profile
├── Spring 容器 / Bean / IoC / DI
├── 构造函数注入
└── 内嵌 Tomcat

Spring MVC（Web 层）
├── @RestController / @RequestMapping
├── @PostMapping / @GetMapping / @PutMapping / @DeleteMapping
├── @PathVariable / @RequestBody / @RequestParam
├── @Valid / Jakarta Bean Validation
└── 全局异常处理 (@RestControllerAdvice / @ExceptionHandler)

MyBatis-Plus（数据层）
├── @TableName / @TableId / @TableField / @TableLogic
├── BaseMapper<T>（零代码 CRUD）
├── IService<T> / ServiceImpl<M,T>（业务层基类）
├── LambdaQueryWrapper（类型安全查询）
├── 分页插件 PaginationInnerInterceptor
├── 自动填充 MetaObjectHandler
└── 逻辑删除

Druid（连接池）
├── 连接池参数（max-active, min-idle 等）
├── 健康检查（validation-query, eviction）
├── SQL 监控（stat 过滤器）
├── SQL 防火墙（wall 过滤器）
└── 内置监控页面

辅助技术
├── Lombok（@Data, @Getter, @Slf4j）
├── Knife4j / Swagger / OpenAPI 3（接口文档）
├── Hutool（工具类库）
├── CORS（跨域配置）
└── MyBatis-Plus Generator（代码生成器）

测试
├── @SpringBootTest
├── @ActiveProfiles
├── @Transactional（回滚）
├── H2 内存数据库
├── JUnit 5（@Test）
└── AssertJ 断言

构建与工程
├── Maven（pom.xml, GAV坐标, dependency, plugin）
├── Maven Wrapper（mvnw）
├── .gitignore
└── Profile（dev / prod / test）
```

## 14.4 学习路径建议

如果你是第一次接触这些技术，建议的阅读顺序：

1. **第一章~第三章**：项目概览、Maven、Spring Boot 核心——建立大局观
2. **第四章**：分层架构——这是理解整个项目的"地图"
3. **第五章~第七章**：Controller → 统一返回/异常处理 → 参数校验——这三章形成一个完整的"请求→响应"故事
4. **第八章~第九章**：MyBatis-Plus 基础与进阶——数据库操作
5. **第十二章**：测试——通过测试代码反向验证你的理解
6. **第十~第十一章**：连接池和文档——基础设施和工具
7. **第十三章**：代码生成器和工具类

每一章都标注了对应的源文件和行号。最好的学习方式是**一边看文档，一边在 IDE 中打开对应的文件**，把代码和讲解对应上。

---

> **全文完**
>
> 本文档以 `scaffold` 项目的每一行代码为教材，讲解了 Spring Boot 生态中涉及的核心概念。
> 所有代码示例均来自项目源文件，可直接在 IDE 中对照查看。
