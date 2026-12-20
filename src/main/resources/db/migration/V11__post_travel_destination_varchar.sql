-- ============================================================
-- V11: post.travel_destination 由 BIGINT 改为 VARCHAR(64)
-- 与 Post 实体（String travelDestination）保持一致
-- 存城市名，例如 "武汉"
-- ============================================================

-- 0) 先删掉指向 maps(id) 的外键：
--    V5 给 post.map_id 建了 fk_post_map，V9 把列改名成 travel_destination 后外键还在，
--    此时把 BIGINT 改成 VARCHAR 会直接报 3780（字段与外键类型不兼容），全新库必然失败。
SET @fk_exists := (
    SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
    WHERE CONSTRAINT_SCHEMA = DATABASE()
      AND TABLE_NAME        = 'post'
      AND CONSTRAINT_NAME   = 'fk_post_map'
      AND CONSTRAINT_TYPE   = 'FOREIGN KEY'
);
SET @ddl := IF(@fk_exists > 0,
    'ALTER TABLE `post` DROP FOREIGN KEY `fk_post_map`',
    'DO 0');
PREPARE s0 FROM @ddl;
EXECUTE s0;
DEALLOCATE PREPARE s0;

SET @col_type := (
    SELECT DATA_TYPE FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name   = 'post'
      AND column_name  = 'travel_destination'
);
SET @ddl := IF(@col_type IS NOT NULL AND @col_type <> 'varchar',
    'ALTER TABLE `post` MODIFY COLUMN `travel_destination` VARCHAR(64) NULL COMMENT ''目的地城市''',
    'DO 0');
PREPARE s1 FROM @ddl;
EXECUTE s1;
DEALLOCATE PREPARE s1;