-- ----------------------------
-- 线上会议菜单 SQL
-- 在 yudao-cloud 对应库中执行
-- 依赖：meeting_room.sql 已执行（会议室二级菜单已存在）
-- 菜单结构：工作流程 > 会议室(目录) > 会议室管理 / 线上会议 / 会议室预订
-- ----------------------------

-- 获取会议室二级菜单 ID
-- 优先：path='meeting' 且父级为工作流程 /bpm（meeting_room.sql 标准结构）
-- 备选：path='meeting' 且父级为 HR系统 /hr
SET @bpm_parent_id = (SELECT COALESCE(
  (SELECT id FROM system_menu WHERE path = '/bpm' AND parent_id = 0 AND deleted = 0 LIMIT 1),
  1185
));
SET @hr_parent_id = (SELECT id FROM system_menu WHERE path = '/hr' AND parent_id = 0 AND deleted = 0 LIMIT 1);

SET @meeting_parent_id = (SELECT id FROM system_menu WHERE path = 'meeting' AND parent_id = @bpm_parent_id AND deleted = 0 ORDER BY id DESC LIMIT 1);
SET @meeting_parent_id = (SELECT COALESCE(@meeting_parent_id, (SELECT id FROM system_menu WHERE path = 'meeting' AND parent_id = @hr_parent_id AND deleted = 0 ORDER BY id DESC LIMIT 1)));

-- 线上会议（挂载到会议室二级菜单下，sort=15 位于会议室管理 10 与会议室预订 20 之间）
-- component 必须与前端 views 路径一致：views/hr/meeting/online/index.vue -> hr/meeting/online/index
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
SELECT '线上会议', 'system:meeting:query', 2, 15, @meeting_parent_id, 'online', 'ep:video-camera', 'hr/meeting/online/index', NULL, 0, b'1', b'1', b'1', 'sys.menu.onlineMeeting', '1', NOW(), '1', NOW(), 0
FROM DUAL
WHERE @meeting_parent_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM system_menu WHERE path = 'online' AND parent_id = @meeting_parent_id AND deleted = 0);

-- 线上会议 - 按钮权限（可选，按需分配角色）
SET @meeting_online_menu_id = (SELECT id FROM system_menu WHERE path = 'online' AND parent_id = @meeting_parent_id AND deleted = 0 LIMIT 1);

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, i18n_key, creator, create_time, updater, update_time, deleted)
SELECT '线上会议查询', 'system:meeting:query', 3, 1, @meeting_online_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', NULL, '1', NOW(), '1', NOW(), 0
FROM DUAL
WHERE @meeting_online_menu_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM system_menu WHERE permission = 'system:meeting:query' AND parent_id = @meeting_online_menu_id AND type = 3 AND deleted = 0);
