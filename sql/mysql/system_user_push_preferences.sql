-- 用户推送偏好表（App 设置页消息通知细分开关）
-- 执行前请确保已存在 system 库

CREATE TABLE IF NOT EXISTS `system_user_push_preferences` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `user_type` tinyint NOT NULL DEFAULT 1 COMMENT '用户类型（1 Admin 2 Member）',
  `enabled` tinyint NOT NULL DEFAULT 1 COMMENT '推送总开关（0 关闭 1 开启）',
  `sound` tinyint NOT NULL DEFAULT 1 COMMENT '声音（0 关 1 开）',
  `vibration` tinyint NOT NULL DEFAULT 1 COMMENT '震动（0 关 1 开）',
  `badge` tinyint NOT NULL DEFAULT 1 COMMENT '角标（0 关 1 开）',
  `im` tinyint NOT NULL DEFAULT 1 COMMENT 'IM 聊天推送（0 关 1 开）',
  `approval` tinyint NOT NULL DEFAULT 1 COMMENT '审批/站内信（0 关 1 开）',
  `attendance` tinyint NOT NULL DEFAULT 1 COMMENT '考勤打卡提醒（0 关 1 开）',
  `report_received` tinyint NOT NULL DEFAULT 1 COMMENT '收到汇报（0 关 1 开）',
  `report_commented` tinyint NOT NULL DEFAULT 1 COMMENT '我的汇报被评论（0 关 1 开）',
  `meeting_remind` tinyint NOT NULL DEFAULT 1 COMMENT '会议开始前提醒（0 关 1 开）',
  `meeting_remind_minutes` int NOT NULL DEFAULT 10 COMMENT '会议提前提醒分钟数（5/10/15/30）',
  `announcement_news` tinyint NOT NULL DEFAULT 1 COMMENT '公告与新闻（0 关 1 开）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_type_tenant` (`user_id`,`user_type`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户推送偏好表';
