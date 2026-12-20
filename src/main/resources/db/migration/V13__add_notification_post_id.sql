-- ============================================================
-- V13: notification 表补充 post_id 列
-- 对齐 Notification 实体（com.resterant.travel.notification.entity.Notification）
-- 实体中有 postId 字段，但表里缺少 post_id 列，此处补上
--
-- 全部做存在性判断，可重复执行
-- ============================================================

SET @has_col := (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name   = 'notification'
      AND column_name  = 'post_id'
);
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE `notification` ADD COLUMN `post_id` BIGINT NULL COMMENT ''关联帖子ID'' AFTER `type`',
    'DO 0');
PREPARE s1 FROM @ddl;
EXECUTE s1;
DEALLOCATE PREPARE s1;

-- 给 post_id 加普通索引，便于按帖子查通知
SET @has_idx := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'notification'
      AND index_name   = 'idx_notification_post_id'
);
SET @ddl2 := IF(@has_idx = 0,
    'ALTER TABLE `notification` ADD INDEX `idx_notification_post_id` (`post_id`)',
    'DO 0');
PREPARE s2 FROM @ddl2;
EXECUTE s2;
DEALLOCATE PREPARE s2;