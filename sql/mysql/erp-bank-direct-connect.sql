-- =============================================
-- ERP 银企直连模块 DDL
-- =============================================

-- ----------------------------
-- 银行渠道配置表
-- ----------------------------
DROP TABLE IF EXISTS `erp_bank_channel`;
CREATE TABLE `erp_bank_channel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `name` varchar(200) NOT NULL COMMENT '渠道名称',
  `bank_code` varchar(50) NOT NULL COMMENT '银行编码（CMB/ICBC/CCB等）',
  `channel_type` tinyint NOT NULL COMMENT '渠道类型：1-银企直连 2-银联 3-第三方',
  `api_base_url` varchar(500) DEFAULT NULL COMMENT 'API基础地址',
  `merchant_id` varchar(200) DEFAULT NULL COMMENT '商户号/企业客户号',
  `app_id` varchar(200) DEFAULT NULL COMMENT '应用ID',
  `encrypt_type` varchar(50) DEFAULT NULL COMMENT '加密方式（RSA/SM2/AES）',
  `sign_type` varchar(50) DEFAULT NULL COMMENT '签名方式（RSA2/SM2/MD5）',
  `public_key` text COMMENT '银行公钥',
  `private_key` text COMMENT '企业私钥',
  `cert_path` varchar(500) DEFAULT NULL COMMENT '证书路径',
  `extra_config` text COMMENT '扩展配置（JSON）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 银行渠道配置表';

-- ----------------------------
-- 银行账户表
-- ----------------------------
DROP TABLE IF EXISTS `erp_bank_account`;
CREATE TABLE `erp_bank_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `account_id` bigint NOT NULL COMMENT '关联结算账户编号',
  `channel_id` bigint NOT NULL COMMENT '关联银行渠道编号',
  `bank_account_no` varchar(50) NOT NULL COMMENT '银行账号',
  `bank_account_name` varchar(200) NOT NULL COMMENT '银行户名',
  `bank_name` varchar(200) DEFAULT NULL COMMENT '开户行名称',
  `bank_branch_code` varchar(50) DEFAULT NULL COMMENT '联行号/支行编码',
  `currency` varchar(10) NOT NULL DEFAULT 'CNY' COMMENT '币种',
  `chart_account_id` bigint DEFAULT NULL COMMENT '关联会计科目编号',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bank_account_no` (`bank_account_no`, `deleted`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 银行账户表';

-- ----------------------------
-- 银行转账指令表
-- ----------------------------
DROP TABLE IF EXISTS `erp_bank_transfer`;
CREATE TABLE `erp_bank_transfer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `no` varchar(100) NOT NULL COMMENT '指令编号',
  `channel_id` bigint NOT NULL COMMENT '银行渠道编号',
  `bank_account_id` bigint NOT NULL COMMENT '付款银行账户编号',
  `transfer_type` tinyint NOT NULL COMMENT '转账类型：1-对公 2-对私 3-工资代发',
  `total_amount` decimal(24,6) NOT NULL DEFAULT 0 COMMENT '合计金额',
  `total_count` int NOT NULL DEFAULT 0 COMMENT '合计笔数',
  `status` tinyint NOT NULL DEFAULT 10 COMMENT '状态：10-待提交 20-已提交 30-处理中 40-成功 50-部分成功 60-失败',
  `bank_serial_no` varchar(200) DEFAULT NULL COMMENT '银行返回流水号',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `finish_time` datetime DEFAULT NULL COMMENT '完成时间',
  `fail_reason` varchar(1000) DEFAULT NULL COMMENT '失败原因',
  `voucher_type` varchar(50) DEFAULT NULL COMMENT '关联业务类型',
  `voucher_id` bigint DEFAULT NULL COMMENT '关联业务ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_no` (`no`, `deleted`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 银行转账指令表';

-- ----------------------------
-- 银行转账指令明细表
-- ----------------------------
DROP TABLE IF EXISTS `erp_bank_transfer_item`;
CREATE TABLE `erp_bank_transfer_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `transfer_id` bigint NOT NULL COMMENT '转账指令编号',
  `payee_account_no` varchar(50) NOT NULL COMMENT '收款账号',
  `payee_name` varchar(200) NOT NULL COMMENT '收款户名',
  `payee_bank_name` varchar(200) DEFAULT NULL COMMENT '收款开户行',
  `payee_bank_code` varchar(50) DEFAULT NULL COMMENT '收款联行号',
  `amount` decimal(24,6) NOT NULL COMMENT '转账金额',
  `currency` varchar(10) NOT NULL DEFAULT 'CNY' COMMENT '币种',
  `purpose` varchar(500) DEFAULT NULL COMMENT '用途/附言',
  `status` tinyint NOT NULL DEFAULT 10 COMMENT '状态：10-待处理 40-成功 60-失败',
  `bank_serial_no` varchar(200) DEFAULT NULL COMMENT '单笔银行流水号',
  `fail_reason` varchar(500) DEFAULT NULL COMMENT '失败原因',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_transfer_id` (`transfer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 银行转账指令明细表';

-- ----------------------------
-- 银行流水表
-- ----------------------------
DROP TABLE IF EXISTS `erp_bank_statement`;
CREATE TABLE `erp_bank_statement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `bank_account_id` bigint NOT NULL COMMENT '银行账户编号',
  `transaction_date` date NOT NULL COMMENT '交易日期',
  `transaction_time` datetime DEFAULT NULL COMMENT '交易时间',
  `bank_serial_no` varchar(200) NOT NULL COMMENT '银行流水号',
  `direction` tinyint NOT NULL COMMENT '方向：1-收入 2-支出',
  `amount` decimal(24,6) NOT NULL COMMENT '交易金额',
  `balance_after` decimal(24,6) DEFAULT NULL COMMENT '交易后余额',
  `counterparty_name` varchar(200) DEFAULT NULL COMMENT '对方户名',
  `counterparty_account` varchar(50) DEFAULT NULL COMMENT '对方账号',
  `counterparty_bank` varchar(200) DEFAULT NULL COMMENT '对方开户行',
  `purpose` varchar(500) DEFAULT NULL COMMENT '用途/摘要',
  `reconcile_status` tinyint NOT NULL DEFAULT 0 COMMENT '对账状态：0-未对账 1-已对账 2-异常',
  `reconcile_voucher_type` varchar(50) DEFAULT NULL COMMENT '匹配业务类型',
  `reconcile_voucher_id` bigint DEFAULT NULL COMMENT '匹配业务ID',
  `reconcile_time` datetime DEFAULT NULL COMMENT '对账时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bank_serial_no` (`bank_serial_no`, `bank_account_id`, `deleted`, `tenant_id`),
  KEY `idx_bank_account_date` (`bank_account_id`, `transaction_date`),
  KEY `idx_reconcile_status` (`reconcile_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 银行流水表';
