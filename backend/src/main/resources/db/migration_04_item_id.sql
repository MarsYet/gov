SET NAMES utf8mb4;
USE chengdu_gov;

ALTER TABLE `biz_workorder`
ADD COLUMN `item_id` BIGINT COMMENT '关联政务事项ID' AFTER `business_license`;
