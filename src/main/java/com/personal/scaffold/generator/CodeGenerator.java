package com.personal.scaffold.generator;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CodeGenerator {
    private static final String DEFAULT_PARENT_PACKAGE = "com.personal.scaffold";

    public static void main(String[] args) {
        String projectDir = System.getProperty("user.dir");
        String url = property("generator.db.url", "GENERATOR_DB_URL",
                "jdbc:mysql://localhost:3306/scaffold_dev?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf-8");
        String username = property("generator.db.username", "GENERATOR_DB_USERNAME", "root");
        String password = property("generator.db.password", "GENERATOR_DB_PASSWORD", "");
        String author = property("generator.author", "GENERATOR_AUTHOR", System.getProperty("user.name", "scaffold"));
        String moduleName = property("generator.module", "GENERATOR_MODULE", "modules");
        String tables = property("generator.tables", "GENERATOR_TABLES", "sys_user");

        List<String> tableNames = Arrays.stream(tables.split(","))
                .map(String::trim)
                .filter(table -> !table.isEmpty())
                .toList();

        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> builder
                        .author(author)
                        .outputDir(Paths.get(projectDir, "src", "main", "java").toString())
                        .dateType(DateType.TIME_PACK)
                        .disableOpenDir())
                .packageConfig(builder -> builder
                        .parent(DEFAULT_PARENT_PACKAGE)
                        .moduleName(moduleName)
                        .pathInfo(Collections.singletonMap(OutputFile.xml,
                                Paths.get(projectDir, "src", "main", "resources", "mapper").toString())))
                .strategyConfig(builder -> builder
                        .addInclude(tableNames)
                        .entityBuilder()
                        .enableLombok()
                        .enableTableFieldAnnotation()
                        .logicDeleteColumnName("is_deleted")
                        .idType(IdType.AUTO)
                        .naming(NamingStrategy.underline_to_camel)
                        .columnNaming(NamingStrategy.underline_to_camel)
                        .mapperBuilder()
                        .enableMapperAnnotation()
                        .serviceBuilder()
                        .formatServiceFileName("%sService")
                        .controllerBuilder()
                        .enableRestStyle())
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }

    private static String property(String key, String envKey, String defaultValue) {
        String value = System.getProperty(key);
        if (value != null && !value.isBlank()) {
            return value;
        }
        value = System.getenv(envKey);
        if (value != null && !value.isBlank()) {
            return value;
        }
        return defaultValue;
    }
}
