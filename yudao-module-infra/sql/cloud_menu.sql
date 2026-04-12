-- 云盘模块菜单和权限配置 SQL
-- 企业云盘作为一级菜单，与基础设施平级

-- ----------------------------
-- 企业云盘菜单（一级菜单，parent_id=0）
-- ----------------------------

-- 一级菜单：企业云盘（与基础设施平级）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('企业云盘', '', 1, 3, 0, '/cloud', 'ep:folder', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- 获取刚插入的菜单ID
SET @cloud_menu_id = LAST_INSERT_ID();

-- 二级菜单：我的云盘
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('我的云盘', 'infra:cloud:my', 2, 1, @cloud_menu_id, 'my', 'ep:user', 'infra/cloud/my/index', 'CloudMy', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：部门云盘
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('部门云盘', 'infra:cloud:dept', 2, 2, @cloud_menu_id, 'dept', 'ep:office-building', 'infra/cloud/dept/index', 'CloudDept', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：企业空间（改名避免与一级菜单混淆）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('企业空间', 'infra:cloud:enterprise', 2, 3, @cloud_menu_id, 'enterprise', 'ep:home-filled', 'infra/cloud/enterprise/index', 'CloudEnterprise', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：传输列表（CloudTransferRecordController 使用 infra:cloud:file:query）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('传输列表', 'infra:cloud:transfer', 2, 4, @cloud_menu_id, 'transfer', 'ep:sort', 'infra/cloud/transfer/index', 'CloudTransfer', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：我的分享
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('我的分享', 'infra:cloud:share', 2, 5, @cloud_menu_id, 'share', 'ep:share', 'infra/cloud/share/index', 'CloudShareManage', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- 二级菜单：回收站
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) 
VALUES ('回收站', 'infra:cloud:recycle', 2, 6, @cloud_menu_id, 'recycle', 'ep:delete', 'infra/cloud/recycle/index', 'CloudRecycle', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 我的云盘
-- ----------------------------

-- 获取"我的云盘"菜单ID
SET @my_menu_id = (SELECT id FROM system_menu WHERE name = '我的云盘' AND parent_id = @cloud_menu_id);

-- 我的云盘权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('文件夹查询', 'infra:cloud:folder:query', 3, 1, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件夹创建', 'infra:cloud:folder:create', 3, 2, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件夹更新', 'infra:cloud:folder:update', 3, 3, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件夹删除', 'infra:cloud:folder:delete', 3, 4, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件查询', 'infra:cloud:file:query', 3, 5, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件上传', 'infra:cloud:file:create', 3, 6, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件更新', 'infra:cloud:file:update', 3, 7, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('文件删除', 'infra:cloud:file:delete', 3, 8, @my_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');
-- 说明：文件下载走代理接口，后端使用 infra:cloud:file:query，不单独建 file:download

-- ----------------------------
-- 云盘权限按钮 - 部门云盘
-- ----------------------------

-- 获取"部门云盘"菜单ID
SET @dept_menu_id = (SELECT id FROM system_menu WHERE name = '部门云盘' AND parent_id = @cloud_menu_id);

-- 部门云盘权限按钮（部门
成员默认有查看和下载权限，上传/编辑/删除需单独配置）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('部门文件查询', 'infra:cloud:dept:query', 3, 1, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件上传', 'infra:cloud:dept:create', 3, 2, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件更新', 'infra:cloud:dept:update', 3, 3, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件删除', 'infra:cloud:dept:delete', 3, 4, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('部门文件下载', 'infra:cloud:dept:download', 3, 5, @dept_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');
-- ----------------------------
-- 云盘权限按钮 - 我的分享
-- ----------------------------

-- 获取"我的分享"菜单ID
SET @share_menu_id = (SELECT id FROM system_menu WHERE name = '我的分享' AND parent_id = @cloud_menu_id);

-- 分享权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('分享查询', 'infra:cloud:share:query', 3, 1, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('分享创建', 'infra:cloud:share:create', 3, 2, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('分享更新', 'infra:cloud:share:update', 3, 3, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('分享删除', 'infra:cloud:share:delete', 3, 4, @share_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 回收站
-- ----------------------------

-- 获取"回收站"菜单ID
SET @recycle_menu_id = (SELECT id FROM system_menu WHERE name = '回收站' AND parent_id = @cloud_menu_id);

-- 回收站权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('回收站查询', 'infra:cloud:recycle:query', 3, 1, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('回收站恢复', 'infra:cloud:recycle:restore', 3, 2, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('回收站删除', 'infra:cloud:recycle:delete', 3, 3, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('清空回收站', 'infra:cloud:recycle:clear', 3, 4, @recycle_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 企业空间
-- ----------------------------

-- 获取"企业空间"菜单ID
SET @enterprise_menu_id = (SELECT id FROM system_menu WHERE name = '企业空间' AND parent_id = @cloud_menu_id);

-- 企业空间权限按钮
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('企业文件查询', 'infra:cloud:enterprise:query', 3, 1, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件上传', 'infra:cloud:enterprise:create', 3, 2, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件更新', 'infra:cloud:enterprise:update', 3, 3, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件删除', 'infra:cloud:enterprise:delete', 3, 4, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('企业文件下载', 'infra:cloud:enterprise:download', 3, 5, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限查询', 'infra:cloud:permission:query', 3, 6, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限创建', 'infra:cloud:permission:create', 3, 7, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限更新', 'infra:cloud:permission:update', 3, 8, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('权限删除', 'infra:cloud:permission:delete', 3, 9, @enterprise_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');

-- ----------------------------
-- 云盘权限按钮 - 传输列表（与 CloudTransferRecordController 一致，均为 infra:cloud:file:query）
-- ----------------------------

SET @transfer_menu_id = (SELECT id FROM system_menu WHERE name = '传输列表' AND parent_id = @cloud_menu_id);

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('传输记录查询', 'infra:cloud:file:query', 3, 1, @transfer_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0'),
('传输记录删除', 'infra:cloud:file:query', 3, 2, @transfer_menu_id, '', '', '', '', 0, b'1', b'1', b'0', 'admin', NOW(), 'admin', NOW(), b'0');
-- 说明：创建记录、分页、清空等接口同样使用 file:query；前端可按需绑定同一权限或拆分为下述「增量」中的独立行

-- ----------------------------
-- 增量：按页面 component 补齐与 Cloud*Controller @PreAuthorize 一致的按钮
-- 可重复执行；同一父菜单下已存在相同「名称 + 权限标识」则跳过（适用于旧库、或仅手工加过部分按钮的环境）
-- 与前端 v-hasPermi 使用同一套标识（infra:cloud:file:* / folder:* / share:create / permission:*）
-- ----------------------------

INSERT INTO system_menu (
  name, permission, type, sort, parent_id, path, icon, component, component_name,
  status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT
  v.name,
  v.permission,
  3,
  v.sort_order,
  m.id,
  '',
  '',
  '',
  '',
  0,
  b'1',
  b'1',
  b'1',
  'admin',
  NOW(),
  'admin',
  NOW(),
  b'0'
FROM system_menu m
CROSS JOIN (
  SELECT '文件上传' AS name, 'infra:cloud:file:create' AS permission, 1 AS sort_order
  UNION ALL SELECT '新建文件夹', 'infra:cloud:folder:create', 2
  UNION ALL SELECT '文件查询', 'infra:cloud:file:query', 3
  UNION ALL SELECT '文件修改', 'infra:cloud:file:update', 4
  UNION ALL SELECT '文件删除', 'infra:cloud:file:delete', 5
  UNION ALL SELECT '文件夹查询', 'infra:cloud:folder:query', 6
  UNION ALL SELECT '文件夹修改', 'infra:cloud:folder:update', 7
  UNION ALL SELECT '文件夹删除', 'infra:cloud:folder:delete', 8
  UNION ALL SELECT '分享创建', 'infra:cloud:share:create', 9
  UNION ALL SELECT '权限查询', 'infra:cloud:permission:query', 10
  UNION ALL SELECT '权限创建', 'infra:cloud:permission:create', 11
  UNION ALL SELECT '权限修改', 'infra:cloud:permission:update', 12
  UNION ALL SELECT '权限删除', 'infra:cloud:permission:delete', 13
) v
WHERE m.deleted = b'0'
  AND m.component IN (
    'infra/cloud/my/index',
    'infra/cloud/enterprise/index',
    'infra/cloud/dept/index'
  )
  AND NOT EXISTS (
    SELECT 1
    FROM system_menu x
    WHERE x.deleted = b'0'
      AND x.parent_id = m.id
      AND x.permission = v.permission
      AND x.name = v.name
  );

-- ----------------------------
-- 增量：传输列表 / 我的分享 / 回收站 页面按钮（与 CloudTransferRecordController、CloudShareController、CloudRecycleController 一致）
-- 可重复执行；同一父菜单下已存在相同「名称 + 权限标识」则跳过
-- ----------------------------

INSERT INTO system_menu (
  name, permission, type, sort, parent_id, path, icon, component, component_name,
  status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted
)
SELECT
  v.name,
  v.permission,
  3,
  v.sort_order,
  m.id,
  '',
  '',
  '',
  '',
  0,
  b'1',
  b'1',
  b'1',
  'admin',
  NOW(),
  'admin',
  NOW(),
  b'0'
FROM system_menu m
CROSS JOIN (
  SELECT '传输记录查询' AS name, 'infra:cloud:file:query' AS permission, 1 AS sort_order, 'infra/cloud/transfer/index' AS comp
  UNION ALL SELECT '传输记录删除', 'infra:cloud:file:query', 2, 'infra/cloud/transfer/index'
  UNION ALL SELECT '分享查询', 'infra:cloud:share:query', 1, 'infra/cloud/share/index'
  UNION ALL SELECT '分享创建', 'infra:cloud:share:create', 2, 'infra/cloud/share/index'
  UNION ALL SELECT '分享更新', 'infra:cloud:share:update', 3, 'infra/cloud/share/index'
  UNION ALL SELECT '分享删除', 'infra:cloud:share:delete', 4, 'infra/cloud/share/index'
  UNION ALL SELECT '回收站查询', 'infra:cloud:recycle:query', 1, 'infra/cloud/recycle/index'
  UNION ALL SELECT '回收站恢复', 'infra:cloud:recycle:restore', 2, 'infra/cloud/recycle/index'
  UNION ALL SELECT '回收站删除', 'infra:cloud:recycle:delete', 3, 'infra/cloud/recycle/index'
  UNION ALL SELECT '清空回收站', 'infra:cloud:recycle:clear', 4, 'infra/cloud/recycle/index'
) v
WHERE m.deleted = b'0'
  AND m.component = v.comp
  AND NOT EXISTS (
    SELECT 1
    FROM system_menu x
    WHERE x.deleted = b'0'
      AND x.parent_id = m.id
      AND x.permission = v.permission
      AND x.name = v.name
  );

-- 可选：将上述增量涉及的按钮授权给角色（按需取消注释并修改 role_id / tenant_id）
-- SET @role_id := 1;
-- INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
-- SELECT @role_id, m.id, '1', NOW(), '1', NOW(), b'0', 0
-- FROM system_menu m
-- WHERE m.deleted = b'0'
--   AND m.type = 3
--   AND m.permission IN (
--     'infra:cloud:file:create', 'infra:cloud:file:query', 'infra:cloud:file:update', 'infra:cloud:file:delete',
--     'infra:cloud:folder:create', 'infra:cloud:folder:query', 'infra:cloud:folder:update', 'infra:cloud:folder:delete',
--     'infra:cloud:share:create',
--     'infra:cloud:permission:query', 'infra:cloud:permission:create', 'infra:cloud:permission:update', 'infra:cloud:permission:delete'
--   )
--   AND NOT EXISTS (
--     SELECT 1 FROM system_role_menu rm
--     WHERE rm.deleted = b'0' AND rm.role_id = @role_id AND rm.menu_id = m.id
--   );
