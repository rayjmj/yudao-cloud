-- =====================================================================================
-- AiQuotient 智能问数模块 — 菜单权限 SQL
-- 适用数据库：MySQL 5.7+
-- 执行前提：system_menu 表中已存在 'AI 大模型'(id=2758) 和 '控制台'(id=2760) 目录
-- ID 范围：5043 ~ 5124（AI 模块已用到 5042，跳过被占用的 5099）
-- =====================================================================================

-- =============================================
-- 一、AI 应用层菜单（parent_id = 2758，与 AI 对话/AI 绘画同级）
-- =============================================

-- 1.1 智能问数 — 工作台首页（主入口）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5043, 'AI 智能问数', '', 2, 4, 2758,
    'quotient', 'ep:data-analysis', 'aiquotient/chat/index', 'AqWorkspace',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 1.2 智能问答聊天（隐藏子页面，从工作台进入）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5044, '智能问答', '', 2, 5, 2758,
    'quotient/chat', 'ep:chat-dot-round', 'aiquotient/chat/index', 'AqChat',
    0, b'0', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 二、控制台子菜单（parent_id = 2760，与 API 密钥/模型配置同级）
-- =============================================

-- 2.1 智能问数目录（在控制台下新建一个子目录）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5045, '智能问数管理', '', 1, 50, 2760,
    'quotient', 'ep:data-analysis', '', '',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 三、数据源管理（parent_id = 5045）
-- =============================================

-- 3.1 数据源管理页面
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5046, '数据源管理', '', 2, 1, 5045,
    'datasource', 'ep:coin', 'aiquotient/datasource/index', 'AqDatasource',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 3.2 数据源按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5047, '数据源查询', 'ai:aq-datasource:query', 3, 1, 5046, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5048, '数据源新增', 'ai:aq-datasource:create', 3, 2, 5046, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5049, '数据源修改', 'ai:aq-datasource:update', 3, 3, 5046, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5050, '数据源删除', 'ai:aq-datasource:delete', 3, 4, 5046, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5051, '数据源测试连接', 'ai:aq-datasource:test', 3, 5, 5046, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5052, '数据源同步', 'ai:aq-datasource:sync', 3, 6, 5046, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 3.3 表结构管理（隐藏子页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5053, '表结构管理', 'ai:aq-schema:query', 2, 2, 5045,
    'datasource/schema', '', 'aiquotient/datasource/index', 'AqSchemaManager',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 3.4 表结构按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5054, '表结构修改', 'ai:aq-schema:update', 3, 1, 5053, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5055, '字段启禁用', 'ai:aq-schema:toggle-field', 3, 2, 5053, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 3.5 表关系管理（隐藏子页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5056, '表关系管理', 'ai:aq-relation:query', 2, 3, 5045,
    'datasource/relation', '', 'aiquotient/datasource/index', 'AqTableRelation',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 3.6 表关系按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5057, '表关系新增', 'ai:aq-relation:create', 3, 1, 5056, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5058, '表关系删除', 'ai:aq-relation:delete', 3, 2, 5056, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 四、业务术语管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5059, '业务术语', '', 2, 10, 5045,
    'terminology', 'ep:collection', 'aiquotient/terminology/index', 'AqTerminology',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5060, '术语查询', 'ai:aq-terminology:query', 3, 1, 5059, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5061, '术语新增', 'ai:aq-terminology:create', 3, 2, 5059, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5062, '术语修改', 'ai:aq-terminology:update', 3, 3, 5059, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5063, '术语删除', 'ai:aq-terminology:delete', 3, 4, 5059, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5064, '术语导入', 'ai:aq-terminology:import', 3, 5, 5059, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 五、训练样例管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5065, '训练样例', '', 2, 11, 5045,
    'training', 'ep:reading', 'aiquotient/training/index', 'AqTraining',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5066, '样例查询', 'ai:aq-training:query', 3, 1, 5065, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5067, '样例新增', 'ai:aq-training:create', 3, 2, 5065, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5068, '样例修改', 'ai:aq-training:update', 3, 3, 5065, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5069, '样例删除', 'ai:aq-training:delete', 3, 4, 5065, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5070, '样例导入', 'ai:aq-training:import', 3, 5, 5065, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 六、自定义提示词管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5071, '自定义提示词', '', 2, 12, 5045,
    'prompt', 'ep:edit', 'aiquotient/customPrompt/index', 'AqPrompt',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5072, '提示词查询', 'ai:aq-prompt:query', 3, 1, 5071, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5073, '提示词新增', 'ai:aq-prompt:create', 3, 2, 5071, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5074, '提示词修改', 'ai:aq-prompt:update', 3, 3, 5071, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5075, '提示词删除', 'ai:aq-prompt:delete', 3, 4, 5071, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 七、数据权限管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5076, '数据权限', '', 2, 20, 5045,
    'permission', 'ep:lock', 'aiquotient/permission/index', 'AqPermission',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5077, '权限查询', 'ai:aq-permission:query', 3, 1, 5076, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5078, '权限新增', 'ai:aq-permission:create', 3, 2, 5076, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5079, '权限修改', 'ai:aq-permission:update', 3, 3, 5076, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5080, '权限删除', 'ai:aq-permission:delete', 3, 4, 5076, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 八、聊天管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5081, '问答管理', '', 2, 30, 5045,
    'chat-manager', 'ep:chat-line-round', 'aiquotient/chatRecord/index', 'AqChatManager',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5082, '会话查询', 'ai:aq-chat:query', 3, 1, 5081, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5083, '会话删除', 'ai:aq-chat:delete', 3, 2, 5081, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5084, '记录查询', 'ai:aq-chat-record:query', 3, 3, 5081, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5085, '记录删除', 'ai:aq-chat-record:delete', 3, 4, 5081, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 九、仪表板管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5086, '仪表板', '', 2, 40, 5045,
    'dashboard', 'ep:data-board', 'aiquotient/dashboard/index', 'AqDashboard',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5087, '仪表板查询', 'ai:aq-dashboard:query', 3, 1, 5086, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5088, '仪表板新增', 'ai:aq-dashboard:create', 3, 2, 5086, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5089, '仪表板修改', 'ai:aq-dashboard:update', 3, 3, 5086, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5090, '仪表板删除', 'ai:aq-dashboard:delete', 3, 4, 5086, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 仪表板编辑器（隐藏子页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5091, '仪表板编辑器', 'ai:aq-dashboard:update', 2, 41, 5045,
    'dashboard/editor', '', 'aiquotient/dashboard/design/index', 'AqDashboardEditor',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 仪表板预览（隐藏子页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5092, '仪表板预览', 'ai:aq-dashboard:query', 2, 42, 5045,
    'dashboard/preview', '', 'aiquotient/dashboard/index', 'AqDashboardPreview',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十、嵌入式助手管理（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5093, '嵌入式助手', '', 2, 50, 5045,
    'embedded', 'ep:promotion', 'aiquotient/embedded/index', 'AqEmbedded',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5094, '助手查询', 'ai:aq-embedded:query', 3, 1, 5093, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5095, '助手新增', 'ai:aq-embedded:create', 3, 2, 5093, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5096, '助手修改', 'ai:aq-embedded:update', 3, 3, 5093, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5097, '助手删除', 'ai:aq-embedded:delete', 3, 4, 5093, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 嵌入式助手预览（隐藏子页面）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5098, '助手预览', 'ai:aq-embedded:query', 2, 51, 5045,
    'embedded/test', '', 'aiquotient/embedded/index', 'AqEmbeddedTest',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 嵌入式聊天页（独立全屏页面，不在菜单显示）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5124, '嵌入式聊天', '', 2, 52, 5045,
    'embedded/assistant', '', 'aiquotient/embedded/widget/index', 'AqEmbeddedAssistant',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十一、系统设置（parent_id = 5045）
-- =============================================

-- 11.1 参数配置
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5100, '参数配置', '', 2, 60, 5045,
    'setting/parameter', 'ep:setting', 'aiquotient/setting/index', 'AqParameter',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 参数配置按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5101, '参数查询', 'ai:aq-setting:query', 3, 1, 5100, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5102, '参数修改', 'ai:aq-setting:update', 3, 2, 5100, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 11.2 变量管理
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5103, '变量管理', '', 2, 61, 5045,
    'setting/variable', 'ep:connection', 'aiquotient/variable/index', 'AqVariable',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 变量管理按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5104, '变量查询', 'ai:aq-variable:query', 3, 1, 5103, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5105, '变量新增', 'ai:aq-variable:create', 3, 2, 5103, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5106, '变量修改', 'ai:aq-variable:update', 3, 3, 5103, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5107, '变量删除', 'ai:aq-variable:delete', 3, 4, 5103, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 11.3 外观设置
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5108, '外观设置', '', 2, 62, 5045,
    'setting/appearance', 'ep:brush', 'aiquotient/appearance/index', 'AqAppearance',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 外观设置按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5109, '外观查询', 'ai:aq-appearance:query', 3, 1, 5108, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5110, '外观修改', 'ai:aq-appearance:update', 3, 2, 5108, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');

-- 11.4 关于/平台信息
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5111, '关于', '', 2, 63, 5045,
    'setting/about', 'ep:info-filled', 'aiquotient/about/index', 'AqAbout',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十二、审计日志（parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5112, '审计日志', '', 2, 70, 5045,
    'audit', 'ep:document', 'aiquotient/auditLog/index', 'AqAudit',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 审计日志按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5113, '日志查询', 'ai:aq-audit:query', 3, 1, 5112, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5114, '日志导出', 'ai:aq-audit:export', 3, 2, 5112, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十三、Excel/CSV 上传（隐藏子页面，parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5115, 'Excel导入', 'ai:aq-datasource:create', 2, 4, 5045,
    'datasource/excel-upload', '', 'aiquotient/datasource/index', 'AqExcelUpload',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十四、聊天预览（隐藏子页面，parent_id = 5045）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5116, '聊天预览', 'ai:aq-chat:query', 2, 6, 5045,
    'chat/preview', '', 'aiquotient/chat/index', 'AqChatPreview',
    0, b'0', b'0', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十五、虚拟视图管理（parent_id = 5045）
-- =============================================

-- 15.1 虚拟视图管理页面
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5117, '虚拟视图', '', 2, 5, 5045,
    'view', 'ep:view', 'aiquotient/view/index', 'AqView',
    0, b'1', b'1', b'1', NULL,
    '1', NOW(), '1', NOW(), b'0');

-- 15.2 虚拟视图按钮权限
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5118, '视图查询', 'ai:aq-view:query', 3, 1, 5117, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5119, '视图新增', 'ai:aq-view:create', 3, 2, 5117, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5120, '视图修改', 'ai:aq-view:update', 3, 3, 5117, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5121, '视图删除', 'ai:aq-view:delete', 3, 4, 5117, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十六、聊天记录增强按钮（parent_id = 5081，问答管理下）
-- =============================================

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    (5122, '记录反馈', 'ai:aq-chat-record:feedback', 3, 5, 5081, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0'),
    (5123, '记录导出', 'ai:aq-chat-record:export', 3, 6, 5081, '', '', '', '', 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), b'0');


-- =============================================
-- 十七、将全部新菜单分配给超级管理员角色（role_id = 1）
-- =============================================

-- 批量将 AiQuotient 所有菜单（5043~5123）分配给超管
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu
WHERE id BETWEEN 5043 AND 5124
  AND deleted = b'0';


-- =============================================
-- 附录：菜单树结构总览
-- =============================================
-- AI 大模型 (2758)                              ← 已存在
--   ├── AI 对话 (2759)                           ← 已存在
--   ├── AI 绘画 (2783)                           ← 已存在
--   ├── AI 知识库 (5042)                        ← 已存在
--   ├── ★ AI 智能问数 (5043) [type=2, 工作台首页]  ← 新增
--   ├── ★ 智能问答 (5044) [type=2, hidden]        ← 新增（聊天页）
--   │
--   ├── 控制台 (2760)                             ← 已存在
--   │   ├── API 密钥 (2761)                       ← 已存在
--   │   ├── 模型配置 (2767)                       ← 已存在
--   │   ├── ...
--   │   └── ★ 智能问数管理 (5045) [type=1, 目录]  ← 新增
--   │       ├── 数据源管理 (5046)                  ← 新增
--   │       │   ├── [查询] (5047)
--   │       │   ├── [新增] (5048)
--   │       │   ├── [修改] (5049)
--   │       │   ├── [删除] (5050)
--   │       │   ├── [测试连接] (5051)
--   │       │   └── [同步] (5052)
--   │       │
--   │       ├── 表结构管理 (5053) [hidden]
--   │       │   ├── [修改] (5054)
--   │       │   └── [字段启禁用] (5055)
--   │       │
--   │       ├── 表关系管理 (5056) [hidden]
--   │       │   ├── [新增] (5057)
--   │       │   └── [删除] (5058)
--   │       │
--   │       ├── 业务术语 (5059)
--   │       │   ├── [查询] (5060)
--   │       │   ├── [新增] (5061)
--   │       │   ├── [修改] (5062)
--   │       │   ├── [删除] (5063)
--   │       │   └── [导入] (5064)
--   │       │
--   │       ├── 训练样例 (5065)
--   │       │   ├── [查询] (5066)
--   │       │   ├── [新增] (5067)
--   │       │   ├── [修改] (5068)
--   │       │   ├── [删除] (5069)
--   │       │   └── [导入] (5070)
--   │       │
--   │       ├── 自定义提示词 (5071)
--   │       │   ├── [查询] (5072)
--   │       │   ├── [新增] (5073)
--   │       │   ├── [修改] (5074)
--   │       │   └── [删除] (5075)
--   │       │
--   │       ├── 数据权限 (5076)
--   │       │   ├── [查询] (5077)
--   │       │   ├── [新增] (5078)
--   │       │   ├── [修改] (5079)
--   │       │   └── [删除] (5080)
--   │       │
--   │       ├── 问答管理 (5081)
--   │       │   ├── [会话查询] (5082)
--   │       │   ├── [会话删除] (5083)
--   │       │   ├── [记录查询] (5084)
--   │       │   ├── [记录删除] (5085)
--   │       │   ├── [记录反馈] (5122)
--   │       │   └── [记录导出] (5123)
--   │       │
--   │       ├── 仪表板 (5086)
--   │       │   ├── [查询] (5087)
--   │       │   ├── [新增] (5088)
--   │       │   ├── [修改] (5089)
--   │       │   └── [删除] (5090)
--   │       │
--   │       ├── 仪表板编辑器 (5091) [hidden]
--   │       ├── 仪表板预览 (5092) [hidden]
--   │       │
--   │       ├── 嵌入式助手 (5093)
--   │       │   ├── [查询] (5094)
--   │       │   ├── [新增] (5095)
--   │       │   ├── [修改] (5096)
--   │       │   └── [删除] (5097)
--   │       │
--   │       ├── 助手预览 (5098) [hidden]
--   │       ├── 嵌入式聊天 (5099) [hidden]
--   │       │
--   │       ├── 参数配置 (5100)
--   │       │   ├── [查询] (5101)
--   │       │   └── [修改] (5102)
--   │       │
--   │       ├── 变量管理 (5103)
--   │       │   ├── [查询] (5104)
--   │       │   ├── [新增] (5105)
--   │       │   ├── [修改] (5106)
--   │       │   └── [删除] (5107)
--   │       │
--   │       ├── 外观设置 (5108)
--   │       │   ├── [查询] (5109)
--   │       │   └── [修改] (5110)
--   │       │
--   │       ├── 关于 (5111)
--   │       │
--   │       ├── 审计日志 (5112)
--   │       │   ├── [查询] (5113)
--   │       │   └── [导出] (5114)
--   │       │
--   │       ├── Excel导入 (5115) [hidden]
--   │       ├── 聊天预览 (5116) [hidden]
--   │       │
--   │       └── 虚拟视图 (5117)
--   │           ├── [查询] (5118)
--   │           ├── [新增] (5119)
--   │           ├── [修改] (5120)
--   │           └── [删除] (5121)
--
-- =============================================
-- 权限标识汇总（后端 @PreAuthorize 使用）
-- =============================================
-- ai:aq-datasource:query / create / update / delete / test / sync
-- ai:aq-schema:query / update / toggle-field
-- ai:aq-relation:query / create / delete
-- ai:aq-terminology:query / create / update / delete / import
-- ai:aq-training:query / create / update / delete / import
-- ai:aq-prompt:query / create / update / delete
-- ai:aq-permission:query / create / update / delete
-- ai:aq-chat:query / delete
-- ai:aq-chat-record:query / delete / feedback / export
-- ai:aq-dashboard:query / create / update / delete
-- ai:aq-embedded:query / create / update / delete
-- ai:aq-setting:query / update
-- ai:aq-variable:query / create / update / delete
-- ai:aq-view:query / create / update / delete
-- ai:aq-appearance:query / update
-- ai:aq-audit:query / export


-- =============================================
-- 附录2：升级修复 SQL（若数据库已执行过旧版 INSERT，执行此 UPDATE 修复组件路径）
-- =============================================
-- UPDATE system_menu SET component = 'aiquotient/chatRecord/index' WHERE id = 5081 AND deleted = b'0';
-- UPDATE system_menu SET component = 'aiquotient/appearance/index' WHERE id = 5108 AND deleted = b'0';
-- UPDATE system_menu SET component = 'aiquotient/about/index'      WHERE id = 5111 AND deleted = b'0';
-- UPDATE system_menu SET component = 'aiquotient/auditLog/index'   WHERE id = 5112 AND deleted = b'0';

