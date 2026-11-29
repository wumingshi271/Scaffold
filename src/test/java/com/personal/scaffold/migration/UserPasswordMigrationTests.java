package com.personal.scaffold.migration;

import com.personal.scaffold.config.PasswordConfig;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UserPasswordMigrationTests {
    @Test
    void migratesActiveAndDeletedUsersAndCanBeRerun() throws Exception {
        var encoder = PasswordConfig.userPasswordEncoder();
        LocalDateTime timestamp = LocalDateTime.of(2026, 1, 1, 10, 0);
        String hashLikePassword = "a".repeat(96);
        String existingHash = encoder.encode("already encoded");
        try (var connection = DriverManager.getConnection("jdbc:h2:mem:password-migration;MODE=MySQL");
             var schema = new InputStreamReader(getClass().getResourceAsStream("/schema.sql"), StandardCharsets.UTF_8)) {
            RunScript.execute(connection, schema);
            var jdbc = new JdbcTemplate(new SingleConnectionDataSource(connection, true));
            String insert = """
                    INSERT INTO sys_user (id, username, password, password_hashed, is_deleted, create_time, update_time)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            jdbc.update(insert, 1, "active", hashLikePassword, 0, 0, timestamp, timestamp);
            jdbc.update(insert, 2, "deleted", "旧密码", 0, 1, timestamp, timestamp);
            jdbc.update(insert, 3, "migrated", existingHash, 1, 0, timestamp, timestamp);

            assertThat(UserPasswordMigration.migrate(connection, encoder)).isEqualTo(2);
            String firstHash = readHash(jdbc, 1);
            String deletedHash = readHash(jdbc, 2);
            assertThat(encoder.matches(hashLikePassword, firstHash)).isTrue();
            assertThat(encoder.matches("旧密码", deletedHash)).isTrue();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM sys_user WHERE password_hashed = 0", Integer.class))
                    .isZero();
            assertThat(jdbc.queryForObject("SELECT is_deleted FROM sys_user WHERE id = 2", Integer.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject("SELECT update_time FROM sys_user WHERE id = 2", LocalDateTime.class))
                    .isEqualTo(timestamp);

            assertThat(UserPasswordMigration.migrate(connection, encoder)).isZero();
            assertThat(readHash(jdbc, 1)).isEqualTo(firstHash);
            assertThat(readHash(jdbc, 2)).isEqualTo(deletedHash);
            assertThat(readHash(jdbc, 3)).isEqualTo(existingHash);
        }
    }

    private String readHash(JdbcTemplate jdbc, long id) {
        return jdbc.queryForObject("SELECT password FROM sys_user WHERE id = ?", String.class, id);
    }
}
