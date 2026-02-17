-- Rocket.Chat 群组/房间用户设置（免打扰、置顶、提醒、保存到通讯录、备注、本群昵称）
-- 执行前请确保已存在 system 库

CREATE TABLE IF NOT EXISTS `system_rocket_chat_group_user_settings` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '芋道用户编号',
  `room_id` varchar(64) NOT NULL COMMENT 'RC 房间 ID（rid，私聊/群聊通用）',
  `mute` tinyint NOT NULL DEFAULT 0 COMMENT '消息免打扰（0 否 1 是）',
  `pin` tinyint NOT NULL DEFAULT 0 COMMENT '置顶聊天（0 否 1 是）',
  `save_to_contacts` tinyint NOT NULL DEFAULT 1 COMMENT '保存到通讯录（0 否 1 是）',
  `remind` tinyint NOT NULL DEFAULT 0 COMMENT '提醒（0 否 1 是）',
  `remark` varchar(128) DEFAULT '' COMMENT '备注',
  `my_nickname` varchar(64) DEFAULT '' COMMENT '我在本群的昵称',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_room_tenant` (`user_id`,`room_id`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Rocket.Chat 群组用户设置';

-- 若表是旧版创建的（没有 remind 列），可执行下面一句；若已含 remind 则跳过
ALTER TABLE `system_rocket_chat_group_user_settings` ADD COLUMN `remind` tinyint NOT NULL DEFAULT 0 COMMENT '提醒（0 否 1 是）' AFTER `save_to_contacts`;

-- 若表曾包含 fold 列需清理：ALTER TABLE system_rocket_chat_group_user_settings DROP COLUMN fold;
