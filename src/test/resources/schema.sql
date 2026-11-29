CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    password_hashed TINYINT NOT NULL DEFAULT 0,
    nickname VARCHAR(50),
    phone VARCHAR(11),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_deleted TINYINT DEFAULT 0,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);
