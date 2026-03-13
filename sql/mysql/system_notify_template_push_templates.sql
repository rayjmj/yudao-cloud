-- =============================================================================
-- 站内信模版类型扩展 + 推送模版（商业主流 App 风格文案）
-- 与 App 端推送偏好（approval/attendance/report_received/report_commented/meeting_remind/announcement_news）对应
-- 执行顺序：先执行本 SQL 再执行 bpm_notify_template.sql（若尚未执行）；或单独执行本 SQL 做增量
-- =============================================================================

-- ----------------------------
-- 1. 扩展站内信模版类型字典（system_notify_template_type）
-- 原有：1=通知公告，2=系统消息；新增：30=审批/站内信，40=考勤打卡，50=收到汇报，60=汇报被评论，70=会议提醒
-- ----------------------------
-- 使用可用的 id 区间插入（若 23xx 已占用可改为 24xx）
INSERT INTO `system_dict_data` (`id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2300, 30, '审批/站内信', '30', 'system_notify_template_type', 0, 'primary', '', '审批待办、流程结果等', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'system_notify_template_type' AND value = '30');
INSERT INTO `system_dict_data` (`id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2301, 40, '考勤打卡', '40', 'system_notify_template_type', 0, 'success', '', '上下班打卡提醒', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'system_notify_template_type' AND value = '40');
INSERT INTO `system_dict_data` (`id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2302, 50, '收到汇报', '50', 'system_notify_template_type', 0, 'warning', '', '他人发给我汇报时', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'system_notify_template_type' AND value = '50');
INSERT INTO `system_dict_data` (`id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2303, 60, '汇报被评论', '60', 'system_notify_template_type', 0, 'warning', '', '我提交的汇报被评论时', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'system_notify_template_type' AND value = '60');
INSERT INTO `system_dict_data` (`id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT 2304, 70, '会议提醒', '70', 'system_notify_template_type', 0, 'info', '', '会议开始前提醒', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_dict_data WHERE dict_type = 'system_notify_template_type' AND value = '70');

-- ----------------------------
-- 2. 审批类模版（type=30）- 商业风格：简洁、可操作
-- 若已执行 bpm_notify_template.sql 则更新已有记录；否则需先执行 bpm_notify_template.sql 再执行本段 UPDATE
-- 占位符：后端 Hutool StrUtil.format(Map) 使用 ${key}，与 bpm_notify_template 一致
-- ----------------------------
UPDATE `system_notify_template` SET `type` = 30, `nickname` = '审批', `content` = '您发起的【${processInstanceName}】已提交，请等待审批。', `params` = '["processInstanceName","detailUrl","processInstanceId"]', `remark` = 'BPM-流程发起时通知申请人', `updater` = '1', `update_time` = NOW() WHERE `code` = 'bpm_process_instance_created' AND `deleted` = b'0';
UPDATE `system_notify_template` SET `type` = 30, `nickname` = '审批', `content` = '【${processInstanceName}】已通过，点击查看。', `params` = '["processInstanceName","detailUrl","processInstanceId"]', `remark` = 'BPM-流程通过时通知申请人', `updater` = '1', `update_time` = NOW() WHERE `code` = 'bpm_process_instance_approve' AND `deleted` = b'0';
UPDATE `system_notify_template` SET `type` = 30, `nickname` = '审批', `content` = '【${processInstanceName}】未通过，原因：${reason}，点击查看。', `params` = '["processInstanceName","detailUrl","processInstanceId","reason"]', `remark` = 'BPM-流程拒绝时通知申请人', `updater` = '1', `update_time` = NOW() WHERE `code` = 'bpm_process_instance_reject' AND `deleted` = b'0';
UPDATE `system_notify_template` SET `type` = 30, `nickname` = '审批', `content` = '您有一条待办：${taskName}，流程【${processInstanceName}】，发起人 ${startUserNickname}，请及时处理。', `params` = '["processInstanceName","detailUrl","processInstanceId","taskId","taskName","startUserNickname"]', `remark` = 'BPM-任务分配时通知审批人', `updater` = '1', `update_time` = NOW() WHERE `code` = 'bpm_task_assigned' AND `deleted` = b'0';
UPDATE `system_notify_template` SET `type` = 30, `nickname` = '审批', `content` = '待办【${taskName}】已超时，请尽快处理。', `params` = '["processInstanceName","detailUrl","processInstanceId","taskId","taskName"]', `remark` = 'BPM-任务超时提醒审批人', `updater` = '1', `update_time` = NOW() WHERE `code` = 'bpm_task_timeout' AND `deleted` = b'0';

-- ----------------------------
-- 3. 考勤打卡模版（type=40）- 仅当 code 不存在时插入
-- ----------------------------
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '上班打卡提醒', 'attendance_remind_check_in', '考勤', '该上班打卡啦，记得及时签到哦。', 40, '[]', 0, '考勤-上班前提醒未签到用户', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'attendance_remind_check_in' AND deleted = b'0');
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '下班打卡提醒', 'attendance_remind_check_out', '考勤', '记得下班签退哦。', 40, '[]', 0, '考勤-下班前提醒已签到未签退用户', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'attendance_remind_check_out' AND deleted = b'0');

-- ----------------------------
-- 4. 汇报模版（type=50 收到汇报，type=60 汇报被评论）
-- ----------------------------
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '收到汇报', 'report_received', '汇报', '${senderName} 向您发送了汇报「${reportTitle}」，请查收。', 50, '["reportId","reportTitle","senderName"]', 0, '汇报-提交时通知接收人', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'report_received' AND deleted = b'0');
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '汇报被评论', 'report_commented', '汇报', '您的汇报「${reportTitle}」收到新评论，点击查看。', 60, '["reportId","reportTitle","commentUserName"]', 0, '汇报-被评论时通知汇报人', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'report_commented' AND deleted = b'0');

-- ----------------------------
-- 5. 会议模版（type=70）：会议邀请、会议即将开始
-- ----------------------------
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '会议邀请', 'meeting_invite', '会议', '${inviterName} 邀请你参加会议：${title}，点击查看详情。', 70, '["meetingId","inviterName","title"]', 0, '在线会议-创建/预约时通知参与人', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'meeting_invite' AND deleted = b'0');
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '会议即将开始', 'meeting_remind', '会议', '「${meetingTitle}」即将在 ${minutes} 分钟后开始，请准时参加。', 70, '["meetingRoomId","meetingBookingId","meetingTitle","minutes"]', 0, '会议-开始前 N 分钟提醒预约人', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'meeting_remind' AND deleted = b'0');

-- ----------------------------
-- 6. 公告与新闻（type=1 通知公告）
-- ----------------------------
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '新公告发布', 'announcement_published', '公告', '新公告：${title}，点击查看。', 1, '["announcementId","title"]', 0, '公告-发布时全员通知', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'announcement_published' AND deleted = b'0');
INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
SELECT '新资讯发布', 'news_published', '资讯', '新资讯：${title}，点击查看。', 1, '["newsId","title"]', 0, '资讯-发布时全员通知', '1', NOW(), '1', NOW(), b'0' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM system_notify_template WHERE code = 'news_published' AND deleted = b'0');
