-- ============================================================
-- V14: 创建 thread_id 表
-- 用途：记录 threadId 与用户的归属关系
-- 对应实体：com.resterant.travel.ai.entity.ThreadId
--
-- 实体字段映射：
--   id        -> BIGINT AUTO_INCREMENT 主键
--   threadId  -> thread_id  VARCHAR
--   userId    -> user_id    BIGINT
--
-- 全部做存在性判断，可重复执行
-- ============================================================

-- 1) 建表（不存在才创建）
CREATE TABLE IF NOT EXISTS `thread_id` (
    `id`        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `thread_id` VARCHAR(64)  NOT NULL COMMENT '对话线程ID',
    `user_id`   BIGINT       NOT NULL COMMENT '所属用户ID',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = '对话线程与用户归属';

-- 2) thread_id 普通索引（不存在才创建）
--    注意：这里刻意不加 UNIQUE，同一个 thread 允许多条记录
SET @idx_exists := (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'thread_id'
      AND index_name   = 'idx_thread_id_thread'
);
SET @ddl := IF(@idx_exists > 0,
    'DO 0',
    'ALTER TABLE `thread_id` ADD INDEX `idx_thread_id_thread` (`thread_id`)');
PREPARE stmt1 FROM @ddl;
EXECUTE stmt1;
DEALLOCATE PREPARE stmt1;

-- 3) user_id 普通索引（不存在才创建，便于按用户查线程）
SET @idx2_exists := (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'thread_id'
      AND index_name   = 'idx_thread_id_user'
);
SET @ddl2 := IF(@idx2_exists > 0,
    'DO 0',
    'ALTER TABLE `thread_id` ADD INDEX `idx_thread_id_user` (`user_id`)');
PREPARE stmt2 FROM @ddl2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;