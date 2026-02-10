-- BPM 审批流程站内信模板（与 Web/App 通知中心、去审批跳转配合）
-- 执行前请确保 system_notify_template 表已存在（见 ruoyi-vue-pro.sql）
-- 参数说明：processInstanceId、taskId 用于前端/App 跳转流程详情；processInstanceName、detailUrl 用于展示

INSERT INTO `system_notify_template` (`name`, `code`, `nickname`, `content`, `type`, `params`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
('流程发起成功', 'bpm_process_instance_created', '审批流程', '您已成功发起流程【${processInstanceName}】，请等待审批。', 2, '["processInstanceName","detailUrl","processInstanceId"]', 0, 'BPM-流程发起时通知申请人', '1', NOW(), '1', NOW(), b'0'),
('流程审批通过', 'bpm_process_instance_approve', '审批流程', '您发起的流程【${processInstanceName}】已审批通过，点击查看详情。', 2, '["processInstanceName","detailUrl","processInstanceId"]', 0, 'BPM-流程通过时通知申请人', '1', NOW(), '1', NOW(), b'0'),
('流程审批不通过', 'bpm_process_instance_reject', '审批流程', '您发起的流程【${processInstanceName}】审批未通过，原因：${reason}，点击查看详情。', 2, '["processInstanceName","detailUrl","processInstanceId","reason"]', 0, 'BPM-流程拒绝时通知申请人', '1', NOW(), '1', NOW(), b'0'),
('待办任务到达', 'bpm_task_assigned', '审批流程', '您有新的待办：${taskName}，流程【${processInstanceName}】，发起人：${startUserNickname}，请及时处理。', 2, '["processInstanceName","detailUrl","processInstanceId","taskId","taskName","startUserNickname"]', 0, 'BPM-任务分配时通知审批人', '1', NOW(), '1', NOW(), b'0'),
('任务审批超时', 'bpm_task_timeout', '审批流程', '您的待办任务【${taskName}】流程【${processInstanceName}】已超时，请尽快处理。', 2, '["processInstanceName","detailUrl","processInstanceId","taskId","taskName"]', 0, 'BPM-任务超时提醒审批人', '1', NOW(), '1', NOW(), b'0')
ON DUPLICATE KEY UPDATE `content` = VALUES(`content`), `params` = VALUES(`params`), `updater` = '1', `update_time` = NOW();
