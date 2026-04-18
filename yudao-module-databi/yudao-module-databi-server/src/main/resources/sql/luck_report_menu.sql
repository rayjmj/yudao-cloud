-- =============================================
-- LuckReport 报表引擎 — 菜单权限 SQL
-- 挂载在已有的「数据中心 > 报表开发」目录下
-- 执行前提：databi_menu.sql 已执行（数据中心根目录和报表开发子目录已存在）
-- =============================================

-- 获取已有父节点 ID
SET @databi_root_id = (
    SELECT id FROM system_menu
    WHERE path = '/databi' AND type = 1 AND deleted = b'0'
    LIMIT 1
);

SET @develop_dir_id = (
    SELECT id FROM system_menu
    WHERE path = 'develop' AND parent_id = @databi_root_id AND deleted = b'0'
    LIMIT 1
);

-- =============================================
-- 1. 可见菜单：报表管理（sort=120，接替被移除的图表管理位置）
-- =============================================
INSERT INTO system_menu
    (name, permission, type, sort, parent_id, path, icon, component, component_name,
     status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
    ('报表管理', '', 2, 120, @develop_dir_id, 'lreport', 'ep:document',
     'databi/lreport/index', 'LuckReport',
     0, b'1', b'1', b'0', '1', NOW(), '1', NOW(), b'0');
SET @lreport_menu_id = LAST_INSERT_ID();

-- =============================================
-- 2. 按钮权限
-- =============================================
-- 查询
INSERT INTO system_menu
    (name, permission, type, sort, parent_id, path, icon, component, component_name,
     status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
    ('查询', 'databi:lreport:query', 3, 1, @lreport_menu_id, '', '', '', '',
     0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 设计（打开报表设计器）
INSERT INTO system_menu
    (name, permission, type, sort, parent_id, path, icon, component, component_name,
     status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
    ('设计', 'databi:lreport:design', 3, 2, @lreport_menu_id, '', '', '', '',
     0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- 删除
INSERT INTO system_menu
    (name, permission, type, sort, parent_id, path, icon, component, component_name,
     status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
    ('删除', 'databi:lreport:delete', 3, 3, @lreport_menu_id, '', '', '', '',
     0, b'1', b'0', b'0', '1', NOW(), '1', NOW(), b'0');

-- =============================================
-- 3. 设计器/预览为全屏页面，只在 remaining.ts 中定义，不放入数据库
-- 原因：数据库动态路由会作为 Layout 子路由加载，导致全屏页面出现侧边栏和导航栏
-- remaining.ts 中已定义 LuckReportDesigner 和 LuckReportPreview 为顶层独立路由
-- =============================================

-- =============================================
-- 4. 分配给超级管理员（role_id = 1）
-- =============================================
INSERT INTO system_role_menu
    (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND (
    m.component_name LIKE 'LuckReport%'
    OR m.permission LIKE 'databi:lreport:%'
  )
  AND NOT EXISTS (
    SELECT 1 FROM system_role_menu rm
    WHERE rm.role_id = 1 AND rm.menu_id = m.id AND rm.deleted = b'0'
  );


-- =============================================
-- 回滚脚本（如需撤销，执行以下 DELETE 语句）
-- =============================================
-- DELETE FROM system_role_menu
-- WHERE menu_id IN (
--     SELECT id FROM system_menu
--     WHERE component_name LIKE 'LuckReport%'
--        OR permission LIKE 'databi:lreport:%'
-- );
-- DELETE FROM system_menu
-- WHERE component_name LIKE 'LuckReport%'
--    OR permission LIKE 'databi:lreport:%';
