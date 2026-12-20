-- ============================================================
-- V15: 补建 is_deleted 表（帖子软删除标记）
-- 背景：实体 com.resterant.travel.post.entity.IsDeleted 映射了 is_deleted 表，
--       DeleteMapper / PostService 都在用，但 V1-V14 里从来没有建过这张表，
--       全新库启动后一发帖、一查删帖就会报 Table 'demo.is_deleted' doesn't exist。
-- 存在性判断，可重复执行
-- ============================================================

CREATE TABLE IF NOT EXISTS `is_deleted` (
    `id`         BIGINT     NOT NULL AUTO_INCREMENT COMMENT '主键',
    `post_id`    BIGINT     NOT NULL COMMENT '帖子ID',
    `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已删除：1=已删除',
    PRIMARY KEY (`id`),
    KEY `idx_is_deleted_post` (`post_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci
  COMMENT = '帖子软删除标记';
