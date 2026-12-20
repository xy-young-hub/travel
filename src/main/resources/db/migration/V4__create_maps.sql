-- ============================================================
-- V4: 地图坐标表（帖子关联的地点信息）
-- ============================================================
CREATE TABLE IF NOT EXISTS `maps` (
    `id`                BIGINT       NOT NULL AUTO_INCREMENT,
    `longitude`         DOUBLE       NULL COMMENT '经度',
    `latitude`          DOUBLE       NULL COMMENT '纬度',
    `formatted_address` VARCHAR(255) NULL COMMENT '完整地址',
    `province`          VARCHAR(64)  NULL COMMENT '省',
    `city`              VARCHAR(64)  NULL COMMENT '市',
    `district`          VARCHAR(64)  NULL COMMENT '区',
    `adcode`            VARCHAR(32)  NULL COMMENT '行政区编码',
    `level`             VARCHAR(32)  NULL COMMENT '地址级别',
    `created_at`        DATETIME     NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`        DATETIME     NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_maps_city` (`city`),
    INDEX `idx_maps_adcode` (`adcode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='地点坐标表';