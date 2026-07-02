-- ============================================
-- 迁移脚本 05: 用户收藏事项表
-- 适用于已有数据库的增量升级
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- 用户收藏事项表
CREATE TABLE IF NOT EXISTS `biz_user_favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `item_id` BIGINT NOT NULL COMMENT '事项ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏事项表';
