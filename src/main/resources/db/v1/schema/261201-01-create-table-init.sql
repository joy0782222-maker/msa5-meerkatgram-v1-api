CREATE TABLE users(
    `id`            BIGINT          PRIMARY KEY AUTO_INCREMENT,
    `email`         VARCHAR(100)    NOT NULL,
    `password`      VARCHAR(255)    NOT NULL,
    `nickname`      VARCHAR(20)     CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
    `provider`      VARCHAR(10)     NOT NULL DEFAULT 'NONE',
    `role`          VARCHAR(10)     NOT NULL DEFAULT 'NORMAL',
    `profile`       VARCHAR(255)    NOT NULL,
    `refresh_token` VARCHAR(500)    CHARACTER SET utf8mb4 COLLATE utf8mb4_bin,
    `is_withdraw`   BOOLEAN         NOT NULL DEFAULT FALSE,
    `withdrawn_at`  DATETIME,
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted_at`    DATETIME,

    CONSTRAINT `uk_users_email` UNIQUE (`email`),
    CONSTRAINT `uk_users_nickname` UNIQUE (`nickname`)
);

CREATE TABLE posts(
    `id`            BIGINT          PRIMARY KEY AUTO_INCREMENT,
    `user_id`       BIGINT          NOT NULL,
    `content`       VARCHAR(200)    NOT NULL,
    `image`         VARCHAR(200)    NOT NULL,
    `created_at`    DATETIME(6)     NOT NULL,
    `updated_at`    DATETIME(6)     NOT NULL,
    `deleted_at`    DATETIME(6),

CONSTRAINT `fk_posts_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
);

CREATE INDEX `idx_posts_created_at_id` ON `posts` (`created_at`, `id`);