-- App 推送 Token 表（Admin 用户登录 App 后上报 Expo Push Token，用于审批等推送）
-- 执行前请确保已存在 system 库

CREATE TABLE IF NOT EXISTS `system_push_token` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户编号',
  `user_type` tinyint NOT NULL DEFAULT 1 COMMENT '用户类型（1 Admin 2 Member）',
  `platform` varchar(16) NOT NULL DEFAULT 'ios' COMMENT '平台：ios=Expo 推送，android=阿里云移动推送',
  `token` varchar(512) NOT NULL COMMENT '推送 Token（iOS 为 ExponentPushToken[xxx]，Android 为阿里云 DeviceId）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_type_platform_tenant` (`user_id`,`user_type`,`platform`,`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='App 推送 Token';

-- 若表已存在且无 platform 列，执行：ALTER TABLE system_push_token ADD COLUMN platform varchar(16) NOT NULL DEFAULT 'ios' COMMENT '平台' AFTER user_type;
-- 并更新唯一键：ALTER TABLE system_push_token DROP INDEX uk_user_type_tenant; ALTER TABLE system_push_token ADD UNIQUE KEY uk_user_type_platform_tenant (user_id, user_type, platform, tenant_id);
