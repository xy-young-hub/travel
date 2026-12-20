-- ============================================================
-- V16: MQ 消费幂等表
-- 用途：RabbitMQ 至少投递一次，消费端可能重复收到同一条消息；
--      用 (message_id, consumer) 唯一键做幂等，重复直接跳过。
-- 存在性判断，可重复执行
-- ============================================================

CREATE TABLE IF NOT EXISTS `mq_consume_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `message_id`  VARCHAR(64)  NOT NULL COMMENT '消息ID（生产端 MessageId）',
    `consumer`    VARCHAR(64)  NOT NULL COMMENT '消费者标识',
    `status`      VARCHAR(16)  NOT NULL DEFAULT 'DONE' COMMENT '处理状态：DONE / FAILED',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消费时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_message_consumer` (`message_id`, `consumer`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = 'MQ 消费幂等记录';
