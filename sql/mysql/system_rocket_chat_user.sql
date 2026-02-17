-- Rocket.Chat 与芋道用户映射表（用于 IM 账号打通：yudao 用户 ↔ RC 用户）
-- 执行前请确保已存在 system 库

CREATE TABLE IF NOT EXISTS `system_rocket_chat_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '芋道用户编号（system_users.id）',
  `user_type` tinyint NOT NULL DEFAULT 1 COMMENT '用户类型（1 Admin 2 Member）',
  `rc_user_id` varchar(64) NOT NULL COMMENT 'Rocket.Chat 用户 ID',
  `rc_username` varchar(128) NOT NULL COMMENT 'Rocket.Chat 用户名（与 RC 侧一致，如 yu_123）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_type_tenant` (`user_id`,`user_type`,`tenant_id`),
  KEY `idx_rc_username` (`rc_username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Rocket.Chat 用户映射';
