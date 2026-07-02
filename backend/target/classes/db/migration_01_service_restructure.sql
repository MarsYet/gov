-- ============================================
-- 政务服务事项重构 - 数据库迁移脚本
-- 1. 重构分类体系（按服务对象、部门、主题分类）
-- 2. 为事项表添加服务类型字段
-- 3. 新增企业服务和便民事项
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- 1. 为biz_service_item表添加服务类型字段
ALTER TABLE `biz_service_item` 
ADD COLUMN `service_type` VARCHAR(20) DEFAULT 'personal' COMMENT '服务类型：personal个人/enterprise企业' AFTER `category_name`,
ADD COLUMN `dept_name` VARCHAR(100) COMMENT '所属部门名称（用于按部门分类）' AFTER `service_type`,
ADD COLUMN `theme_tag` VARCHAR(50) COMMENT '主题标签（用于按主题分类）' AFTER `dept_name`;

-- 2. 更新现有分类，增加分类维度
UPDATE `sys_category` SET `category_name` = '户籍办理', `category_code` = 'household_registration', `target_dept` = '公安分局' WHERE `id` = 12;
UPDATE `sys_category` SET `category_name` = '社会保障', `category_code` = 'social_security', `target_dept` = '人力资源和社会保障局' WHERE `id` = 8;
UPDATE `sys_category` SET `category_name` = '教育服务', `category_code` = 'education', `target_dept` = '教育局' WHERE `id` = 9;
UPDATE `sys_category` SET `category_name` = '住房保障', `category_code` = 'housing', `target_dept` = '住房和城乡建设局' WHERE `id` = 10;
UPDATE `sys_category` SET `category_name` = '医疗卫生', `category_code` = 'medical_health', `target_dept` = '医疗保障局' WHERE `id` = 6;
UPDATE `sys_category` SET `category_name` = '交通出行', `category_code` = 'transport', `target_dept` = '交通运输局' WHERE `id` = 11;

-- 3. 新增企业服务分类
INSERT IGNORE INTO `sys_category` (`category_name`, `category_code`, `target_dept`, `sort_order`) VALUES
('市场准入', 'market_access', '市场监督管理局', 13),
('税务服务', 'tax_service', '税务局', 14),
('环保审批', 'environmental_approval', '生态环境局', 15),
('安全生产', 'work_safety', '应急管理局', 16);

-- 4. 更新现有事项的服务类型和部门信息
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '公安分局' WHERE `category_id` = 12;
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '人力资源和社会保障局' WHERE `category_id` = 8;
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '教育局' WHERE `category_id` = 9;
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '住房和城乡建设局' WHERE `category_id` = 10;
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '交通运输局' WHERE `category_id` = 11;
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '医疗保障局' WHERE `category_id` IN (6, 8);
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '市场监督管理局' WHERE `category_id` IN (6, 7);
UPDATE `biz_service_item` SET `service_type` = 'personal', `dept_name` = '城市管理和综合执法局' WHERE `category_id` IN (1, 2, 3, 4, 5);

-- 5. 为主题标签添加数据
UPDATE `biz_service_item` SET `theme_tag` = '出生一件事' WHERE `category_id` IN (8, 12) AND `item_name` LIKE '%出生%';
UPDATE `biz_service_item` SET `theme_tag` = '教育一件事' WHERE `category_id` = 9;
UPDATE `biz_service_item` SET `theme_tag` = '就业一件事' WHERE `category_id` = 8 AND (`item_name` LIKE '%失业%' OR `item_name` LIKE '%社保%');
UPDATE `biz_service_item` SET `theme_tag` = '住房一件事' WHERE `category_id` = 10;
UPDATE `biz_service_item` SET `theme_tag` = '医疗一件事' WHERE `category_id` IN (6, 8) AND `item_name` LIKE '%医保%';
UPDATE `biz_service_item` SET `theme_tag` = '养老一件事' WHERE `category_id` = 8 AND `item_name` LIKE '%养老%';

-- ============================================
-- 新增企业服务事项（category_id=13市场准入）
-- ============================================
INSERT IGNORE INTO `biz_service_item` 
(`item_name`, `item_code`, `category_id`, `category_name`, `service_type`, `dept_name`, `theme_tag`, `description`, `required_materials`, `processing_time`, `processing_flow`, `legal_basis`, `office_address`, `office_hours`, `contact_phone`) 
VALUES
-- 市场准入
('企业设立登记', 'SCZJ001', 13, '市场准入', 'enterprise', '市场监督管理局', '创业一件事', '办理企业营业执照设立登记', '["公司章程", "股东身份证明", "注册资本证明", "经营场所证明", "法定代表人任职文件"]', '5个工作日', '["提交申请", "窗口受理", "材料审核", "核准登记", "发放执照"]', '《公司法》《市场主体登记管理条例》', '政务服务中心市场监管窗口', '周一至周五 9:00-17:00', '028-12345690'),
('个体工商户注册', 'SCZJ002', 13, '市场准入', 'enterprise', '市场监督管理局', '创业一件事', '办理个体工商户营业执照', '["经营者身份证", "经营场所证明", "一寸照片"]', '3个工作日', '["提交申请", "窗口受理", "材料审核", "核准登记", "发放执照"]', '《个体工商户条例》', '政务服务中心市场监管窗口', '周一至周五 9:00-17:00', '028-12345690'),
('营业执照变更', 'SCZJ003', 13, '市场准入', 'enterprise', '市场监督管理局', '创业一件事', '变更营业执照登记事项', '["营业执照正副本", "变更申请书", "相关证明文件", "法定代表人身份证"]', '3个工作日', '["提交申请", "窗口受理", "材料审核", "核准变更", "换发执照"]', '《市场主体登记管理条例》', '政务服务中心市场监管窗口', '周一至周五 9:00-17:00', '028-12345690'),
('营业执照注销', 'SCZJ004', 13, '市场准入', 'enterprise', '市场监督管理局', '创业一件事', '办理营业执照注销登记', '["营业执照正副本", "注销申请书", "清税证明", "清算报告"]', '10个工作日', '["提交申请", "窗口受理", "材料审核", "公示公告", "核准注销"]', '《市场主体登记管理条例》', '政务服务中心市场监管窗口', '周一至周五 9:00-17:00', '028-12345690'),
('食品经营许可证新办', 'SCZJ005', 13, '市场准入', 'enterprise', '市场监督管理局', '创业一件事', '新办食品经营许可证', '["营业执照", "法人身份证", "经营场所平面图", "食品安全管理制度", "从业人员健康证"]', '10个工作日', '["提交申请", "窗口受理", "现场核查", "部门审批", "发放许可证"]', '《食品安全法》', '政务服务中心市场监管窗口', '周一至周五 9:00-17:00', '028-12345690');

-- ============================================
-- 新增税务服务事项（category_id=14）
-- ============================================
INSERT IGNORE INTO `biz_service_item` 
(`item_name`, `item_code`, `category_id`, `category_name`, `service_type`, `dept_name`, `theme_tag`, `description`, `required_materials`, `processing_time`, `processing_flow`, `legal_basis`, `office_address`, `office_hours`, `contact_phone`) 
VALUES
('税务登记', 'SWFW001', 14, '税务服务', 'enterprise', '税务局', '创业一件事', '办理纳税人税务登记', '["营业执照", "法定代表人身份证", "公司章程", "经营场所证明"]', '1个工作日', '["提交申请", "窗口受理", "信息录入", "发放税务登记号"]', '《税收征收管理法》', '政务服务中心税务窗口', '周一至周五 9:00-17:00', '028-12366'),
('发票领用', 'SWFW002', 14, '税务服务', 'enterprise', '税务局', '创业一件事', '申请领用增值税发票', '["税务登记证件", "经办人身份证", "发票领用申请表", "税控设备"]', '1个工作日', '["提交申请", "窗口受理", "资格审核", "发放发票"]', '《发票管理办法》', '政务服务中心税务窗口', '周一至周五 9:00-17:00', '028-12366'),
('纳税申报', 'SWFW003', 14, '税务服务', 'enterprise', '税务局', '创业一件事', '办理增值税、企业所得税等纳税申报', '["纳税申报表", "财务报表", "相关证明材料"]', '即时办结', '["提交申报", "系统受理", "税款缴纳", "完成申报"]', '《税收征收管理法》', '政务服务中心税务窗口', '周一至周五 9:00-17:00', '028-12366'),
('税收优惠备案', 'SWFW004', 14, '税务服务', 'enterprise', '税务局', '创业一件事', '办理税收优惠政策备案', '["营业执照", "税收优惠申请表", "相关证明材料"]', '5个工作日', '["提交申请", "窗口受理", "材料审核", "备案登记", "结果反馈"]', '《税收征收管理法》', '政务服务中心税务窗口', '周一至周五 9:00-17:00', '028-12366'),
('完税证明开具', 'SWFW005', 14, '税务服务', 'enterprise', '税务局', '创业一件事', '开具企业完税证明', '["营业执照", "法定代表人身份证", "完税证明申请表"]', '即时办结', '["提交申请", "窗口受理", "查询核实", "开具证明"]', '《税收征收管理法》', '政务服务中心税务窗口', '周一至周五 9:00-17:00', '028-12366');

-- ============================================
-- 新增环保审批事项（category_id=15）
-- ============================================
INSERT IGNORE INTO `biz_service_item` 
(`item_name`, `item_code`, `category_id`, `category_name`, `service_type`, `dept_name`, `theme_tag`, `description`, `required_materials`, `processing_time`, `processing_flow`, `legal_basis`, `office_address`, `office_hours`, `contact_phone`) 
VALUES
('环境影响评价审批', 'HBPZ001', 15, '环保审批', 'enterprise', '生态环境局', NULL, '建设项目环境影响评价文件审批', '["环评报告书/表", "营业执照", "项目立项文件", "公众参与说明"]', '20个工作日', '["提交申请", "窗口受理", "技术评估", "部门审批", "发放批复"]', '《环境影响评价法》', '政务服务中心生态环境窗口', '周一至周五 9:00-17:00', '028-12369'),
('排污许可证申领', 'HBPZ002', 15, '环保审批', 'enterprise', '生态环境局', NULL, '申请排污许可证', '["排污许可证申请表", "营业执照", "环评批复文件", "排污口规范化说明"]', '15个工作日', '["提交申请", "窗口受理", "材料审核", "现场核查", "发放许可证"]', '《排污许可管理条例》', '政务服务中心生态环境窗口', '周一至周五 9:00-17:00', '028-12369'),
('危险废物经营许可证', 'HBPZ003', 15, '环保审批', 'enterprise', '生态环境局', NULL, '申请危险废物经营许可证', '["经营许可证申请书", "营业执照", "环评批复", "危险废物管理方案"]', '20个工作日', '["提交申请", "窗口受理", "技术评估", "现场核查", "发放许可证"]', '《固体废物污染环境防治法》', '政务服务中心生态环境窗口', '周一至周五 9:00-17:00', '028-12369'),
('辐射安全许可证', 'HBPZ004', 15, '环保审批', 'enterprise', '生态环境局', NULL, '申请辐射安全许可证', '["辐射安全许可证申请表", "营业执照", "辐射工作人员资质证明", "辐射防护措施说明"]', '15个工作日', '["提交申请", "窗口受理", "材料审核", "现场核查", "发放许可证"]', '《放射性污染防治法》', '政务服务中心生态环境窗口', '周一至周五 9:00-17:00', '028-12369'),
('环保竣工验收', 'HBPZ005', 15, '环保审批', 'enterprise', '生态环境局', NULL, '建设项目环保设施竣工验收', '["验收监测报告", "环评批复文件", "环保设施运行记录"]', '15个工作日', '["提交申请", "窗口受理", "现场验收", "出具验收意见"]', '《建设项目环境保护管理条例》', '政务服务中心生态环境窗口', '周一至周五 9:00-17:00', '028-12369');

-- ============================================
-- 新增安全生产事项（category_id=16）
-- ============================================
INSERT IGNORE INTO `biz_service_item` 
(`item_name`, `item_code`, `category_id`, `category_name`, `service_type`, `dept_name`, `theme_tag`, `description`, `required_materials`, `processing_time`, `processing_flow`, `legal_basis`, `office_address`, `office_hours`, `contact_phone`) 
VALUES
('安全生产许可证', 'AQSC001', 16, '安全生产', 'enterprise', '应急管理局', NULL, '申请安全生产许可证', '["安全生产许可证申请书", "营业执照", "安全生产责任制文件", "安全管理人员资质证明"]', '20个工作日', '["提交申请", "窗口受理", "材料审核", "现场核查", "发放许可证"]', '《安全生产许可证条例》', '政务服务中心应急管理窗口', '周一至周五 9:00-17:00', '028-12350'),
('危险化学品经营许可证', 'AQSC002', 16, '安全生产', 'enterprise', '应急管理局', NULL, '申请危险化学品经营许可证', '["经营许可证申请书", "营业执照", "安全评价报告", "从业人员资质证明"]', '20个工作日', '["提交申请", "窗口受理", "技术审查", "现场核查", "发放许可证"]', '《危险化学品安全管理条例》', '政务服务中心应急管理窗口', '周一至周五 9:00-17:00', '028-12350'),
('烟花爆竹经营许可证', 'AQSC003', 16, '安全生产', 'enterprise', '应急管理局', NULL, '申请烟花爆竹经营许可证', '["经营许可证申请表", "营业执照", "经营场所安全条件说明", "从业人员培训证明"]', '15个工作日', '["提交申请", "窗口受理", "材料审核", "现场核查", "发放许可证"]', '《烟花爆竹安全管理条例》', '政务服务中心应急管理窗口', '周一至周五 9:00-17:00', '028-12350'),
('安全设施设计审查', 'AQSC004', 16, '安全生产', 'enterprise', '应急管理局', NULL, '建设项目安全设施设计审查', '["安全设施设计专篇", "建设项目立项文件", "设计单位资质证明"]', '15个工作日', '["提交申请", "窗口受理", "专家审查", "出具审查意见"]', '《建设项目安全设施"三同时"监督管理办法》', '政务服务中心应急管理窗口', '周一至周五 9:00-17:00', '028-12350'),
('安全生产标准化评审', 'AQSC005', 16, '安全生产', 'enterprise', '应急管理局', NULL, '申请安全生产标准化等级评审', '["标准化评审申请表", "安全生产管理制度", "自评报告"]', '30个工作日', '["提交申请", "窗口受理", "材料审核", "现场评审", "发放证书"]', '《安全生产法》', '政务服务中心应急管理窗口', '周一至周五 9:00-17:00', '028-12350');

-- ============================================
-- 新增高频便民事项（个人服务）
-- ============================================
INSERT IGNORE INTO `biz_service_item` 
(`item_name`, `item_code`, `category_id`, `category_name`, `service_type`, `dept_name`, `theme_tag`, `description`, `required_materials`, `processing_time`, `processing_flow`, `legal_basis`, `office_address`, `office_hours`, `contact_phone`) 
VALUES
-- 公安治安 - 高频事项
('护照办理', 'GAGZ006', 12, '公安治安', 'personal', '公安分局', NULL, '申请普通护照', '["身份证原件", "户口簿", "近期免冠照片", "申请表"]', '10个工作日', '["提交申请", "窗口受理", "材料审核", "制证发放", "领取护照"]', '《护照法》', '政务服务中心公安出入境窗口', '周一至周五 9:00-17:00', '028-12367'),
('港澳通行证办理', 'GAGZ007', 12, '公安治安', 'personal', '公安分局', NULL, '申请往来港澳通行证及签注', '["身份证原件", "户口簿", "近期免冠照片", "申请表"]', '10个工作日', '["提交申请", "窗口受理", "材料审核", "制证发放", "领取证件"]', '《中国公民往来港澳台地区管理办法》', '政务服务中心公安出入境窗口', '周一至周五 9:00-17:00', '028-12367'),
('台湾通行证办理', 'GAGZ008', 12, '公安治安', 'personal', '公安分局', NULL, '申请往来台湾通行证及签注', '["身份证原件", "户口簿", "近期免冠照片", "申请表"]', '10个工作日', '["提交申请", "窗口受理", "材料审核", "制证发放", "领取证件"]', '《中国公民往来台湾地区管理办法》', '政务服务中心公安出入境窗口', '周一至周五 9:00-17:00', '028-12367'),
('驾驶证申领', 'GAGZ009', 12, '公安治安', 'personal', '公安分局', NULL, '申领机动车驾驶证', '["身份证原件", "体检证明", "近期免冠照片", "申请表"]', '30个工作日', '["提交申请", "窗口受理", "预约考试", "科目一考试", "科目二考试", "科目三考试", "发放驾驶证"]', '《机动车驾驶证申领和使用规定》', '政务服务中心公安交管窗口', '周一至周五 9:00-17:00', '028-12123'),
('驾驶证换证', 'GAGZ010', 12, '公安治安', 'personal', '公安分局', NULL, '机动车驾驶证到期换证', '["身份证原件", "原驾驶证", "体检证明", "近期免冠照片"]', '3个工作日', '["提交申请", "窗口受理", "材料审核", "制证发放", "领取新证"]', '《机动车驾驶证申领和使用规定》', '政务服务中心公安交管窗口', '周一至周五 9:00-17:00', '028-12123'),

-- 社保医保 - 高频事项
('医保卡办理', 'SBYB006', 8, '社会保障', 'personal', '医疗保障局', '医疗一件事', '申领医疗保险卡', '["身份证原件", "一寸白底照片", "填写申请表"]', '5个工作日', '["提交材料", "窗口受理", "审核制卡", "通知领卡"]', '《社会保险法》', '政务服务中心医保窗口', '周一至周五 9:00-17:00', '028-12333'),
('公积金提取', 'SBYB007', 8, '社会保障', 'personal', '住房公积金管理中心', '住房一件事', '提取住房公积金', '["身份证原件", "公积金联名卡", "提取事由证明（购房合同/租房合同等）"]', '3个工作日', '["提交申请", "窗口受理", "材料审核", "审批提取", "资金划转"]', '《住房公积金管理条例》', '政务服务中心公积金窗口', '周一至周五 9:00-17:00', '028-12329'),
('公积金贷款', 'SBYB008', 8, '社会保障', 'personal', '住房公积金管理中心', '住房一件事', '申请住房公积金贷款', '["身份证原件", "户口本", "购房合同", "首付款证明", "收入证明"]', '15个工作日', '["提交申请", "窗口受理", "资格审核", "贷款审批", "签订合同", "发放贷款"]', '《住房公积金管理条例》', '政务服务中心公积金窗口', '周一至周五 9:00-17:00', '028-12329'),

-- 医疗卫生
('健康证明办理', 'YLWS001', 6, '医疗卫生', 'personal', '卫生健康委员会', NULL, '办理从业人员健康证明', '["身份证原件", "近期免冠照片", "体检表"]', '3个工作日', '["提交申请", "窗口受理", "体检", "审核发证"]', '《食品安全法》《公共场所卫生管理条例》', '政务服务中心卫健窗口', '周一至周五 9:00-17:00', '028-12320'),
('生育登记', 'YLWS002', 6, '医疗卫生', 'personal', '卫生健康委员会', '出生一件事', '办理生育登记服务', '["夫妻双方身份证", "结婚证", "户口本", "生育服务证申请表"]', '即时办结', '["提交申请", "窗口受理", "材料审核", "登记发证"]', '《人口与计划生育法》', '政务服务中心卫健窗口', '周一至周五 9:00-17:00', '028-12320');

-- 更新分类排序
UPDATE `sys_category` SET `sort_order` = 1 WHERE `id` = 12; -- 户籍办理
UPDATE `sys_category` SET `sort_order` = 2 WHERE `id` = 8;  -- 社会保障
UPDATE `sys_category` SET `sort_order` = 3 WHERE `id` = 10; -- 住房保障
UPDATE `sys_category` SET `sort_order` = 4 WHERE `id` = 9;  -- 教育服务
UPDATE `sys_category` SET `sort_order` = 5 WHERE `id` = 11; -- 交通出行
UPDATE `sys_category` SET `sort_order` = 6 WHERE `id` = 6;  -- 医疗卫生
UPDATE `sys_category` SET `sort_order` = 10 WHERE `id` = 13; -- 市场准入
UPDATE `sys_category` SET `sort_order` = 11 WHERE `id` = 14; -- 税务服务
UPDATE `sys_category` SET `sort_order` = 12 WHERE `id` = 15; -- 环保审批
UPDATE `sys_category` SET `sort_order` = 13 WHERE `id` = 16; -- 安全生产

-- 重置自增ID
ALTER TABLE `sys_category` AUTO_INCREMENT = 17;
ALTER TABLE `biz_service_item` AUTO_INCREMENT = 101;

-- 完成迁移
SELECT '数据库迁移完成！' AS message;
