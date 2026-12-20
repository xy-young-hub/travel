-- ============================================================
-- V12: post_like 表结构补强
--
-- 说明：现有 uk_post_like(post_id, user_id) 已是正确的联合唯一键，
--       无需重建。本脚本只做三件补充：
--         ① 幂等加固：确保联合唯一键存在（旧库若缺失则补上）
--         ② 计数索引：给 post 表点赞数排名加索引
--         ③ 清理：删除与联合唯一键重复的 idx_like_post_id（冗余）
--
-- 全部做存在性判断，可重复执行。
-- ============================================================

-- ① 确保联合唯一键存在（若已存在则跳过）
SET @has_uk := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'post_like'
      AND index_name   = 'uk_post_like'
      AND non_unique   = 0
);
SET @ddl := IF(@has_uk > 0,
    'DO 0',
    'ALTER TABLE `post_like` ADD UNIQUE KEY `uk_post_like` (`post_id`, `user_id`)');
PREPARE s1 FROM @ddl;
EXECUTE s1;
DEALLOCATE PREPARE s1;

-- ② post 表：为"按点赞数排序"加索引（热榜查询用）
SET @has_idx := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'post'
      AND index_name   = 'idx_post_like_count'
);
SET @ddl2 := IF(@has_idx > 0,
    'DO 0',
    'ALTER TABLE `post` ADD INDEX `idx_post_like_count` (`like_count` DESC)');
PREPARE s2 FROM @ddl2;
EXECUTE s2;
DEALLOCATE PREPARE s2;

-- ③ 删除冗余索引 idx_like_post_id
--    （uk_post_like 的最左前缀已是 post_id，该索引重复）
SET @has_dup := (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name   = 'post_like'
      AND index_name   = 'idx_like_post_id'
);
SET @ddl3 := IF(@has_dup > 0,
    'ALTER TABLE `post_like` DROP INDEX `idx_like_post_id`',
    'DO 0');
PREPARE s3 FROM @ddl3;
EXECUTE s3;
DEALLOCATE PREPARE s3;