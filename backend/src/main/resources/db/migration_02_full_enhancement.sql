-- ============================================
-- 政务服务系统全面增强 - 数据库迁移脚本
-- 1. 为事项表添加办理条件、地区适用范围字段
-- 2. 为工单表添加备注字段
-- 3. 为证件表添加电子证照URL字段
-- 4. 更新现有事项数据
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- 1. 为biz_service_item表添加办理条件和地区适用字段
ALTER TABLE `biz_service_item`
ADD COLUMN `apply_conditions` TEXT COMMENT '办理条件说明' AFTER `theme_tag`,
ADD COLUMN `applicable_districts` VARCHAR(500) COMMENT '适用地区，JSON数组，空表示全市适用' AFTER `apply_conditions`;

-- 2. 为biz_workorder表添加备注字段
ALTER TABLE `biz_workorder`
ADD COLUMN `user_remark` TEXT COMMENT '用户备注' AFTER `rating_comment`;

-- 3. 为biz_certificate表添加电子证照URL字段及发证相关字段
ALTER TABLE `biz_certificate`
ADD COLUMN IF NOT EXISTS `electronic_cert_url` VARCHAR(500) COMMENT '电子证照URL' AFTER `delivery_info`;

-- 3.1 补充biz_certificate表缺失的发证机关、发证日期、有效期字段（兼容旧库）
ALTER TABLE `biz_certificate`
ADD COLUMN IF NOT EXISTS `issue_dept` VARCHAR(100) COMMENT '发证机关' AFTER `dept_name`,
ADD COLUMN IF NOT EXISTS `issue_date` DATE COMMENT '发证日期' AFTER `issue_dept`,
ADD COLUMN IF NOT EXISTS `expire_date` DATE COMMENT '有效期截止日期' AFTER `issue_date`;

-- 3.2 补充biz_certificate表缺失的持证人姓名字段（兼容旧库）
ALTER TABLE `biz_certificate`
ADD COLUMN IF NOT EXISTS `holder_name` VARCHAR(50) COMMENT '持证人姓名' AFTER `user_name`;

-- 4. 为现有事项添加办理条件
UPDATE `biz_service_item` SET `apply_conditions` = '具有本市户籍或持有有效居住证的居民' WHERE `category_id` = 12;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市参加社会保险的参保人员' WHERE `category_id` = 8;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市有合法稳定住所的居民' WHERE `category_id` = 10;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市接受教育的学生及家长' WHERE `category_id` = 9;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市居住且需要就医的居民' WHERE `category_id` = 6;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市需要办理交通业务的居民' WHERE `category_id` = 11;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市依法注册的企业法人' WHERE `category_id` = 13;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市依法纳税的企业' WHERE `category_id` = 14;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市行政区域内需要办理环保审批的企业' WHERE `category_id` = 15;
UPDATE `biz_service_item` SET `apply_conditions` = '在本市行政区域内需要办理安全生产许可的企业' WHERE `category_id` = 16;

-- 5. 为现有事项添加地区适用范围（默认全市适用）
UPDATE `biz_service_item` SET `applicable_districts` = '["锦江区","青羊区","金牛区","武侯区","成华区","双流区"]' WHERE `applicable_districts` IS NULL;

-- 6. 为现有证件添加电子证照URL（模拟数据）
UPDATE `biz_certificate` SET `electronic_cert_url` = CONCAT('https://gov-platform.oss-cn-wuhan.aliyuncs.com/certs/', `cert_no`, '.pdf') WHERE `electronic_cert_url` IS NULL;

-- 7. 为现有工单添加用户备注（模拟数据）
UPDATE `biz_workorder` SET `user_remark` = '请尽快办理，谢谢' WHERE `user_remark` IS NULL AND `status` = '已办结' LIMIT 5;

-- 完成迁移
SELECT '数据库迁移完成！' AS message;
