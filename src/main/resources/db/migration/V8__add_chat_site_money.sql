-- ============================================================
-- V8: chat 表增加旅游城市、旅游预算
-- 对应 agent 返回的 user_site / user_money
-- 用 information_schema 做存在性判断，保证可重复执行
-- ============================================================

SET @col_site := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name   = 'chat'
      AND column_name  = 'user_site'
);
SET @ddl1 := IF(@col_site = 0,
    'ALTER TABLE `chat` ADD COLUMN `user_site` VARCHAR(64) NULL COMMENT ''旅游城市'' AFTER `thread_id`',
    'DO 0');
PREPARE s1 FROM @ddl1;
EXECUTE s1;
DEALLOCATE PREPARE s1;

SET @col_money := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name   = 'chat'
      AND column_name  = 'user_money'
);
SET @ddl2 := IF(@col_money = 0,
    'ALTER TABLE `chat` ADD COLUMN `user_money` DECIMAL(12,2) NULL COMMENT ''旅游预算（元）'' AFTER `user_site`',
    'DO 0');
PREPARE s2 FROM @ddl2;
EXECUTE s2;
DEALLOCATE PREPARE s2;
