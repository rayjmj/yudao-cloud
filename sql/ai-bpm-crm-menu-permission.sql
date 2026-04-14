-- =====================================================================================
-- AI 审批辅助 + 智能合同审查 + OCR 票据识别 — 菜单权限 & 建表 SQL
-- 适用数据库：MySQL 5.7+
-- 执行前提：system_menu 表中已存在 'AI 大模型' 和 'CRM 系统' 顶级目录
-- =====================================================================================

-- =============================================
-- 一、CRM 合同 AI 审查记录表（DDL）
-- =============================================
CREATE TABLE IF NOT EXISTS `crm_contract_ai_review` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `contract_id`     bigint       NULL     DEFAULT NULL   COMMENT '关联的 CRM 合同 ID（独立审查时为空）',
    `file_name`       varchar(256) NOT NULL DEFAULT ''     COMMENT '上传的合同文档文件名',
    `file_url`        varchar(512) NULL     DEFAULT NULL   COMMENT '上传的合同文档 URL',
    `status`          tinyint      NOT NULL DEFAULT 0      COMMENT '审查状态：0=审查中, 1=已完成, 2=失败',
    `review_content`  longtext     NULL                    COMMENT 'AI 审查结果内容（Markdown 格式）',
    `overall_score`   int          NULL     DEFAULT NULL   COMMENT '综合评分（0-100）',
    `user_id`         bigint       NOT NULL                COMMENT '发起审查的用户 ID',
    `platform`        varchar(32)  NULL     DEFAULT NULL   COMMENT '使用的 AI 模型平台',
    `model`           varchar(64)  NULL     DEFAULT NULL   COMMENT '使用的 AI 模型标识',
    `error_message`   varchar(512) NULL     DEFAULT NULL   COMMENT '错误信息（失败时记录）',
    `creator`         varchar(64)  NULL     DEFAULT ''     COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT ''     COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0'   COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0      COMMENT '租户编号',
    PRIMARY KEY (`id`) USING BTREE,
    INDEX `idx_contract_id` (`contract_id`) USING BTREE,
    INDEX `idx_user_id` (`user_id`) USING BTREE
) ENGINE=InnoDB COMMENT='CRM 合同 AI 审查记录表';


-- =============================================
-- 二、OCR 票据识别 — 不需要独立菜单
-- =============================================
-- OCR 票据识别是嵌入业务表单的辅助功能，不作为独立页面
-- 权限复用各业务模块自身的权限：
--   - ERP 发票录入：复用 erp:finance:invoice:create 权限
--   - OA 费用报销：复用对应报销表单权限
-- 后端 API (/ai/ocr/*) 仅供内部业务表单调用


-- =============================================
-- 三、CRM 系统 → 合同管理 → 智能合同审查菜单
-- =============================================

-- 3.1 查找 '合同管理' 菜单 ID（优先按 component_name，再按 path）
SET @contract_mgmt_id = (SELECT id FROM system_menu WHERE component_name = 'CrmContract' AND deleted = b'0' LIMIT 1);
SET @contract_mgmt_id = COALESCE(@contract_mgmt_id,
    (SELECT id FROM system_menu WHERE name = '合同管理' AND path = 'contract' AND deleted = b'0' LIMIT 1));

-- 3.2 将"合同管理"从页面(type=2)改为目录(type=1)
--     原来它直接展示合同列表，现在改为目录，下面放"合同列表"和"智能合同审查"
UPDATE system_menu
SET type = 1, component = '', component_name = ''
WHERE id = @contract_mgmt_id AND deleted = b'0';

-- 3.3 新增"合同列表"子菜单，指向原来的合同列表组件
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('合同列表', '', 2, 1, @contract_mgmt_id, 'list', 'ep:notebook', 'crm/contract/index', 'CrmContract', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @contract_list_id = LAST_INSERT_ID();

-- 3.4 将原有的合同按钮权限(type=3)从"合同管理"移到"合同列表"下
UPDATE system_menu
SET parent_id = @contract_list_id
WHERE parent_id = @contract_mgmt_id
  AND type = 3
  AND permission LIKE 'crm:contract:%'
  AND deleted = b'0';

-- 3.5 插入 '智能合同审查' 菜单（type=2 菜单页）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('智能合同审查', '', 2, 2, @contract_mgmt_id, 'contract-ai-review', 'ep:document-checked', 'crm/contract/ai-review/index', 'CrmContractAiReview', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @crm_ai_review_menu_id = LAST_INSERT_ID();

-- 3.6 合同 AI 审查按钮权限（type=3）
INSERT INTO system_menu (name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES
    ('合同 AI 审查', 'crm:contract-ai:query', 3, 1, @crm_ai_review_menu_id, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
    ('合同 AI 审查创建', 'crm:contract-ai:create', 3, 2, @crm_ai_review_menu_id, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 2. 新增 "AI 知识问答" 菜单（放在 "AI 应用" 目录下，sort=3 排在 AI 对话之后）
INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`,
    `path`, `icon`, `component`, `component_name`,
    `status`, `visible`, `keep_alive`, `always_show`, `i18n_key`,
    `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (5042, 'AI 知识问答', '', 2, 3, 2758,
    'knowledge-qa', 'ep:chat-dot-square', 'ai/knowledgeQa/index', 'AiKnowledgeQa',
    0, b'1', b'1', b'1', 'sys.menu.aiKnowledgeQa',
    '1', NOW(), '1', NOW(), b'0');

-- 3. AI 对话表增加 knowledge_ids 字段（支持对话直接绑定知识库，用于知识库问答场景）
ALTER TABLE `ai_chat_conversation`
    ADD COLUMN `knowledge_ids` VARCHAR(512) DEFAULT NULL COMMENT '关联的知识库编号列表（逗号分隔）' AFTER `role_id`;

-- =============================================
-- 四、BPM 审批中心 → AI 审批辅助
-- 说明：BPM AI 审批辅助复用 bpm:task:query 权限，无需新增菜单
--       因为它是嵌入到现有审批详情页的面板，不是独立页面
--       审批人有 bpm:task:query 权限即可使用 AI 辅助功能
-- =============================================

-- （无需新增菜单，复用已有的 bpm:task:query 权限）


-- =============================================
-- 五、将新菜单分配给超级管理员角色（role_id=1）
-- =============================================
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu
WHERE component_name IN ('CrmContractAiReview')
   AND deleted = b'0';

-- 合同列表菜单也分配给超级管理员
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu
WHERE name = '合同列表' AND parent_id = @contract_mgmt_id
   AND deleted = b'0';

-- 按钮权限也分配给超级管理员
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu
WHERE permission IN ('crm:contract-ai:query', 'crm:contract-ai:create')
   AND deleted = b'0';
