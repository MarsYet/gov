-- ============================================
-- 数据库迁移脚本 - 添加服务对象字段
-- 用于区分个人/法人/企业服务
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- 给 biz_service_item 表添加 target_audience 字段
ALTER TABLE `biz_service_item` 
ADD COLUMN `target_audience` VARCHAR(50) DEFAULT '个人' COMMENT '服务对象：个人/法人/企业/全部' AFTER `service_type`;

-- 给 biz_workorder 表添加 target_audience 字段
ALTER TABLE `biz_workorder` 
ADD COLUMN `target_audience` VARCHAR(50) DEFAULT '个人' COMMENT '服务对象：个人/法人/企业' AFTER `category_name`;

-- 给 biz_workorder 表添加企业相关字段
ALTER TABLE `biz_workorder` 
ADD COLUMN `company_name` VARCHAR(200) COMMENT '企业名称' AFTER `target_audience`,
ADD COLUMN `legal_person` VARCHAR(100) COMMENT '法人代表' AFTER `company_name`,
ADD COLUMN `business_license` VARCHAR(50) COMMENT '营业执照号' AFTER `legal_person`;
