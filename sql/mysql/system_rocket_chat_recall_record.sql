-- Rocket.Chat 撤回消息记录（持久化「你撤回了一条消息」占位，供消息列表 lastMessage 及后续历史合并）
-- 执行前请确保已存在 system 库

CREATE TABLE IF NOT EXISTS `system_rocket_chat_recall_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `room_id` varchar(64) NOT NULL COMMENT 'RC 房间 ID',
  `msg_id` varchar(64) NOT NULL COMMENT '被撤回的 RC 消息 ID',
  `original_msg` text COMMENT '原消息文本（用于 3 分钟内重新编辑）',
  `msg_ts` varchar(64) NOT NULL COMMENT '原消息时间戳',
  `recalled_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '撤回时间',
  `user_id` bigint NOT NULL COMMENT '撤回者芋道用户 ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_msg_id` (`msg_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Rocket.Chat 撤回消息记录';
