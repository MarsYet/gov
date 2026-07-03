-- ============================================
-- 成都市智慧政务平台 - 数据库初始化
-- ============================================
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS chengdu_gov DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE chengdu_gov;

-- 1. 区表
DROP TABLE IF EXISTS `sys_district`;
CREATE TABLE `sys_district` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `district_name` VARCHAR(50) NOT NULL COMMENT '区名称',
  `district_code` VARCHAR(20) NOT NULL COMMENT '区编码',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1启用 0停用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_district_code` (`district_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区表';

-- 2. 部门表
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `dept_name` VARCHAR(100) NOT NULL COMMENT '部门名称',
  `dept_code` VARCHAR(50) NOT NULL COMMENT '部门编码',
  `district_id` BIGINT NOT NULL COMMENT '所属区ID',
  `district_name` VARCHAR(50) COMMENT '所属区名称',
  `dept_type` VARCHAR(50) COMMENT '部门类型',
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_code` (`dept_code`),
  KEY `idx_district_id` (`district_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 3. 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(200) NOT NULL COMMENT '密码BCrypt加密',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `gender` VARCHAR(10) COMMENT '性别',
  `phone` VARCHAR(20) COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `avatar` VARCHAR(500) COMMENT '头像URL',
  `work_no` VARCHAR(50) COMMENT '工号',
  `position` VARCHAR(50) COMMENT '职位',
  `district_id` BIGINT COMMENT '所属区ID',
  `district_name` VARCHAR(50) COMMENT '所属区名称',
  `dept_id` BIGINT COMMENT '所属部门ID',
  `dept_name` VARCHAR(100) COMMENT '所属部门名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码：citizen/staff/dept_admin/district_admin/city_admin/super_admin',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1在职/启用 0离职/停用',
  `last_login_time` DATETIME COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_district_id` (`district_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 4. 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) COMMENT '描述',
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 5. 事项分类表
DROP TABLE IF EXISTS `sys_category`;
CREATE TABLE `sys_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `category_code` VARCHAR(50) NOT NULL COMMENT '分类编码',
  `target_dept` VARCHAR(100) COMMENT '目标部门类型，用于自动派单',
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='事项分类表';

-- 5. 政务服务事项表
DROP TABLE IF EXISTS `biz_service_item`;
CREATE TABLE `biz_service_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `item_name` VARCHAR(100) NOT NULL COMMENT '事项名称',
  `item_code` VARCHAR(50) NOT NULL COMMENT '事项编码',
  `category_id` BIGINT NOT NULL COMMENT '所属分类ID',
  `category_code` VARCHAR(50) COMMENT '分类编码',
  `category_name` VARCHAR(50) COMMENT '分类名称',
  `service_type` VARCHAR(20) DEFAULT '办理' COMMENT '事项类型：办理/证件',
  `target_audience` VARCHAR(20) DEFAULT '个人' COMMENT '服务对象：个人/企业',
  `dept_name` VARCHAR(100) COMMENT '办理部门名称',
  `theme_tag` VARCHAR(50) COMMENT '主题标签',
  `apply_conditions` TEXT COMMENT '申请条件',
  `applicable_districts` VARCHAR(200) COMMENT '适用区域，逗号分隔',
  `description` TEXT COMMENT '事项描述/办事指南',
  `required_materials` TEXT COMMENT '所需材料，JSON数组',
  `processing_time` VARCHAR(50) COMMENT '办理时限',
  `processing_flow` TEXT COMMENT '办理流程，JSON数组',
  `legal_basis` TEXT COMMENT '法律依据',
  `office_address` VARCHAR(200) COMMENT '办理地址',
  `office_hours` VARCHAR(100) COMMENT '办公时间',
  `contact_phone` VARCHAR(50) COMMENT '咨询电话',
  `sort_order` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1 COMMENT '1启用 0停用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_item_code` (`item_code`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_category_code` (`category_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='政务服务事项表';

-- 6. 工单表
DROP TABLE IF EXISTS `biz_workorder`;
CREATE TABLE `biz_workorder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(30) NOT NULL COMMENT '申请编号',
  `apply_no` VARCHAR(30) COMMENT '受理编号',
  `title` VARCHAR(200) NOT NULL COMMENT '事项标题',
  `category_id` BIGINT COMMENT '分类ID',
  `category_name` VARCHAR(50) COMMENT '分类名称',
  `item_id` BIGINT COMMENT '服务事项ID',
  `target_audience` VARCHAR(20) DEFAULT '个人' COMMENT '服务对象：个人/企业',
  `company_name` VARCHAR(200) COMMENT '企业名称',
  `legal_person` VARCHAR(50) COMMENT '法人代表',
  `business_license` VARCHAR(50) COMMENT '营业执照号',
  `content` TEXT COMMENT '申请内容/描述',
  `submitter_id` BIGINT COMMENT '提交人ID',
  `submitter_name` VARCHAR(50) COMMENT '提交人姓名',
  `contact_name` VARCHAR(50) COMMENT '联系人姓名',
  `applicant_id_card` VARCHAR(20) COMMENT '申请人身份证号',
  `contact_phone` VARCHAR(20) COMMENT '联系电话',
  `district_id` BIGINT COMMENT '所属区ID',
  `district_name` VARCHAR(50) COMMENT '所属区名称',
  `address` VARCHAR(300) COMMENT '详细地址',
  `urgency` VARCHAR(20) DEFAULT '普通' COMMENT '紧急程度',
  `attach_urls` TEXT COMMENT '附件URL，JSON数组',
  `materials_json` TEXT COMMENT '申请材料JSON',
  `dept_id` BIGINT COMMENT '受理部门ID',
  `dept_name` VARCHAR(100) COMMENT '受理部门名称',
  `assignee_id` BIGINT COMMENT '办理人员ID',
  `assignee_name` VARCHAR(50) COMMENT '办理人员姓名',
  `status` VARCHAR(20) DEFAULT '待受理' COMMENT '状态：待受理/受理中/待办结/已办结/已驳回/已退回/已完成',
  `process_step` INT DEFAULT 0 COMMENT '当前流程步骤 0提交申请 1窗口受理 2部门审批 3办结发证',
  `reject_reason` VARCHAR(500) COMMENT '驳回原因',
  `accept_time` DATETIME COMMENT '受理时间',
  `result` TEXT COMMENT '办理结果',
  `result_attach` TEXT COMMENT '办理结果附件',
  `rating` INT COMMENT '满意度评分 1-5',
  `rating_comment` VARCHAR(500) COMMENT '评价内容',
  `rating_time` DATETIME COMMENT '评价时间',
  `user_remark` TEXT COMMENT '用户备注',
  `complete_time` DATETIME COMMENT '办结时间',
  `deadline` DATETIME COMMENT '办理期限',
  `is_overdue` TINYINT DEFAULT 0 COMMENT '是否超期',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_submitter_id` (`submitter_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_assignee_id` (`assignee_id`),
  KEY `idx_status` (`status`),
  KEY `idx_district_id` (`district_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='政务服务事项申请表（原工单表）';

-- 7. 办理流程节点表
DROP TABLE IF EXISTS `biz_process_step`;
CREATE TABLE `biz_process_step` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '申请ID',
  `order_no` VARCHAR(30) COMMENT '申请编号',
  `step_order` INT NOT NULL COMMENT '步骤序号',
  `step_name` VARCHAR(50) NOT NULL COMMENT '步骤名称：提交申请/窗口受理/部门审批/办结发证',
  `action` VARCHAR(50) COMMENT '操作：submit/accept/reject/approve/complete',
  `opinion` TEXT COMMENT '审批意见',
  `operator_id` BIGINT COMMENT '操作人ID',
  `operator_name` VARCHAR(50) COMMENT '操作人姓名',
  `dept_id` BIGINT COMMENT '处理部门',
  `dept_name` VARCHAR(100) COMMENT '部门名称',
  `status` VARCHAR(20) DEFAULT 'processing' COMMENT 'processing/done/rejected',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='办理流程节点表';

-- 7. 工单办理记录表
DROP TABLE IF EXISTS `biz_workorder_log`;
CREATE TABLE `biz_workorder_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '工单ID',
  `order_no` VARCHAR(30) COMMENT '工单编号',
  `action` VARCHAR(50) NOT NULL COMMENT '操作类型：submit/assign/process/complete/rate/return',
  `action_desc` VARCHAR(200) COMMENT '操作描述',
  `content` TEXT COMMENT '办理内容/意见',
  `attach_urls` TEXT COMMENT '附件URL',
  `operator_id` BIGINT COMMENT '操作人ID',
  `operator_name` VARCHAR(50) COMMENT '操作人姓名',
  `operator_role` VARCHAR(50) COMMENT '操作人角色',
  `from_status` VARCHAR(20) COMMENT '变更前状态',
  `to_status` VARCHAR(20) COMMENT '变更后状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单办理记录表';

-- 8. 公告表
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL,
  `content` TEXT,
  `notice_type` VARCHAR(20) DEFAULT '通知' COMMENT '通知/公告/提醒',
  `publisher_id` BIGINT COMMENT '发布人ID',
  `publisher_name` VARCHAR(50) COMMENT '发布人姓名',
  `target_role` VARCHAR(50) COMMENT '目标角色，ALL表示全部',
  `status` TINYINT DEFAULT 1 COMMENT '1发布 0草稿',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 9. 操作日志表
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '操作人ID',
  `username` VARCHAR(50) COMMENT '操作人账号',
  `real_name` VARCHAR(50) COMMENT '操作人姓名',
  `module` VARCHAR(50) COMMENT '操作模块',
  `action` VARCHAR(50) COMMENT '操作类型',
  `description` VARCHAR(500) COMMENT '操作描述',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(500) COMMENT '浏览器UA',
  `request_params` TEXT COMMENT '请求参数',
  `cost_time` BIGINT COMMENT '耗时ms',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 10. 登录日志表
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) COMMENT '登录账号',
  `real_name` VARCHAR(50) COMMENT '姓名',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(500) COMMENT '浏览器UA',
  `status` TINYINT DEFAULT 1 COMMENT '1成功 0失败',
  `message` VARCHAR(200) COMMENT '消息',
  `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 11. 系统配置表
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` TEXT COMMENT '配置值',
  `config_name` VARCHAR(100) COMMENT '配置名称',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 12. 消息通知表
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '接收人ID',
  `title` VARCHAR(200) COMMENT '通知标题',
  `content` TEXT COMMENT '通知内容',
  `type` VARCHAR(20) COMMENT '类型：workorder/notice/system',
  `icon` VARCHAR(50) DEFAULT 'bell' COMMENT '图标标识',
  `link_url` VARCHAR(500) COMMENT '点击跳转链接',
  `category` VARCHAR(20) DEFAULT 'system' COMMENT '分类：workorder/certificate/complaint/system/notice',
  `related_id` BIGINT COMMENT '关联ID',
  `is_read` TINYINT DEFAULT 0 COMMENT '0未读 1已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- 13. 证件表
DROP TABLE IF EXISTS `biz_certificate`;
CREATE TABLE `biz_certificate` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `cert_name` VARCHAR(100) NOT NULL COMMENT '证件名称',
  `cert_no` VARCHAR(50) NOT NULL COMMENT '证件编号',
  `user_id` BIGINT NOT NULL COMMENT '持有人ID',
  `user_name` VARCHAR(50) COMMENT '持有人姓名',
  `holder_name` VARCHAR(50) COMMENT '持证人姓名',
  `order_id` BIGINT COMMENT '关联工单ID',
  `order_no` VARCHAR(30) COMMENT '关联工单编号',
  `item_name` VARCHAR(100) COMMENT '办理事项名称',
  `dept_name` VARCHAR(100) COMMENT '办理部门名称',
  `issue_dept` VARCHAR(100) COMMENT '发证机关',
  `issue_date` DATE COMMENT '发证日期',
  `expire_date` DATE COMMENT '有效期截止日期',
  `status` VARCHAR(20) DEFAULT 'completed' COMMENT '状态：processing/completed/delivered/received',
  `delivery_info` TEXT COMMENT '邮寄信息，JSON格式',
  `electronic_cert_url` VARCHAR(500) COMMENT '电子证照URL',
  `complete_time` DATETIME COMMENT '办结时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_cert_no` (`cert_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='证件表';

-- 14. 投诉/建议/举报/反映表
DROP TABLE IF EXISTS `biz_complaint`;
CREATE TABLE `biz_complaint` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `complaint_no` VARCHAR(30) NOT NULL COMMENT '编号',
  `type` VARCHAR(20) NOT NULL COMMENT '类型：complaint投诉/suggestion建议/report举报/reflection反映',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '详细内容',
  `submitter_id` BIGINT NOT NULL COMMENT '提交人ID',
  `submitter_name` VARCHAR(50) COMMENT '提交人姓名',
  `district_id` BIGINT COMMENT '所属区ID',
  `district_name` VARCHAR(50) COMMENT '所属区名称',
  `dept_id` BIGINT COMMENT '处理部门ID',
  `dept_name` VARCHAR(100) COMMENT '处理部门名称',
  `status` VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending待受理/processing处理中/completed已办结/rejected已退回',
  `priority` VARCHAR(20) DEFAULT 'normal' COMMENT '优先级：normal普通/urgent紧急',
  `attach_urls` TEXT COMMENT '附件URL列表，JSON格式',
  `handle_result` TEXT COMMENT '处理结果',
  `handler_id` BIGINT COMMENT '处理人ID',
  `handler_name` VARCHAR(50) COMMENT '处理人姓名',
  `handle_time` DATETIME COMMENT '处理时间',
  `rating` INT COMMENT '评分1-5',
  `rating_comment` TEXT COMMENT '评价内容',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_complaint_no` (`complaint_no`),
  KEY `idx_submitter_id` (`submitter_id`),
  KEY `idx_district_id` (`district_id`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉/建议/举报/反映表';

-- 15. 投诉处理日志表
DROP TABLE IF EXISTS `biz_complaint_log`;
CREATE TABLE `biz_complaint_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `complaint_id` BIGINT NOT NULL COMMENT '投诉ID',
  `action` VARCHAR(50) NOT NULL COMMENT '操作：submit提交/accept受理/assign转办/handle处理/complete办结/reject退回',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `operator_name` VARCHAR(50) COMMENT '操作人姓名',
  `content` TEXT COMMENT '操作内容/意见',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_complaint_id` (`complaint_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉处理日志表';

-- 16. 用户邮寄地址表
DROP TABLE IF EXISTS `sys_user_address`;
CREATE TABLE `sys_user_address` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `contact_name` VARCHAR(50) NOT NULL COMMENT '收件人姓名',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '收件人电话',
  `province` VARCHAR(50) COMMENT '省',
  `city` VARCHAR(50) COMMENT '市',
  `district` VARCHAR(50) COMMENT '区',
  `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `postal_code` VARCHAR(10) COMMENT '邮政编码',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址：0否，1是',
  `address_tag` VARCHAR(30) COMMENT '地址标签：家/公司/学校/其他',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户邮寄地址表';

-- 17. 政务公开-栏目表
DROP TABLE IF EXISTS `cms_column`;
CREATE TABLE `cms_column` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `column_name` VARCHAR(50) NOT NULL COMMENT '栏目名称',
  `column_code` VARCHAR(50) NOT NULL COMMENT '栏目编码',
  `description` VARCHAR(255) COMMENT '栏目描述',
  `icon` VARCHAR(50) COMMENT '图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1启用 0停用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_column_code` (`column_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='政务公开-栏目表';

-- 18. 政务公开-文章表
DROP TABLE IF EXISTS `cms_article`;
CREATE TABLE `cms_article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `sub_title` VARCHAR(200) COMMENT '副标题',
  `summary` VARCHAR(500) COMMENT '摘要',
  `content` LONGTEXT COMMENT '正文（富文本HTML）',
  `cover_url` VARCHAR(500) COMMENT '封面图URL',
  `column_id` BIGINT NOT NULL COMMENT '所属栏目ID',
  `column_name` VARCHAR(50) COMMENT '所属栏目名称',
  `author_id` BIGINT COMMENT '作者/发布人ID',
  `author_name` VARCHAR(50) COMMENT '作者/发布人姓名',
  `dept_id` BIGINT COMMENT '发布部门ID',
  `dept_name` VARCHAR(100) COMMENT '发布部门名称',
  `district_id` BIGINT COMMENT '所属区ID',
  `district_name` VARCHAR(50) COMMENT '所属区名称',
  `tags` VARCHAR(255) COMMENT '标签，逗号分隔',
  `source` VARCHAR(100) COMMENT '来源',
  `status` VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft草稿/pending待审核/published已发布/rejected驳回/archived归档',
  `audit_remark` VARCHAR(500) COMMENT '审核备注',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶 0否 1是',
  `is_recommend` TINYINT DEFAULT 0 COMMENT '是否推荐 0否 1是',
  `is_hot` TINYINT DEFAULT 0 COMMENT '是否热门 0否 1是',
  `is_home_show` TINYINT DEFAULT 1 COMMENT '是否首页显示 0否 1是',
  `is_carousel` TINYINT DEFAULT 0 COMMENT '是否轮播展示 0否 1是',
  `priority` INT DEFAULT 0 COMMENT '排序优先级，越大越靠前',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `publish_time` DATETIME COMMENT '发布时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` TINYINT DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_column_id` (`column_id`),
  KEY `idx_status` (`status`),
  KEY `idx_publish_time` (`publish_time`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_is_top` (`is_top`),
  KEY `idx_is_recommend` (`is_recommend`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='政务公开-文章表';

-- 19. 政务公开-文章附件表
DROP TABLE IF EXISTS `cms_article_attachment`;
CREATE TABLE `cms_article_attachment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `article_id` BIGINT NOT NULL COMMENT '文章ID',
  `file_name` VARCHAR(200) NOT NULL COMMENT '文件名称',
  `file_url` VARCHAR(500) NOT NULL COMMENT '文件URL',
  `file_size` BIGINT COMMENT '文件大小(字节)',
  `file_type` VARCHAR(50) COMMENT '文件类型',
  `download_count` INT DEFAULT 0 COMMENT '下载次数',
  `sort_order` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_article_id` (`article_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='政务公开-文章附件表';

-- 用户收藏事项表
DROP TABLE IF EXISTS `biz_user_favorite`;
CREATE TABLE `biz_user_favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `item_id` BIGINT NOT NULL COMMENT '事项ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_item` (`user_id`, `item_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏事项表';

-- ============================================
-- 初始化数据
-- ============================================

-- 角色初始化
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `sort_order`) VALUES
('超级管理员', 'super_admin', '系统超级管理员，拥有所有权限', 1),
('市级管理员', 'city_admin', '成都市管理员，可管理全市数据', 2),
('区管理员', 'district_admin', '区级管理员，管理本区数据', 3),
('部门管理员', 'dept_admin', '部门管理员，管理本部门工单和人员', 4),
('部门工作人员', 'staff', '部门工作人员，办理工单', 5),
('市民', 'citizen', '市民用户，提交工单和评价', 6);

-- 事项分类初始化
INSERT INTO `sys_category` (`category_name`, `category_code`, `target_dept`, `sort_order`) VALUES
('城市管理', 'city_management', '城市管理和综合执法局', 1),
('环境卫生', 'environment', '城市管理和综合执法局', 2),
('道路维修', 'road_repair', '住房和城乡建设局', 3),
('噪音扰民', 'noise', '城市管理和综合执法局', 4),
('占道经营', 'street_vendor', '城市管理和综合执法局', 5),
('食品安全', 'food_safety', '市场监督管理局', 6),
('消费投诉', 'consumer', '市场监督管理局', 7),
('社保医保', 'social_security', '人力资源和社会保障局', 8),
('教育', 'education', '教育局', 9),
('住房物业', 'housing', '住房和城乡建设局', 10),
('交通运输', 'transport', '交通运输局', 11),
('公安治安', 'public_security', '公安分局', 12);

-- 区初始化
INSERT INTO `sys_district` (`district_name`, `district_code`, `sort_order`) VALUES
('锦江区', '510104', 1),
('青羊区', '510105', 2),
('金牛区', '510106', 3),
('武侯区', '510107', 4),
('成华区', '510108', 5),
('双流区', '510122', 6);

-- 部门初始化（6区 × 8部门 = 48个部门）
INSERT INTO `sys_dept` (`dept_name`, `dept_code`, `district_id`, `district_name`, `dept_type`, `sort_order`, `status`) VALUES
-- 锦江区
('锦江区城市管理和综合执法局', '510104_city_management', 1, '锦江区', '城市管理和综合执法局', 1, 1),
('锦江区公安分局', '510104_public_security', 1, '锦江区', '公安分局', 2, 1),
('锦江区市场监督管理局', '510104_market_supervision', 1, '锦江区', '市场监督管理局', 3, 1),
('锦江区人力资源和社会保障局', '510104_human_resources', 1, '锦江区', '人力资源和社会保障局', 4, 1),
('锦江区医疗保障局', '510104_medical_security', 1, '锦江区', '医疗保障局', 5, 1),
('锦江区教育局', '510104_education', 1, '锦江区', '教育局', 6, 1),
('锦江区住房和城乡建设局', '510104_housing_construction', 1, '锦江区', '住房和城乡建设局', 7, 1),
('锦江区交通运输局', '510104_transport', 1, '锦江区', '交通运输局', 8, 1),
-- 青羊区
('青羊区城市管理和综合执法局', '510105_city_management', 2, '青羊区', '城市管理和综合执法局', 1, 1),
('青羊区公安分局', '510105_public_security', 2, '青羊区', '公安分局', 2, 1),
('青羊区市场监督管理局', '510105_market_supervision', 2, '青羊区', '市场监督管理局', 3, 1),
('青羊区人力资源和社会保障局', '510105_human_resources', 2, '青羊区', '人力资源和社会保障局', 4, 1),
('青羊区医疗保障局', '510105_medical_security', 2, '青羊区', '医疗保障局', 5, 1),
('青羊区教育局', '510105_education', 2, '青羊区', '教育局', 6, 1),
('青羊区住房和城乡建设局', '510105_housing_construction', 2, '青羊区', '住房和城乡建设局', 7, 1),
('青羊区交通运输局', '510105_transport', 2, '青羊区', '交通运输局', 8, 1),
-- 金牛区
('金牛区城市管理和综合执法局', '510106_city_management', 3, '金牛区', '城市管理和综合执法局', 1, 1),
('金牛区公安分局', '510106_public_security', 3, '金牛区', '公安分局', 2, 1),
('金牛区市场监督管理局', '510106_market_supervision', 3, '金牛区', '市场监督管理局', 3, 1),
('金牛区人力资源和社会保障局', '510106_human_resources', 3, '金牛区', '人力资源和社会保障局', 4, 1),
('金牛区医疗保障局', '510106_medical_security', 3, '金牛区', '医疗保障局', 5, 1),
('金牛区教育局', '510106_education', 3, '金牛区', '教育局', 6, 1),
('金牛区住房和城乡建设局', '510106_housing_construction', 3, '金牛区', '住房和城乡建设局', 7, 1),
('金牛区交通运输局', '510106_transport', 3, '金牛区', '交通运输局', 8, 1),
-- 武侯区
('武侯区城市管理和综合执法局', '510107_city_management', 4, '武侯区', '城市管理和综合执法局', 1, 1),
('武侯区公安分局', '510107_public_security', 4, '武侯区', '公安分局', 2, 1),
('武侯区市场监督管理局', '510107_market_supervision', 4, '武侯区', '市场监督管理局', 3, 1),
('武侯区人力资源和社会保障局', '510107_human_resources', 4, '武侯区', '人力资源和社会保障局', 4, 1),
('武侯区医疗保障局', '510107_medical_security', 4, '武侯区', '医疗保障局', 5, 1),
('武侯区教育局', '510107_education', 4, '武侯区', '教育局', 6, 1),
('武侯区住房和城乡建设局', '510107_housing_construction', 4, '武侯区', '住房和城乡建设局', 7, 1),
('武侯区交通运输局', '510107_transport', 4, '武侯区', '交通运输局', 8, 1),
-- 成华区
('成华区城市管理和综合执法局', '510108_city_management', 5, '成华区', '城市管理和综合执法局', 1, 1),
('成华区公安分局', '510108_public_security', 5, '成华区', '公安分局', 2, 1),
('成华区市场监督管理局', '510108_market_supervision', 5, '成华区', '市场监督管理局', 3, 1),
('成华区人力资源和社会保障局', '510108_human_resources', 5, '成华区', '人力资源和社会保障局', 4, 1),
('成华区医疗保障局', '510108_medical_security', 5, '成华区', '医疗保障局', 5, 1),
('成华区教育局', '510108_education', 5, '成华区', '教育局', 6, 1),
('成华区住房和城乡建设局', '510108_housing_construction', 5, '成华区', '住房和城乡建设局', 7, 1),
('成华区交通运输局', '510108_transport', 5, '成华区', '交通运输局', 8, 1),
-- 双流区
('双流区城市管理和综合执法局', '510122_city_management', 6, '双流区', '城市管理和综合执法局', 1, 1),
('双流区公安分局', '510122_public_security', 6, '双流区', '公安分局', 2, 1),
('双流区市场监督管理局', '510122_market_supervision', 6, '双流区', '市场监督管理局', 3, 1),
('双流区人力资源和社会保障局', '510122_human_resources', 6, '双流区', '人力资源和社会保障局', 4, 1),
('双流区医疗保障局', '510122_medical_security', 6, '双流区', '医疗保障局', 5, 1),
('双流区教育局', '510122_education', 6, '双流区', '教育局', 6, 1),
('双流区住房和城乡建设局', '510122_housing_construction', 6, '双流区', '住房和城乡建设局', 7, 1),
('双流区交通运输局', '510122_transport', 6, '双流区', '交通运输局', 8, 1);

-- 系统配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_name`, `remark`) VALUES
('system_name', '成都市智慧政务平台', '系统名称', ''),
('order_timeout_days', '7', '工单超期天数', '工作日'),
('upload_max_size', '10', '上传文件大小限制(MB)', ''),
('work_hours_start', '09:00', '工作开始时间', ''),
('work_hours_end', '17:00', '工作结束时间', '');

-- 重置自增ID
ALTER TABLE `sys_role` AUTO_INCREMENT = 7;
ALTER TABLE `sys_category` AUTO_INCREMENT = 13;
ALTER TABLE `sys_district` AUTO_INCREMENT = 7;
ALTER TABLE `sys_dept` AUTO_INCREMENT = 49;
ALTER TABLE `sys_config` AUTO_INCREMENT = 6;

-- 政务公开-栏目初始化
INSERT INTO `cms_column` (`column_name`, `column_code`, `description`, `icon`, `sort_order`, `status`) VALUES
('政策法规', 'policy', '国家、省、市颁布的法律法规及规范性文件', 'Document', 1, 1),
('通知公告', 'notice', '面向社会发布的各类通知公告', 'Bell', 2, 1),
('部门动态', 'dept_news', '各部门工作动态、新闻宣传', 'OfficeBuilding', 3, 1),
('工作信息', 'work_info', '日常工作部署与重要工作信息', 'Briefcase', 4, 1),
('公示公开', 'publicity', '需要向社会公开的各类事项', 'View', 5, 1),
('办事指南', 'guide', '办事流程、申请条件、材料清单等', 'Guide', 6, 1),
('招标采购', 'tender', '政府采购、招标公告、结果公示', 'Money', 7, 1),
('人事信息', 'hr', '人事任免、招聘招考信息', 'User', 8, 1);
