-- ============================================================
-- V10: post 表增加 chat_id
-- 用于记录帖子来自哪条对话，并防止同一对话重复发帖
-- 存在性判断，可重复执行
-- ============================================================

SET @has_col := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name   = 'post'
      AND column_name  = 'chat_id'
);
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE `post` ADD COLUMN `chat_id` BIGINT NULL COMMENT ''来源对话ID'' AFTER `id`',
    'DO 0');
PREPARE s1 FROM @ddl;
EXECUTE s1;
DEALLOCATE PREPARE s1;