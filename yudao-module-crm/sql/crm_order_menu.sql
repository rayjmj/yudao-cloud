-- =============================================
-- CRM 订单管理模块菜单 SQL
-- 执行前请确认CRM系统的父菜单ID，默认假设为 2200
-- 请根据实际情况修改 parent_id
-- =============================================

-- 变量设置（请根据实际CRM系统菜单ID修改）
-- 可以通过 SELECT * FROM system_menu WHERE name = 'CRM 系统' 查询父菜单ID

-- 1. 订单管理 - 二级目录菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单管理', '', 1, 10, 2200, 'order', 'ep:document', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 获取订单管理目录的ID (假设自增ID为 2210)
SET @order_menu_id = LAST_INSERT_ID();

-- 2. 订单列表 - 三级菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单列表', 'crm:order:query', 2, 1, @order_menu_id, 'list', '', 'crm/order/index', 'CrmOrder', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @order_list_id = LAST_INSERT_ID();

-- 订单列表按钮权限
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单查询', 'crm:order:query', 3, 1, @order_list_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单新增', 'crm:order:create', 3, 2, @order_list_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单修改', 'crm:order:update', 3, 3, @order_list_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单删除', 'crm:order:delete', 3, 4, @order_list_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单导出', 'crm:order:export', 3, 5, @order_list_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 3. 订单签收 - 三级菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('订单签收', 'crm:order-sign:query', 2, 2, @order_menu_id, 'sign', '', 'crm/order/sign/index', 'CrmOrderSign', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @sign_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('签收查询', 'crm:order-sign:query', 3, 1, @sign_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('签收新增', 'crm:order-sign:create', 3, 2, @sign_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('签收修改', 'crm:order-sign:update', 3, 3, @sign_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('签收删除', 'crm:order-sign:delete', 3, 4, @sign_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 4. Z Night订单 - 三级菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('Z Night订单', 'crm:order:query', 2, 3, @order_menu_id, 'znight', '', 'crm/order/znight/index', 'CrmZNightOrder', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 5. 退货管理 - 三级菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('退货管理', 'crm:order-return:query', 2, 4, @order_menu_id, 'return', '', 'crm/order/return/index', 'CrmOrderReturn', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @return_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('退货查询', 'crm:order-return:query', 3, 1, @return_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('退货新增', 'crm:order-return:create', 3, 2, @return_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('退货修改', 'crm:order-return:update', 3, 3, @return_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('退货删除', 'crm:order-return:delete', 3, 4, @return_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('退货审核', 'crm:order-return:audit', 3, 5, @return_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 6. 预付款管理 - 三级菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('预付款管理', 'crm:order-prepayment:query', 2, 5, @order_menu_id, 'prepayment', '', 'crm/order/prepayment/index', 'CrmOrderPrepayment', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @prepayment_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('预付款查询', 'crm:order-prepayment:query', 3, 1, @prepayment_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('预付款新增', 'crm:order-prepayment:create', 3, 2, @prepayment_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('预付款修改', 'crm:order-prepayment:update', 3, 3, @prepayment_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('预付款删除', 'crm:order-prepayment:delete', 3, 4, @prepayment_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 7. 余额流水 - 三级菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('余额流水', 'crm:balance-record:query', 2, 6, @order_menu_id, 'balance', '', 'crm/order/balance/index', 'CrmBalanceRecord', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 8. 库存管理 - 二级目录菜单
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('库存管理', '', 1, 11, 2200, 'stock', 'ep:box', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @stock_menu_id = LAST_INSERT_ID();

-- 渠道库存
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('渠道库存', 'crm:channel-stock:query', 2, 1, @stock_menu_id, 'channel', '', 'crm/order/stock/index', 'CrmChannelStock', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 渠道入库
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('渠道入库', 'crm:channel-inbound:query', 2, 2, @stock_menu_id, 'inbound', '', 'crm/order/inbound/index', 'CrmChannelInbound', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 采购出库
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('采购出库', 'crm:purchase-outbound:query', 2, 3, @stock_menu_id, 'outbound', '', 'crm/order/outbound/index', 'CrmPurchaseOutbound', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 9. 扫码记录 - 三级菜单 (放在订单管理下)
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('扫码记录', 'crm:scan-record:query', 2, 7, @order_menu_id, 'scan', '', 'crm/order/scan/index', 'CrmScanRecord', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 10. 下载中心 - 三级菜单 (放在订单管理下)
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) 
VALUES ('下载中心', 'crm:download-file:query', 2, 8, @order_menu_id, 'download', '', 'crm/order/download/index', 'CrmDownloadFile', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- =============================================
-- 执行完成后，请刷新浏览器或重新登录查看菜单
-- =============================================
