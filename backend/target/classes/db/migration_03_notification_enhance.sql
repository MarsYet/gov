-- ============================================
-- 通知系统全面增强 - 数据库迁移
-- 1. 增强 sys_notification 表字段
-- 2. 添加通知测试数据
-- ============================================
SET NAMES utf8mb4;
USE chengdu_gov;

-- 1. 增强 sys_notification 表
ALTER TABLE `sys_notification`
    ADD COLUMN IF NOT EXISTS `icon` VARCHAR(50) DEFAULT 'bell' COMMENT '图标标识' AFTER `type`,
    ADD COLUMN IF NOT EXISTS `link_url` VARCHAR(500) COMMENT '点击跳转链接' AFTER `icon`,
    ADD COLUMN IF NOT EXISTS `category` VARCHAR(20) DEFAULT 'system' COMMENT '分类：workorder/certificate/complaint/system/notice' AFTER `link_url`;

-- 2. 更新现有通知数据（为已有通知填充默认值）
UPDATE `sys_notification` SET `category` = 'system', `icon` = 'bell' WHERE `category` IS NULL;

-- 3. 插入工单类通知测试数据
INSERT INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `icon`, `link_url`, `category`, `related_id`, `is_read`, `create_time`) VALUES
(53, '工单已受理', '您的工单 CD202607011530001234 已被武侯区政务中心受理，正在办理中', 'notification', 'document-checked', '/workorder/1/detail', 'workorder', 1, 0, '2026-07-03 09:15:00'),
(53, '工单审批通过', '您的工单 CD202607011530001234 审批已通过，请等待办结发证', 'notification', 'circle-check', '/workorder/1/detail', 'workorder', 1, 0, '2026-07-03 11:30:00'),
(53, '证件已签发', '您的 居民身份证 已签发完毕，可在线查看电子证照', 'notification', 'ticket', '/my-certificates', 'certificate', NULL, 0, '2026-07-03 14:00:00'),
(54, '工单被退回', '您的工单 CD202607020930005678 被退回，原因：材料不齐全，请补充身份证复印件', 'notification', 'warning', '/workorder/5/detail', 'workorder', 5, 0, '2026-07-03 10:00:00'),
(54, '投诉处理中', '您的投诉 TS20260703001 已被受理，相关部门正在调查处理', 'notification', 'chat-line-round', '/complaint/detail/1', 'complaint', 1, 0, '2026-07-03 13:20:00'),
(55, '新工单待处理', '市民 李明 提交了 社保卡申领 工单，请及时处理', 'notification', 'bell', '/workorder/3/detail', 'workorder', 3, 0, '2026-07-03 08:30:00'),
(55, '工单即将超时', '工单 CD20260701001 已超过48小时未办结，请尽快处理', 'notification', 'clock', '/workorder/2/detail', 'workorder', 2, 1, '2026-07-02 16:00:00'),
(53, '系统通知', '成都市政务服务平台将于本周六凌晨2:00-4:00进行系统维护升级', 'notification', 'setting', '', 'system', NULL, 1, '2026-07-02 18:00:00'),
(54, '系统通知', '2026年第三季度政务服务满意度调查已开始，欢迎参与', 'notification', 'star', '/portal', 'system', NULL, 1, '2026-07-01 09:00:00'),
(53, '证件即将到期', '您的 驾驶证 将于30天后到期，请及时办理换证手续', 'notification', 'warning', '/my-certificates', 'certificate', NULL, 0, '2026-07-03 08:00:00'),
(56, '新工单分配', '您有一个新的工单 居住证办理 需要处理', 'notification', 'bell', '/workorder/4/detail', 'workorder', 4, 0, '2026-07-03 09:45:00'),
(56, '投诉待处理', '市民 张伟民 对噪音扰民问题进行了投诉，请及时跟进', 'notification', 'chat-line-round', '/complaint/detail/2', 'complaint', 2, 0, '2026-07-03 11:00:00');

-- 4. 给每个用户至少一条通知
INSERT INTO `sys_notification` (`user_id`, `title`, `content`, `type`, `icon`, `link_url`, `category`, `related_id`, `is_read`, `create_time`)
SELECT u.id, '欢迎使用智慧政务平台', CONCAT('您好，', u.real_name, '，欢迎使用成都市智慧政务服务平台！您可以通过本平台在线办理各类政务服务事项。'),
       'notification', 'present', '/portal', 'system', NULL, 0, NOW()
FROM `sys_user` u
WHERE NOT EXISTS (SELECT 1 FROM `sys_notification` n WHERE n.user_id = u.id AND n.title = '欢迎使用智慧政务平台');

SELECT '通知系统增强完成！' AS message;
