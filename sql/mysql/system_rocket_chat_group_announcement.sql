-- Rocket.Chat 群公告（按群房间存储，App 群信息页「群公告」）
-- 执行前请确保已存在 system 库

CREATE TABLE IF NOT EXISTS `system_rocket_chat_group_announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `room_id` varchar(64) NOT NULL COMMENT 'RC 群房间 ID（rid）',
  `announcement` text COMMENT '群公告内容',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_tenant` (`room_id`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Rocket.Chat 群公告';
