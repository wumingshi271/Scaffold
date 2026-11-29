package com.personal.scaffold.migration;

import com.personal.scaffold.config.PasswordConfig;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class UserPasswordMigration {
    private static final int BATCH_SIZE = 100;

    private UserPasswordMigration() {
    }

    public static void main(String[] args) {
        String url = System.getenv("DB_URL");
        String username = System.getenv("DB_USERNAME");
        if (url == null || url.isBlank() || username == null || username.isBlank()) {
            System.err.println("请设置 DB_URL 和 DB_USERNAME，数据库密码从 DB_PASSWORD 读取。");
            System.exit(1);
        }

        try (var connection = DriverManager.getConnection(url, username,
                System.getenv().getOrDefault("DB_PASSWORD", ""))) {
            long migrated = migrate(connection, PasswordConfig.userPasswordEncoder());
            System.out.printf("密码迁移完成，已处理 %d 条，待迁移 0 条。%n", migrated);
        } catch (SQLException | RuntimeException e) {
            System.err.printf("密码迁移失败 (%s)。请检查数据库连接、升级 SQL 和写入权限。%n",
                    e.getClass().getSimpleName());
            System.exit(1);
        }
    }

    static long migrate(Connection connection, PasswordEncoder encoder) throws SQLException {
        connection.setAutoCommit(false);
        try (var select = connection.prepareStatement("""
                SELECT id, password FROM sys_user
                WHERE password_hashed = 0 AND id >= ?
                ORDER BY id LIMIT ?
                """);
             var update = connection.prepareStatement("""
                UPDATE sys_user
                SET password = ?, password_hashed = 1, update_time = update_time
                WHERE id = ? AND password_hashed = 0
                """)) {
            long migrated = 0;
            long firstId = Long.MIN_VALUE;
            while (true) {
                select.setLong(1, firstId);
                select.setInt(2, BATCH_SIZE);
                List<PasswordUpdate> batch = new ArrayList<>(BATCH_SIZE);
                try (var rows = select.executeQuery()) {
                    while (rows.next()) {
                        batch.add(new PasswordUpdate(rows.getLong("id"), encoder.encode(rows.getString("password"))));
                    }
                }
                if (batch.isEmpty()) {
                    break;
                }
                for (PasswordUpdate row : batch) {
                    update.setString(1, row.hash());
                    update.setLong(2, row.id());
                    migrated += update.executeUpdate();
                }
                connection.commit();
                long lastId = batch.get(batch.size() - 1).id();
                if (lastId == Long.MAX_VALUE) {
                    break;
                }
                firstId = lastId + 1;
            }

            try (var check = connection.createStatement();
                 var remaining = check.executeQuery("SELECT COUNT(*) FROM sys_user WHERE password_hashed = 0")) {
                remaining.next();
                if (remaining.getLong(1) != 0) {
                    throw new IllegalStateException("仍有待迁移记录");
                }
            }
            connection.commit();
            return migrated;
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        }
    }

    private record PasswordUpdate(long id, String hash) {
    }
}
