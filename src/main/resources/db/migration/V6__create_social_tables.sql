-- ============================================================
-- V6: 帖子点赞 + 评论 + 通知 + 操作日志
-- ============================================================

-- 帖子点赞表
CREATE TABLE IF NOT EXISTS `post_like` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `post_id`    BIGINT   NOT NULL COMMENT '帖子ID',
    `user_id`    BIGINT   NOT NULL COMMENT '点赞用户',
    `type`       TINYINT  NOT NULL DEFAULT 1 COMMENT '1=赞 0=踩',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_post_like` (`post_id`, `user_id`),
    KEY `idx_like_post_id` (`post_id`),
    KEY `idx_like_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='帖子点赞表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `post_id`    BIGINT   NOT NULL COMMENT '帖子ID',
    `user_id`    BIGINT   NOT NULL COMMENT '评论人',
    `parent_id`  BIGINT   NULL     COMMENT '父评论ID，NULL 表示一级评论',
    `content`    TEXT     NOT NULL COMMENT '评论内容',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_comment_post_id` (`post_id`),
    KEY `idx_comment_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评论表';

-- 通知表
CREATE TABLE IF NOT EXISTS `notification` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT       NOT NULL COMMENT '接收人',
    `type`       VARCHAR(32)  NOT NULL COMMENT '通知类型：like/comment/system',
    `content`    VARCHAR(500) NOT NULL COMMENT '通知内容',
    `is_read`    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否已读',
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_notification_user` (`user_id`, `is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='通知表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operate_log` (
    `id`              INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `operate_emp_id`  INT UNSIGNED NULL COMMENT '操作人ID',
    `operate_time`    DATETIME     NULL COMMENT '操作时间',
    `class_name`      VARCHAR(100) NULL COMMENT '操作的类名',
    `method_name`     VARCHAR(100) NULL COMMENT '操作的方法名',
    `method_params`   VARCHAR(2000) NULL COMMENT '方法参数',
    `return_value`    VARCHAR(2000) NULL COMMENT '返回值',
    `cost_time`       BIGINT UNSIGNED NULL COMMENT '耗时(ms)',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='操作日志表';