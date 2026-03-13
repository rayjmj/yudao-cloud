-- ----------------------------
-- 在线会议会中聊天消息表
-- 在 yudao-cloud 对应库中执行
-- ----------------------------

CREATE TABLE IF NOT EXISTS `system_meeting_chat_message` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
  `meeting_id`      bigint       NOT NULL COMMENT '会议ID，关联 system_meeting.id',
  `sender_id`       bigint       NOT NULL COMMENT '发送者用户ID',
  `sender_name`     varchar(128) NOT NULL COMMENT '发送者显示名（冗余，便于展示）',
  `target_user_id`  bigint       NULL COMMENT '私聊目标用户ID，NULL 表示群发所有人',
  `content`         text         NOT NULL COMMENT '消息内容（文字/表情编码/图片URL）',
  `msg_type`        varchar(16)  NOT NULL DEFAULT 'TEXT' COMMENT '消息类型：TEXT/EMOJI/IMAGE/FILE',
  `attachment_url`  varchar(1024) NULL COMMENT '附件访问 URL',
  `attachment_name` varchar(255)  NULL COMMENT '附件原名',
  `attachment_size` bigint       NULL COMMENT '附件大小 bytes',
  `attachment_mime` varchar(128)  NULL COMMENT 'MIME 类型',
  `creator`         varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_system_meeting_chat_meeting` (`meeting_id`),
  KEY `idx_system_meeting_chat_meeting_time` (`meeting_id`, `create_time`),
  KEY `idx_system_meeting_chat_sender` (`sender_id`, `create_time`),
  KEY `idx_system_meeting_chat_target` (`target_user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='在线会议会中聊天消息';
