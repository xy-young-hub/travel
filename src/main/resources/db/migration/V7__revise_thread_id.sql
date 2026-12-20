-- ============================================================
-- V7: 去掉 chat.thread_id 的唯一约束
-- 同一个 thread_id 可以有多条对话记录（每轮一条）
-- MySQL 不支持 DROP INDEX IF EXISTS，这里用动态 SQL 做幂等处理
-- ============================================================

-- 1) 唯一索引存在才删除
SET @idx_exists := (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'chat'
      AND index_name   = 'uk_thread_id'
);
SET @ddl := IF(@idx_exists > 0,
    'ALTER TABLE `chat` DROP INDEX `uk_thread_id`',
    'DO 0');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2) 普通索引不存在才创建（按 thread_id 查询仍然走索引）
SET @plain_exists := (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'chat'
      AND index_name   = 'idx_chat_thread_id'
);
SET @ddl2 := IF(@plain_exists > 0,
    'DO 0',
    'ALTER TABLE `chat` ADD INDEX `idx_chat_thread_id` (`thread_id`)');
PREPARE stmt2 FROM @ddl2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;
