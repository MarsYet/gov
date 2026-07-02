-- ============================================
-- 成都市智慧政务平台 - 消息通知测试数据
-- 表: sys_notification
-- 通知总数: 15
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- ==================== 消息通知数据 ====================
-- 市民 cdjqsm1 (user_id=298) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(298, '您的办件已受理', '您提交的"医疗保险报销申请"（编号：CD202607020504182992）已由武侯区人力资源和社会保障局受理，正在办理中，请耐心等待。', 'workorder', 101, 0, '2026-07-02 08:30:00'),
(298, '办件进度更新', '您提交的"咨询社保缴纳政策"（编号：CD2026070100084）已办结，请前往"我的办件"查看办理结果并进行评价。', 'workorder', 84, 0, '2026-07-01 16:20:00'),
(298, '证件已发放', '您的"居住证"已办理完成并发放，请前往"我的证件"查看电子证件。如需邮寄，请在"邮寄地址"中确认地址。', 'workorder', NULL, 1, '2026-06-28 10:15:00'),
(298, '系统维护通知', '成都市智慧政务服务平台将于2026年7月5日 23:00-次日02:00 进行系统维护，期间部分功能可能无法使用，请提前安排好办事时间。', 'system', NULL, 1, '2026-06-27 18:00:00'),
(298, '满意度评价提醒', '您提交的"咨询社保缴纳政策"已办结，请及时进行满意度评价，您的评价将帮助我们改进服务质量。', 'workorder', 84, 0, '2026-07-02 09:00:00');

-- 市民 cdqysm1 (user_id=299) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(299, '办件受理通知', '您提交的办件已被相关部门受理，请关注办理进度。', 'workorder', NULL, 0, '2026-07-01 14:30:00'),
(299, '端午节放假安排', '2026年端午节放假时间为6月19日至21日，共3天。放假期间政务服务中心暂停线下业务，线上业务正常办理。', 'notice', NULL, 1, '2026-06-18 09:00:00'),
(299, '医保参保缴费提醒', '2026年度城乡居民基本医疗保险参保缴费工作将于7月1日开始，请符合条件的居民及时参保缴费。', 'notice', NULL, 0, '2026-06-28 10:00:00');

-- 市民 cdjqsm61 (user_id=300) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(300, '办件驳回通知', '您提交的办件因材料不全已被驳回，请查看驳回原因并补充材料后重新提交。', 'workorder', NULL, 0, '2026-07-01 11:20:00'),
(300, '证件即将到期提醒', '您的"食品经营许可证"将于30天后到期，请及时办理延续手续。', 'workorder', NULL, 1, '2026-06-25 09:30:00');

-- 市民 cdjnsm3 (user_id=302) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(302, '办件办结通知', '您提交的办件已办结，请前往"我的办件"查看详情。', 'workorder', NULL, 1, '2026-06-30 15:00:00'),
(302, '系统升级完成通知', '成都市智慧政务服务平台已完成升级，新增"便民服务"、"政务公开"等模块，欢迎体验。', 'system', NULL, 0, '2026-06-29 08:00:00');

-- 市民 cdwhsm4 (user_id=303) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(303, '满意度评价提醒', '您有1件已办结的办件待评价，请及时进行满意度评价。', 'workorder', NULL, 0, '2026-07-01 17:00:00');

-- 市民 cdchsm5 (user_id=304) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(304, '公积金缴存比例调整通知', '自2026年7月1日起，成都市住房公积金缴存比例调整为5%-12%，请关注单位缴存情况。', 'notice', NULL, 1, '2026-06-26 14:00:00');

-- 市民 cdslsm6 (user_id=305) 的通知
INSERT IGNORE INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(305, '居住证办理进度更新', '您的居住证办理申请已进入审批阶段，预计15个工作日内完成。', 'workorder', NULL, 0, '2026-06-28 16:30:00');
