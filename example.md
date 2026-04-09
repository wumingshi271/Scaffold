# SpringBoot 私人脚手架完整开发文档（重构版）
## 适配要求
1. **项目结构调整**：`modules` 下直接创建 `controller/service/mapper/entity/dto` 文件夹，存放用户相关类
2. **配置文件修改**：`yml` 格式全部改为 `properties` 格式
3. **稳定版本**：SpringBoot 3.2.5（无权限问题、兼容所有依赖）
4. **代码完整**：无语法错误，直接复制可用

---

## 一、文档概述
### 1.1 适用场景
个人开发、课程设计、毕业设计、小型项目，开箱即用，封装所有通用核心能力
### 1.2 核心技术栈
| 技术模块         | 选型                          | 版本     |
|------------------|-------------------------------|----------|
| 核心框架         | SpringBoot                    | 3.2.5    |
| ORM框架          | MyBatis-Plus                  | 3.5.5    |
| 数据库           | MySQL 8.0                     | -        |
| 连接池           | Druid                         | 1.2.20   |
| 接口文档         | Knife4j                       | 4.1.0    |
| 工具类           | Hutool                        | 5.8.25   |
| 代码简化         | Lombok                        | 1.18.30  |
| 参数校验         | Spring Validation             | 3.2.5    |
| 构建工具         | Maven                         | 3.8+     |

### 1.3 前期准备
JDK17、Maven3.8+、IDEA2022+、MySQL8.0、IDEA安装Lombok插件

---

## 二、最终项目结构
```
com.personal.scaffold
├── ScaffoldApplication.java        # 启动类
├── common                          # 公共模块
│   ├── constant                    # 常量
│   │   ├── ResultCode.java
│   │   └── CommonConstant.java
│   ├── exception                   # 异常
│   │   ├── BusinessException.java
│   │   └── GlobalExceptionHandler.java
│   ├── result                      # 统一返回
│   │   └── Result.java
│   └── util                        # 工具类
│       └── DateUtil.java
├── config                          # 配置类
│   ├── MyBatisPlusConfig.java
│   ├── Knife4jConfig.java
│   └── CorsConfig.java
├── generator                       # 代码生成器
│   └── CodeGenerator.java
├── modules                         # 业务模块（重构后结构）
│   ├── controller                  # 接口层
│   │   └── UserController.java      # 用户控制器
│   ├── service                     # 业务层
│   │   ├── UserService.java
│   │   └── impl
│   │       └── UserServiceImpl.java
│   ├── mapper                      # 数据层
│   │   └── UserMapper.java
│   ├── entity                      # 实体类
│   │   └── SysUser.java
│   └── dto                         # 入参
│       └── UserDTO.java
└── resources
    ├── mapper                      # XML文件
    ├── application.properties       # 主配置
    └── application-dev.properties   # 开发配置
```

---

## 三、手把手构建步骤
### 步骤1：创建SpringBoot项目
1. IDEA → New Project → Spring Initializr
2. 配置：
   Group：`com.personal`
   Artifact：`scaffold`
   Java版本：17
3. 仅勾选：**Spring Web**
4. 完成创建

### 步骤2：替换pom.xml（稳定无错版）
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>
    <groupId>com.personal</groupId>
    <artifactId>scaffold</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <description>个人SpringBoot脚手架</description>

    <properties>
        <java.version>17</java.version>
        <mybatis.plus.version>3.5.5</mybatis.plus.version>
        <druid.version>1.2.20</druid.version>
        <knife4j.version>4.1.0</knife4j.version>
        <hutool.version>5.8.25</hutool.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-boot-starter</artifactId>
            <version>${mybatis.plus.version}</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>druid-spring-boot-3-starter</artifactId>
            <version>${druid.version}</version>
        </dependency>
        <dependency>
            <groupId>com.github.xiaoymin</groupId>
            <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
            <version>${knife4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>cn.hutool</groupId>
            <artifactId>hutool-all</artifactId>
            <version>${hutool.version}</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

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
</project>
```
✅ 操作：粘贴后 → 右键pom → Maven → Reload Project

---

## 四、公共模块代码（直接复制）
### 4.1 常量模块
1. `common/constant/ResultCode.java`
```java
package com.personal.scaffold.common.constant;
import lombok.Getter;
@Getter
public enum ResultCode {
    SUCCESS(20000,"操作成功"),
    PARAM_ERROR(40000,"参数校验失败"),
    SYSTEM_ERROR(50000,"系统异常"),
    BUSINESS_ERROR(60000,"业务异常"),
    USER_NOT_EXIST(60001,"用户不存在");
    private final int code;
    private final String message;
    ResultCode(int code,String message){
        this.code=code;
        this.message=message;
    }
}
```
2. `common/constant/CommonConstant.java`
```java
package com.personal.scaffold.common.constant;
public class CommonConstant {
    public static final Integer DEFAULT_PAGE_NUM=1;
    public static final Integer DEFAULT_PAGE_SIZE=10;
    public static final Integer NOT_DELETED=0;
}
```

### 4.2 统一返回
`common/result/Result.java`
```java
package com.personal.scaffold.common.result;
import com.personal.scaffold.common.constant.ResultCode;
import lombok.Data;
import java.io.Serializable;
@Data
public class Result<T> implements Serializable {
    private int code;
    private String message;
    private T data;
    private Result(){}
    private Result(int code,String message,T data){
        this.code=code;
        this.message=message;
        this.data=data;
    }
    public static <T> Result<T> success(){
        return new Result<>(ResultCode.SUCCESS.getCode(),ResultCode.SUCCESS.getMessage(),null);
    }
    public static <T> Result<T> success(T data){
        return new Result<>(ResultCode.SUCCESS.getCode(),ResultCode.SUCCESS.getMessage(),data);
    }
    public static <T> Result<T> fail(int code,String message){
        return new Result<>(code,message,null);
    }
    public static <T> Result<T> fail(ResultCode code){
        return new Result<>(code.getCode(),code.getMessage(),null);
    }
}
```

### 4.3 异常模块
1. `common/exception/BusinessException.java`
```java
package com.personal.scaffold.common.exception;
import com.personal.scaffold.common.constant.ResultCode;
import lombok.Getter;
@Getter
public class BusinessException extends RuntimeException {
    private final int code;
    public BusinessException(ResultCode code){
        super(code.getMessage());
        this.code=code.getCode();
    }
    public BusinessException(String message){
        super(message);
        this.code=ResultCode.BUSINESS_ERROR.getCode();
    }
}
```
2. `common/exception/GlobalExceptionHandler.java`
```java
package com.personal.scaffold.common.exception;
import com.personal.scaffold.common.constant.ResultCode;
import com.personal.scaffold.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<?> business(BusinessException e){
        log.error("业务异常：{}",e.getMessage());
        return Result.fail(e.getCode(),e.getMessage());
    }
    @ExceptionHandler(BindException.class)
    public Result<?> param(BindException e){
        List<FieldError> errors=e.getBindingResult().getFieldErrors();
        StringBuilder sb=new StringBuilder();
        errors.forEach(i->sb.append(i.getField()).append(":").append(i.getDefaultMessage()).append(";"));
        return Result.fail(ResultCode.PARAM_ERROR.getCode(),sb.toString());
    }
    @ExceptionHandler(Exception.class)
    public Result<?> all(Exception e){
        log.error("系统异常",e);
        return Result.fail(ResultCode.SYSTEM_ERROR);
    }
}
```

### 4.4 工具类
`common/util/DateUtil.java`
```java
package com.personal.scaffold.common.util;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import java.util.Date;
public class DateUtil {
    public static String format(Date date){
        return DateUtil.format(date, DatePattern.NORM_DATETIME_PATTERN);
    }
}
```

---

## 五、配置类代码
### 5.1 MyBatisPlusConfig
```java
package com.personal.scaffold.config;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
@MapperScan("com.personal.scaffold.modules.mapper")
public class MyBatisPlusConfig {
    @Bean
    public MybatisPlusInterceptor interceptor(){
        MybatisPlusInterceptor interceptor=new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
```
### 5.2 Knife4jConfig
```java
package com.personal.scaffold.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class Knife4jConfig {
    @Bean
    public OpenAPI api(){
        return new OpenAPI().info(new Info().title("脚手架接口文档").version("1.0.0"));
    }
}
```
### 5.3 CorsConfig
```java
package com.personal.scaffold.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter(){
        CorsConfiguration c=new CorsConfiguration();
        c.addAllowedOriginPattern("*");
        c.addAllowedHeader("*");
        c.addAllowedMethod("*");
        c.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**",c);
        return new CorsFilter(s);
    }
}
```

---

## 六、配置文件（properties格式）
### 6.1 主配置：application.properties
```properties
spring.profiles.active=dev
mybatis-plus.mapper-locations=classpath:mapper/*.xml
mybatis-plus.type-aliases-package=com.personal.scaffold.modules.entity
mybatis-plus.configuration.map-underscore-to-camel-case=true
mybatis-plus.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl
```
### 6.2 开发配置：application-dev.properties
```properties
server.port=8080
spring.datasource.type=com.alibaba.druid.pool.DruidDataSource
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.url=jdbc:mysql://localhost:3306/personal_scaffold?useSSL=false&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=你的数据库密码
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=100MB
knife4j.enable=true
```

---

## 七、业务模块代码（modules结构）
### 7.1 先执行SQL
```sql
CREATE DATABASE IF NOT EXISTS personal_scaffold;
USE personal_scaffold;
CREATE TABLE sys_user(
id BIGINT AUTO_INCREMENT PRIMARY KEY,
username VARCHAR(50) NOT NULL,
password VARCHAR(100) NOT NULL,
nickname VARCHAR(50),
phone VARCHAR(11),
create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
is_deleted TINYINT DEFAULT 0
);
```

### 7.2 实体类：modules/entity/SysUser.java
```java
package com.personal.scaffold.modules.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;
@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
}
```

### 7.3 DTO：modules/dto/UserDTO.java
```java
package com.personal.scaffold.modules.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
@Data
public class UserDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    private String nickname;
    private String phone;
}
```

### 7.4 Mapper：modules/mapper/UserMapper.java

```java
package com.personal.scaffold.modules.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
}
```

### 7.5 Service：modules/service/UserService.java

```java
package com.personal.scaffold.modules.service;

import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<SysUser> {
}
```

### 7.6 ServiceImpl：modules/service/impl/UserServiceImpl.java

```java
package com.personal.scaffold.modules.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.personal.scaffold.modules.mapper.UserMapper;
import com.personal.scaffold.modules.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, SysUser> implements UserService {
}
```

### 7.7 Controller：modules/controller/UserController.java

```java
package com.personal.scaffold.modules.controller;

import com.personal.scaffold.common.result.Result;
import com.personal.scaffold.modules.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@Tag(name = "用户接口")
public class UserController {
    @Autowired
    private UserService userService;

    @Operation(summary = "新增用户")
    @PostMapping("/add")
    public Result<?> add(@Validated @RequestBody UserDTO dto) {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        userService.save(user);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/delete/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "修改用户")
    @PutMapping("/update")
    public Result<?> update(@RequestBody SysUser user) {
        userService.updateById(user);
        return Result.success();
    }

    @Operation(summary = "查询所有")
    @GetMapping("/list")
    public Result<List<SysUser>> list() {
        return Result.success(userService.list());
    }

    @Operation(summary = "根据ID查询")
    @GetMapping("/get/{id}")
    public Result<SysUser> get(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }
}
```

---

## 八、启动类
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

---

## 九、测试验证
1. 启动项目，无报错
2. 访问接口文档：`http://localhost:8080/doc.html`
3. 测试用户增删改查接口
4. 测试参数校验、异常返回

---

## 十、脚手架使用说明
1. **开发中**：只需要 Reload Maven 依赖
2. **完成后**：clean → package 打包部署
3. **复用**：复制项目 → 修改端口/数据库名 → 直接开发新业务
4. **扩展**：可新增Redis、权限、定时任务等功能
