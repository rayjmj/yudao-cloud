-- =============================================
-- ERP 专业财务会计模块 - 菜单权限 SQL
-- 在 yudao-cloud 对应库中执行
-- 依赖：ERP 系统根目录(id=2563) 和 财务管理目录(id=2645) 已存在
-- =============================================

-- 安全获取现有菜单 ID
SET @erp_root_id = (SELECT id FROM system_menu WHERE path = '/erp' AND parent_id = 0 AND deleted = b'0' LIMIT 1);
SET @finance_parent_id = (SELECT id FROM system_menu WHERE path = 'finance' AND parent_id = @erp_root_id AND deleted = b'0' LIMIT 1);

-- ========== 一、会计科目 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('会计科目', '', 2, 20, @finance_parent_id, 'chart-of-account', 'ep:notebook', 'erp/finance/chartofaccount/index', 'ErpChartOfAccount', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @chart_of_account_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('科目查询', 'erp:chart-of-account:query', 3, 1, @chart_of_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('科目创建', 'erp:chart-of-account:create', 3, 2, @chart_of_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('科目更新', 'erp:chart-of-account:update', 3, 3, @chart_of_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('科目删除', 'erp:chart-of-account:delete', 3, 4, @chart_of_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 二、会计期间 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('会计期间', '', 2, 21, @finance_parent_id, 'fiscal-year', 'ep:calendar', 'erp/finance/fiscalyear/index', 'ErpFiscalYear', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @fiscal_year_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('期间查询', 'erp:fiscal-year:query', 3, 1, @fiscal_year_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('期间创建', 'erp:fiscal-year:create', 3, 2, @fiscal_year_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('期间更新', 'erp:fiscal-year:update', 3, 3, @fiscal_year_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('期间删除', 'erp:fiscal-year:delete', 3, 4, @fiscal_year_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 三、记账凭证 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('记账凭证', '', 2, 22, @finance_parent_id, 'journal-entry', 'ep:document', 'erp/finance/journal/index', 'ErpJournalEntry', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @journal_entry_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('凭证查询', 'erp:journal-entry:query', 3, 1, @journal_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('凭证创建', 'erp:journal-entry:create', 3, 2, @journal_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('凭证更新', 'erp:journal-entry:update', 3, 3, @journal_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('凭证删除', 'erp:journal-entry:delete', 3, 4, @journal_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('凭证审批', 'erp:journal-entry:update-status', 3, 5, @journal_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('凭证导出', 'erp:journal-entry:export', 3, 6, @journal_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 四、总账分录 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('总账分录', '', 2, 23, @finance_parent_id, 'gl-entry', 'ep:reading', 'erp/finance/glentry/index', 'ErpGlEntry', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @gl_entry_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('分录查询', 'erp:gl-entry:query', 3, 1, @gl_entry_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 五、成本中心 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('成本中心', '', 2, 24, @finance_parent_id, 'cost-center', 'ep:office-building', 'erp/finance/costcenter/index', 'ErpCostCenter', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @cost_center_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('成本中心查询', 'erp:cost-center:query', 3, 1, @cost_center_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('成本中心创建', 'erp:cost-center:create', 3, 2, @cost_center_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('成本中心更新', 'erp:cost-center:update', 3, 3, @cost_center_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('成本中心删除', 'erp:cost-center:delete', 3, 4, @cost_center_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 六、预算管理 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('预算管理', '', 2, 25, @finance_parent_id, 'budget', 'ep:coin', 'erp/finance/budget/index', 'ErpBudget', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @budget_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('预算查询', 'erp:budget:query', 3, 1, @budget_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('预算创建', 'erp:budget:create', 3, 2, @budget_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('预算更新', 'erp:budget:update', 3, 3, @budget_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('预算删除', 'erp:budget:delete', 3, 4, @budget_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('预算审批', 'erp:budget:update-status', 3, 5, @budget_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 七、期末结转 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('期末结转', '', 2, 26, @finance_parent_id, 'period-closing', 'ep:finished', 'erp/finance/closing/index', 'ErpPeriodClosing', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @period_closing_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('结转查询', 'erp:finance-report:query', 3, 1, @period_closing_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('执行结转', 'erp:finance-report:period-closing', 3, 2, @period_closing_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 八、财务报表 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('财务报表', '', 2, 27, @finance_parent_id, 'finance-report', 'ep:data-analysis', 'erp/finance/report/index', 'ErpFinanceReport', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @finance_report_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('报表查询', 'erp:finance-report:query', 3, 1, @finance_report_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 八-B、期初余额 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('期初余额', '', 2, 28, @finance_parent_id, 'opening-balance', 'ep:upload', 'erp/finance/opening/index', 'ErpOpeningBalance', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @opening_balance_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('期初余额查询', 'erp:opening-balance:query', 3, 1, @opening_balance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('期初余额导入', 'erp:opening-balance:import', 3, 2, @opening_balance_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 九、银企直连（新增一级目录，挂在 ERP 系统下） ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('银企直连', '', 1, 60, @erp_root_id, 'bank-direct', 'ep:connection', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @bank_direct_parent_id = LAST_INSERT_ID();

-- ========== 十、银行渠道 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('银行渠道', '', 2, 1, @bank_direct_parent_id, 'bank-channel', 'ep:link', 'erp/finance/bankchannel/index', 'ErpBankChannel', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @bank_channel_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('渠道查询', 'erp:bank-channel:query', 3, 1, @bank_channel_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('渠道创建', 'erp:bank-channel:create', 3, 2, @bank_channel_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('渠道更新', 'erp:bank-channel:update', 3, 3, @bank_channel_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('渠道删除', 'erp:bank-channel:delete', 3, 4, @bank_channel_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十一、银行账户 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('银行账户', '', 2, 2, @bank_direct_parent_id, 'bank-account', 'ep:bank-card', 'erp/finance/bankaccount/index', 'ErpBankAccount', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @bank_account_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('银行账户查询', 'erp:bank-account:query', 3, 1, @bank_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('银行账户创建', 'erp:bank-account:create', 3, 2, @bank_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('银行账户更新', 'erp:bank-account:update', 3, 3, @bank_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('银行账户删除', 'erp:bank-account:delete', 3, 4, @bank_account_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十二、转账指令 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('转账指令', '', 2, 3, @bank_direct_parent_id, 'bank-transfer', 'ep:sort', 'erp/finance/banktransfer/index', 'ErpBankTransfer', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @bank_transfer_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('转账查询', 'erp:bank-transfer:query', 3, 1, @bank_transfer_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('转账创建', 'erp:bank-transfer:create', 3, 2, @bank_transfer_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('转账更新', 'erp:bank-transfer:update', 3, 3, @bank_transfer_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('转账删除', 'erp:bank-transfer:delete', 3, 4, @bank_transfer_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('转账提交', 'erp:bank-transfer:submit', 3, 5, @bank_transfer_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十三、银行流水 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('银行流水', '', 2, 4, @bank_direct_parent_id, 'bank-statement', 'ep:tickets', 'erp/finance/bankstatement/index', 'ErpBankStatement', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @bank_statement_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('流水查询', 'erp:bank-statement:query', 3, 1, @bank_statement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('拉取流水', 'erp:bank-statement:fetch', 3, 2, @bank_statement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('银企对账', 'erp:bank-statement:reconcile', 3, 3, @bank_statement_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十五、财务配置（新增一级目录，挂在 ERP 系统下） ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('财务配置', '', 1, 65, @erp_root_id, 'finance-config', 'ep:setting', '', '', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @finance_config_parent_id = LAST_INSERT_ID();

-- ========== 十六、汇率管理 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('汇率管理', '', 2, 1, @finance_config_parent_id, 'currency-exchange', 'ep:money', 'erp/finance/currency/index', 'ErpCurrencyExchange', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @currency_exchange_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('汇率查询', 'erp:currency-exchange:query', 3, 1, @currency_exchange_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('汇率创建', 'erp:currency-exchange:create', 3, 2, @currency_exchange_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('汇率更新', 'erp:currency-exchange:update', 3, 3, @currency_exchange_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('汇率删除', 'erp:currency-exchange:delete', 3, 4, @currency_exchange_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十七、税率模板 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('税率模板', '', 2, 2, @finance_config_parent_id, 'tax-template', 'ep:price-tag', 'erp/finance/tax/index', 'ErpTaxTemplate', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @tax_template_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('税率查询', 'erp:tax-template:query', 3, 1, @tax_template_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('税率创建', 'erp:tax-template:create', 3, 2, @tax_template_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('税率更新', 'erp:tax-template:update', 3, 3, @tax_template_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('税率删除', 'erp:tax-template:delete', 3, 4, @tax_template_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十八、多账簿 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('多账簿', '', 2, 3, @finance_config_parent_id, 'finance-book', 'ep:collection', 'erp/finance/financebook/index', 'ErpFinanceBook', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @finance_book_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('账簿查询', 'erp:finance-book:query', 3, 1, @finance_book_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('账簿创建', 'erp:finance-book:create', 3, 2, @finance_book_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('账簿更新', 'erp:finance-book:update', 3, 3, @finance_book_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('账簿删除', 'erp:finance-book:delete', 3, 4, @finance_book_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 十九、会计维度 ==========
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('会计维度', '', 2, 4, @finance_config_parent_id, 'accounting-dimension', 'ep:grid', 'erp/finance/dimension/index', 'ErpAccountingDimension', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @accounting_dimension_menu_id = LAST_INSERT_ID();

INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
('维度查询', 'erp:accounting-dimension:query', 3, 1, @accounting_dimension_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('维度创建', 'erp:accounting-dimension:create', 3, 2, @accounting_dimension_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('维度更新', 'erp:accounting-dimension:update', 3, 3, @accounting_dimension_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0'),
('维度删除', 'erp:accounting-dimension:delete', 3, 4, @accounting_dimension_menu_id, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 二十、分配给超级管理员（role_id=1） ==========
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.id IN (
    @chart_of_account_menu_id, @fiscal_year_menu_id, @journal_entry_menu_id,
    @gl_entry_menu_id, @cost_center_menu_id, @budget_menu_id,
    @period_closing_menu_id, @finance_report_menu_id, @opening_balance_menu_id,
    @bank_direct_parent_id, @bank_channel_menu_id, @bank_account_menu_id,
    @bank_transfer_menu_id, @bank_statement_menu_id,
    @finance_config_parent_id, @currency_exchange_menu_id, @tax_template_menu_id,
    @finance_book_menu_id, @accounting_dimension_menu_id
  );

-- 分配按钮权限给超级管理员
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, 'admin', NOW(), 'admin', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.type = 3
  AND m.parent_id IN (
    @chart_of_account_menu_id, @fiscal_year_menu_id, @journal_entry_menu_id,
    @gl_entry_menu_id, @cost_center_menu_id, @budget_menu_id,
    @period_closing_menu_id, @finance_report_menu_id, @opening_balance_menu_id,
    @bank_channel_menu_id, @bank_account_menu_id,
    @bank_transfer_menu_id, @bank_statement_menu_id,
    @currency_exchange_menu_id, @tax_template_menu_id,
    @finance_book_menu_id, @accounting_dimension_menu_id
  );

-- =============================================
-- 菜单结构说明
-- =============================================
-- ERP 系统 (id=2563)
-- ├── 财务管理 (id=2645)
-- │   ├── 结算账户 (已有, sort=10)
-- │   ├── 付款单 (已有, sort=1)
-- │   ├── 收款单 (已有, sort=2)
-- │   ├── 会计科目 (sort=20) → erp:chart-of-account:*
-- │   ├── 会计期间 (sort=21) → erp:fiscal-year:*
-- │   ├── 记账凭证 (sort=22) → erp:journal-entry:*
-- │   ├── 总账分录 (sort=23) → erp:gl-entry:query
-- │   ├── 成本中心 (sort=24) → erp:cost-center:*
-- │   ├── 预算管理 (sort=25) → erp:budget:*
-- │   ├── 期末结转 (sort=26) → erp:finance-report:*
-- │   ├── 财务报表 (sort=27) → erp:finance-report:query
-- │   └── 期初余额 (sort=28) → erp:opening-balance:*
-- ├── 银企直连 (sort=60)
-- │   ├── 银行渠道 (sort=1) → erp:bank-channel:*
-- │   ├── 银行账户 (sort=2) → erp:bank-account:*
-- │   ├── 转账指令 (sort=3) → erp:bank-transfer:*
-- │   └── 银行流水 (sort=4) → erp:bank-statement:*
-- └── 财务配置 (sort=65)
--     ├── 汇率管理 (sort=1) → erp:currency-exchange:*
--     ├── 税率模板 (sort=2) → erp:tax-template:*
--     ├── 多账簿 (sort=3) → erp:finance-book:*
--     └── 会计维度 (sort=4) → erp:accounting-dimension:*
