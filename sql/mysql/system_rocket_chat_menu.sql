-- =============================================
-- Rocket.Chat IM 集成 - 菜单权限初始化
-- 执行前提：已执行 system_rocket_chat_user.sql
-- =============================================

-- -------------------------------------------
-- 1. 顶层目录：即时通讯（type=1 目录）
-- -------------------------------------------
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '即时通讯', '', 1, 22, 0,
    '/im', 'ep:chat-dot-round', NULL, NULL,
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
);
SET @im_dir_id = LAST_INSERT_ID();

-- -------------------------------------------
-- 2. 菜单页：IM 聊天（type=2 菜单）
-- -------------------------------------------
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    'IM 聊天', 'system:rocket-chat:im', 2, 0, @im_dir_id,
    'index', 'ep:chat-line-round', 'im/index', 'Im',
    0, b'1', b'0', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
);
SET @im_menu_id = LAST_INSERT_ID();

-- -------------------------------------------
-- 3. 按钮权限（type=3 按钮）
-- -------------------------------------------
-- 3.1 获取 RC Token（进入 IM 页时自动调用）
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    '获取 IM Token', 'system:rocket-chat:token', 3, 0, @im_menu_id,
    '', '#', '', NULL,
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
);

-- 3.2 代理请求 RC API（会话列表、历史消息、发送消息等）
INSERT INTO `system_menu` (
    `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
    'IM 消息代理', 'system:rocket-chat:proxy', 3, 1, @im_menu_id,
    '', '#', '', NULL,
    0, b'1', b'1', b'1',
    'admin', NOW(), 'admin', NOW(), b'0'
);

-- -------------------------------------------
-- 4. 分配给超级管理员角色（role_id=1）
--    如需分配给其他角色，请追加 INSERT 或在管理后台操作
-- -------------------------------------------
INSERT INTO `system_role_menu` (`role_id`, `menu_id`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
    (1, @im_dir_id,  'admin', NOW(), 'admin', NOW(), b'0', 1),
    (1, @im_menu_id, 'admin', NOW(), 'admin', NOW(), b'0', 1),
    (1, (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:rocket-chat:token' AND `deleted` = b'0' LIMIT 1), 'admin', NOW(), 'admin', NOW(), b'0', 1),
    (1, (SELECT `id` FROM `system_menu` WHERE `permission` = 'system:rocket-chat:proxy' AND `deleted` = b'0' LIMIT 1), 'admin', NOW(), 'admin', NOW(), b'0', 1);

-- =============================================
-- 执行完毕后效果：
-- 侧栏出现「即时通讯 → IM 聊天」菜单（仅超级管理员可见）
-- 其他角色需要在【系统管理 → 角色管理 → 菜单权限】中勾选
-- =============================================
