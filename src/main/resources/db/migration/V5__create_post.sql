-- ============================================================
-- V5: 帖子表
-- ============================================================
CREATE TABLE IF NOT EXISTS `post` (
    `id`            BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`       BIGINT   NOT NULL                COMMENT '作者',
    `map_id`        BIGINT   NULL                    COMMENT '关联地点，可为空',
    `content`       TEXT     NOT NULL                COMMENT '正文',
    `review`        TEXT     NULL                    COMMENT '评论摘要/审核备注',
    `like_count`    INT      NOT NULL DEFAULT 0      COMMENT '点赞数',
    `dislike_count` INT      NOT NULL DEFAULT 0      COMMENT '点踩数',
    `created_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_post_user_id` (`user_id`),
    INDEX `idx_post_map_id` (`map_id`),
    CONSTRAINT `fk_post_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
    CONSTRAINT `fk_post_map`  FOREIGN KEY (`map_id`)  REFERENCES `maps` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='帖子表';