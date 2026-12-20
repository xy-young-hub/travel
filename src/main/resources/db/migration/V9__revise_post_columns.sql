-- ============================================================
-- V9: post 表对齐新实体
--   map_id  -> travel_destination
--   content -> post_content
--   新增 ai_content、people_money
-- 全部做存在性判断，可重复执行
-- ============================================================

-- 1) map_id -> travel_destination
SET @has_old := (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='post' AND column_name='map_id');
SET @has_new := (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='post' AND column_name='travel_destination');
SET @ddl := IF(@has_old > 0 AND @has_new = 0,
    'ALTER TABLE `post` CHANGE COLUMN `map_id` `travel_destination` BIGINT NULL COMMENT ''目的地ID''',
    'DO 0');
PREPARE s1 FROM @ddl; EXECUTE s1; DEALLOCATE PREPARE s1;

-- 2) content -> post_content
SET @has_old := (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='post' AND column_name='content');
SET @has_new := (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='post' AND column_name='post_content');
SET @ddl := IF(@has_old > 0 AND @has_new = 0,
    'ALTER TABLE `post` CHANGE COLUMN `content` `post_content` TEXT NOT NULL COMMENT ''用户发布的正文''',
    'DO 0');
PREPARE s2 FROM @ddl; EXECUTE s2; DEALLOCATE PREPARE s2;

-- 3) 新增 ai_content
SET @has_new := (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='post' AND column_name='ai_content');
SET @ddl := IF(@has_new = 0,
    'ALTER TABLE `post` ADD COLUMN `ai_content` TEXT NULL COMMENT ''AI生成的行程内容'' AFTER `post_content`',
    'DO 0');
PREPARE s3 FROM @ddl; EXECUTE s3; DEALLOCATE PREPARE s3;

-- 4) 新增 people_money
SET @has_new := (SELECT COUNT(*) FROM information_schema.columns
                 WHERE table_schema=DATABASE() AND table_name='post' AND column_name='people_money');
SET @ddl := IF(@has_new = 0,
    'ALTER TABLE `post` ADD COLUMN `people_money` VARCHAR(128) NULL COMMENT ''人数/预算描述'' AFTER `ai_content`',
    'DO 0');
PREPARE s4 FROM @ddl; EXECUTE s4; DEALLOCATE PREPARE s4;
