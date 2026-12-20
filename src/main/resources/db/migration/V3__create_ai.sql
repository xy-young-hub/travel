-- ============================================================
-- V3: AI 人设表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ai` (
    `ai_id`       INT          NOT NULL AUTO_INCREMENT COMMENT '人设ID',
    `ai_name`     VARCHAR(255) NOT NULL DEFAULT 'AI助手' COMMENT '人设名称',
    `personality` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '人设描述',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`ai_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI人设表';