-- ============================================================
-- V2: 对话表
-- 一条 chat 对应一轮对话记录，同一个 thread_id 可以有多条
-- ============================================================
CREATE TABLE IF NOT EXISTS `chat` (
    `chat_id`      BIGINT      NOT NULL AUTO_INCREMENT COMMENT '对话ID',
    `user_id`      BIGINT      NOT NULL                COMMENT '所属用户',
    `thread_id`    VARCHAR(64) NOT NULL                COMMENT 'LangGraph 会话ID，可重复',
    `is_interrupt` TINYINT(1)  NOT NULL DEFAULT 0      COMMENT '1=正在等用户回答追问',
    `answer`       TEXT        NULL                    COMMENT 'agent 回复：行程或追问',
    `created_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`chat_id`),
    KEY `idx_chat_thread_id` (`thread_id`),
    KEY `idx_chat_user_id` (`user_id`),
    CONSTRAINT `fk_chat_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='对话表';
