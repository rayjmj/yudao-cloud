-- DataEase OIDC 客户端：Yudao 当 IdP 时，DataEase 作为 OIDC RP 使用
-- 执行前请根据实际 DataEase 回调地址修改 redirect_uris
-- Client Secret 请妥善保管，配置到 DataEase 认证设置 -> OIDC

INSERT INTO `system_oauth2_client` (
  `id`, `client_id`, `secret`, `name`, `logo`, `description`, `status`,
  `access_token_validity_seconds`, `refresh_token_validity_seconds`,
  `redirect_uris`, `authorized_grant_types`, `scopes`, `auto_approve_scopes`,
  `authorities`, `resource_ids`, `additional_information`, `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
  43, 'dataease', 'dataease-oidc-secret',
  'DataEase', '', 'DataEase OIDC 客户端，用于 Yudao 当 IdP 时无感登录',
  0,
  7200, 604800,
  '["http://localhost:8100/oidc/callback","http://localhost:9080/oidc/callback"]',
  '["authorization_code","refresh_token"]',
  '["openid","profile","user_info"]',
  '["openid","profile","user_info"]',
  '[]', '[]', '{}',
  '1', NOW(), '1', NOW(), b'0'
);
