-- =============================================
-- ERP 专业财务会计模块 - 建表 SQL
-- 基于中国《企业会计准则》设计，所有代码原创
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 会计年度
-- ----------------------------
DROP TABLE IF EXISTS `erp_fiscal_year`;
CREATE TABLE `erp_fiscal_year` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会计年度名称',
  `start_date` date NOT NULL COMMENT '起始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `closed` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已关闭',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 会计年度';

-- ----------------------------
-- 2. 会计期间
-- ----------------------------
DROP TABLE IF EXISTS `erp_fiscal_period`;
CREATE TABLE `erp_fiscal_period` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `fiscal_year_id` bigint NOT NULL COMMENT '会计年度编号',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '期间名称',
  `period_no` int NOT NULL COMMENT '期间序号',
  `start_date` date NOT NULL COMMENT '期间起始日期',
  `end_date` date NOT NULL COMMENT '期间结束日期',
  `closed` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否已关闭',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_fiscal_year_id` (`fiscal_year_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 会计期间';

-- ----------------------------
-- 3. 会计科目（科目表）
-- ----------------------------
DROP TABLE IF EXISTS `erp_chart_of_account`;
CREATE TABLE `erp_chart_of_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `account_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '科目编码',
  `account_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '科目名称',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父级科目ID',
  `root_type` tinyint NOT NULL COMMENT '根类型：1-资产 2-负债 3-共同 4-权益 5-成本 6-损益',
  `account_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '科目类型细分',
  `is_group` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否为科目组',
  `balance_direction` tinyint NOT NULL COMMENT '余额方向：1-借方 2-贷方',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_account_code` (`account_code`, `tenant_id`, `deleted`) USING BTREE,
  KEY `idx_parent_id` (`parent_id`) USING BTREE,
  KEY `idx_root_type` (`root_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 会计科目';

-- ----------------------------
-- 4. 总账分录（不可变）
-- ----------------------------
DROP TABLE IF EXISTS `erp_gl_entry`;
CREATE TABLE `erp_gl_entry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `posting_date` date NOT NULL COMMENT '过账日期',
  `account_id` bigint NOT NULL COMMENT '会计科目编号',
  `debit_amount` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '借方金额',
  `credit_amount` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '贷方金额',
  `voucher_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '凭证来源类型',
  `voucher_id` bigint NOT NULL COMMENT '凭证来源ID',
  `voucher_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '凭证来源单号',
  `fiscal_year_id` bigint NOT NULL COMMENT '会计年度编号',
  `fiscal_period_id` bigint NULL DEFAULT NULL COMMENT '会计期间编号',
  `cost_center_id` bigint NULL DEFAULT NULL COMMENT '成本中心编号',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '摘要',
  `is_reversed` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否为红冲分录',
  `reversed_entry_id` bigint NULL DEFAULT NULL COMMENT '被红冲的原分录ID',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_posting_date` (`posting_date`) USING BTREE,
  KEY `idx_account_id` (`account_id`) USING BTREE,
  KEY `idx_voucher` (`voucher_type`, `voucher_id`) USING BTREE,
  KEY `idx_fiscal_year` (`fiscal_year_id`) USING BTREE,
  KEY `idx_fiscal_period` (`fiscal_period_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 总账分录（不可变）';

-- ----------------------------
-- 5. 记账凭证（主表）
-- ----------------------------
DROP TABLE IF EXISTS `erp_journal_entry`;
CREATE TABLE `erp_journal_entry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '凭证编号',
  `voucher_type` tinyint NOT NULL COMMENT '凭证类型：1-记账 2-收款 3-付款 4-转账',
  `posting_date` date NOT NULL COMMENT '记账日期',
  `fiscal_year_id` bigint NOT NULL COMMENT '会计年度编号',
  `fiscal_period_id` bigint NULL DEFAULT NULL COMMENT '会计期间编号',
  `total_debit` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '合计借方',
  `total_credit` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '合计贷方',
  `status` tinyint NOT NULL COMMENT '状态',
  `attachment_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '附件URL',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `finance_user_id` bigint NULL DEFAULT NULL COMMENT '制单人',
  `auditor_id` bigint NULL DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_no` (`no`, `tenant_id`, `deleted`) USING BTREE,
  KEY `idx_posting_date` (`posting_date`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 记账凭证';

-- ----------------------------
-- 6. 记账凭证明细行
-- ----------------------------
DROP TABLE IF EXISTS `erp_journal_entry_item`;
CREATE TABLE `erp_journal_entry_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `journal_entry_id` bigint NOT NULL COMMENT '记账凭证编号',
  `account_id` bigint NOT NULL COMMENT '会计科目编号',
  `debit_amount` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '借方金额',
  `credit_amount` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '贷方金额',
  `cost_center_id` bigint NULL DEFAULT NULL COMMENT '成本中心编号',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '摘要',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_journal_entry_id` (`journal_entry_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 记账凭证明细行';

-- ----------------------------
-- 7. 成本中心
-- ----------------------------
DROP TABLE IF EXISTS `erp_cost_center`;
CREATE TABLE `erp_cost_center` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '编码',
  `parent_id` bigint NOT NULL DEFAULT 0 COMMENT '父级编号',
  `is_group` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否为分组',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_parent_id` (`parent_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 成本中心';

-- ----------------------------
-- 8. 预算（主表）
-- ----------------------------
DROP TABLE IF EXISTS `erp_budget`;
CREATE TABLE `erp_budget` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '预算名称',
  `fiscal_year_id` bigint NOT NULL COMMENT '会计年度编号',
  `cost_center_id` bigint NULL DEFAULT NULL COMMENT '成本中心编号',
  `status` tinyint NOT NULL COMMENT '审核状态',
  `total_amount` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '预算总额',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_fiscal_year` (`fiscal_year_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 预算';

-- ----------------------------
-- 9. 预算明细
-- ----------------------------
DROP TABLE IF EXISTS `erp_budget_item`;
CREATE TABLE `erp_budget_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `budget_id` bigint NOT NULL COMMENT '预算编号',
  `account_id` bigint NOT NULL COMMENT '会计科目编号',
  `fiscal_period_id` bigint NULL DEFAULT NULL COMMENT '会计期间编号',
  `budget_amount` decimal(24,6) NOT NULL DEFAULT 0.000000 COMMENT '预算金额',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_budget_id` (`budget_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 预算明细';

-- ----------------------------
-- 10. 期末结转
-- ----------------------------
DROP TABLE IF EXISTS `erp_period_closing`;
CREATE TABLE `erp_period_closing` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `fiscal_year_id` bigint NOT NULL COMMENT '会计年度编号',
  `fiscal_period_id` bigint NOT NULL COMMENT '会计期间编号',
  `closing_date` date NOT NULL COMMENT '结转日期',
  `status` tinyint NOT NULL COMMENT '状态：10-待结转 20-已结转',
  `closing_entry_id` bigint NULL DEFAULT NULL COMMENT '结转凭证编号',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_fiscal_year` (`fiscal_year_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 期末结转';

-- =============================================
-- 中国标准会计科目初始化数据
-- 科目编码来自《企业会计准则》国家标准（公共知识）
-- =============================================
BEGIN;
INSERT INTO `erp_chart_of_account` (`account_code`, `account_name`, `parent_id`, `root_type`, `account_type`, `is_group`, `balance_direction`, `status`, `sort`, `tenant_id`) VALUES
-- ========== 资产类 (1xxx) ==========
('1001', '库存现金', 0, 1, 'cash', b'0', 1, 0, 1001, 1),
('1002', '银行存款', 0, 1, 'bank', b'0', 1, 0, 1002, 1),
('1012', '其他货币资金', 0, 1, 'bank', b'0', 1, 0, 1012, 1),
('1101', '交易性金融资产', 0, 1, 'receivable', b'0', 1, 0, 1101, 1),
('1121', '应收票据', 0, 1, 'receivable', b'0', 1, 0, 1121, 1),
('1122', '应收账款', 0, 1, 'receivable', b'0', 1, 0, 1122, 1),
('1123', '预付账款', 0, 1, 'receivable', b'0', 1, 0, 1123, 1),
('1131', '应收股利', 0, 1, 'receivable', b'0', 1, 0, 1131, 1),
('1132', '应收利息', 0, 1, 'receivable', b'0', 1, 0, 1132, 1),
('1221', '其他应收款', 0, 1, 'receivable', b'0', 1, 0, 1221, 1),
('1231', '坏账准备', 0, 1, 'receivable', b'0', 2, 0, 1231, 1),
('1401', '材料采购', 0, 1, 'stock', b'0', 1, 0, 1401, 1),
('1402', '在途物资', 0, 1, 'stock', b'0', 1, 0, 1402, 1),
('1403', '原材料', 0, 1, 'stock', b'0', 1, 0, 1403, 1),
('1405', '库存商品', 0, 1, 'stock', b'0', 1, 0, 1405, 1),
('1406', '发出商品', 0, 1, 'stock', b'0', 1, 0, 1406, 1),
('1408', '委托加工物资', 0, 1, 'stock', b'0', 1, 0, 1408, 1),
('1411', '周转材料', 0, 1, 'stock', b'0', 1, 0, 1411, 1),
('1471', '存货跌价准备', 0, 1, 'stock', b'0', 2, 0, 1471, 1),
('1501', '待摊费用', 0, 1, 'receivable', b'0', 1, 0, 1501, 1),
('1601', '固定资产', 0, 1, 'fixed_asset', b'0', 1, 0, 1601, 1),
('1602', '累计折旧', 0, 1, 'depreciation', b'0', 2, 0, 1602, 1),
('1604', '在建工程', 0, 1, 'fixed_asset', b'0', 1, 0, 1604, 1),
('1605', '工程物资', 0, 1, 'fixed_asset', b'0', 1, 0, 1605, 1),
('1606', '固定资产清理', 0, 1, 'fixed_asset', b'0', 1, 0, 1606, 1),
('1701', '无形资产', 0, 1, 'fixed_asset', b'0', 1, 0, 1701, 1),
('1702', '累计摊销', 0, 1, 'depreciation', b'0', 2, 0, 1702, 1),
('1801', '长期待摊费用', 0, 1, 'receivable', b'0', 1, 0, 1801, 1),
-- ========== 负债类 (2xxx) ==========
('2001', '短期借款', 0, 2, 'payable', b'0', 2, 0, 2001, 1),
('2201', '应付票据', 0, 2, 'payable', b'0', 2, 0, 2201, 1),
('2202', '应付账款', 0, 2, 'payable', b'0', 2, 0, 2202, 1),
('2203', '预收账款', 0, 2, 'payable', b'0', 2, 0, 2203, 1),
('2211', '应付职工薪酬', 0, 2, 'payable', b'0', 2, 0, 2211, 1),
('2221', '应交税费', 0, 2, 'tax', b'1', 2, 0, 2221, 1),
('2231', '应付利息', 0, 2, 'payable', b'0', 2, 0, 2231, 1),
('2232', '应付股利', 0, 2, 'payable', b'0', 2, 0, 2232, 1),
('2241', '其他应付款', 0, 2, 'payable', b'0', 2, 0, 2241, 1),
('2501', '长期借款', 0, 2, 'payable', b'0', 2, 0, 2501, 1),
('2502', '应付债券', 0, 2, 'payable', b'0', 2, 0, 2502, 1),
('2701', '长期应付款', 0, 2, 'payable', b'0', 2, 0, 2701, 1),
-- ========== 权益类 (3xxx) ==========
('3001', '实收资本', 0, 4, 'equity', b'0', 2, 0, 3001, 1),
('3002', '资本公积', 0, 4, 'equity', b'0', 2, 0, 3002, 1),
('3101', '盈余公积', 0, 4, 'equity', b'0', 2, 0, 3101, 1),
('3103', '本年利润', 0, 4, 'equity', b'0', 2, 0, 3103, 1),
('3104', '利润分配', 0, 4, 'equity', b'0', 2, 0, 3104, 1),
-- ========== 成本类 (5xxx) ==========
('5001', '生产成本', 0, 5, 'cost_of_goods', b'0', 1, 0, 5001, 1),
('5101', '制造费用', 0, 5, 'cost_of_goods', b'0', 1, 0, 5101, 1),
('5201', '劳务成本', 0, 5, 'cost_of_goods', b'0', 1, 0, 5201, 1),
-- ========== 损益类 - 收入 (6001-6xxx) ==========
('6001', '主营业务收入', 0, 6, 'income', b'0', 2, 0, 6001, 1),
('6051', '其他业务收入', 0, 6, 'income', b'0', 2, 0, 6051, 1),
('6111', '投资收益', 0, 6, 'income', b'0', 2, 0, 6111, 1),
('6301', '营业外收入', 0, 6, 'income', b'0', 2, 0, 6301, 1),
-- ========== 损益类 - 费用 (6401-6xxx) ==========
('6401', '主营业务成本', 0, 6, 'expense', b'0', 1, 0, 6401, 1),
('6402', '其他业务成本', 0, 6, 'expense', b'0', 1, 0, 6402, 1),
('6403', '营业税金及附加', 0, 6, 'expense', b'0', 1, 0, 6403, 1),
('6601', '销售费用', 0, 6, 'expense', b'0', 1, 0, 6601, 1),
('6602', '管理费用', 0, 6, 'expense', b'0', 1, 0, 6602, 1),
('6603', '财务费用', 0, 6, 'expense', b'0', 1, 0, 6603, 1),
('6604', '研发费用', 0, 6, 'expense', b'0', 1, 0, 6604, 1),
('6711', '营业外支出', 0, 6, 'expense', b'0', 1, 0, 6711, 1),
('6801', '所得税费用', 0, 6, 'tax', b'0', 1, 0, 6801, 1);
COMMIT;

-- ----------------------------
-- 11. 汇率配置
-- ----------------------------
DROP TABLE IF EXISTS `erp_currency_exchange_rate`;
CREATE TABLE `erp_currency_exchange_rate` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `from_currency` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原币种',
  `to_currency` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '目标币种',
  `exchange_rate` decimal(18,8) NOT NULL COMMENT '汇率',
  `effective_date` date NOT NULL COMMENT '生效日期',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_from_to_date` (`from_currency`, `to_currency`, `effective_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 汇率配置';

-- ----------------------------
-- 12. 税率模板
-- ----------------------------
DROP TABLE IF EXISTS `erp_tax_template`;
CREATE TABLE `erp_tax_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '模板名称',
  `tax_rate` decimal(10,2) NOT NULL COMMENT '税率（百分比）',
  `tax_account_id` bigint NULL DEFAULT NULL COMMENT '税金科目编号',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '类型：sales-销项 purchase-进项',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 税率模板';

-- ----------------------------
-- 13. 账簿
-- ----------------------------
DROP TABLE IF EXISTS `erp_finance_book`;
CREATE TABLE `erp_finance_book` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账簿名称',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 账簿';

-- ----------------------------
-- 14. 会计维度
-- ----------------------------
DROP TABLE IF EXISTS `erp_accounting_dimension`;
CREATE TABLE `erp_accounting_dimension` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '维度名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '维度编码',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_code` (`code`, `tenant_id`, `deleted`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 会计维度';

-- ----------------------------
-- 15. 会计维度值
-- ----------------------------
DROP TABLE IF EXISTS `erp_accounting_dimension_value`;
CREATE TABLE `erp_accounting_dimension_value` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `dimension_id` bigint NOT NULL COMMENT '所属维度编号',
  `value` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '值名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '值编码',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_dimension_id` (`dimension_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'ERP 会计维度值';

-- ----------------------------
-- 16. GL Entry 字段扩展（多币种 + 多账簿）
-- ----------------------------
-- ALTER TABLE `erp_gl_entry`
--   ADD COLUMN `currency` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '原币种' AFTER `remark`,
--   ADD COLUMN `amount_in_account_currency` decimal(24,6) NULL DEFAULT NULL COMMENT '原币金额' AFTER `currency`,
--   ADD COLUMN `exchange_rate` decimal(18,8) NULL DEFAULT NULL COMMENT '汇率' AFTER `amount_in_account_currency`,
--   ADD COLUMN `finance_book_id` bigint NULL DEFAULT NULL COMMENT '账簿编号' AFTER `exchange_rate`;
-- 注意：如果是全新建库，上面第4节的 erp_gl_entry 建表语句不含这些字段，
-- 请取消上方注释执行 ALTER；如果是已有库增量升级，直接执行即可。

SET FOREIGN_KEY_CHECKS = 1;
