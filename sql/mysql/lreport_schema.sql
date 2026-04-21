-- =============================================
-- LuckReport 数据库持久化 DDL
-- 3 张表：模板主表 + 版本历史 + 细粒度权限
-- 报表 XML 直接存储在 content 字段（LONGTEXT），不使用文件系统路径
-- =============================================

SET NAMES utf8mb4;

-- -------------------------------------------
-- 1. 报表模板主表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `lreport_template` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        VARCHAR(128)  NOT NULL COMMENT '报表显示名称',
    `path`        VARCHAR(256)  NOT NULL COMMENT '报表唯一标识（db:名称，租户内唯一）',
    `content`     LONGTEXT      NOT NULL COMMENT '报表 XML 内容（直接存储，非文件路径）',
    `version`     INT           NOT NULL DEFAULT 1 COMMENT '当前版本号，每次保存自动递增',
    `visibility`  VARCHAR(16)   NOT NULL DEFAULT 'private'
                                COMMENT '可见性：private=私有 / public=租户内公开',
    `description` VARCHAR(512)           DEFAULT NULL COMMENT '描述',
    `folder_id`   BIGINT                 DEFAULT NULL COMMENT '文件夹ID（预留分组）',
    `status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0=正常 1=禁用',
    -- yudao 标准字段
    `creator`     VARCHAR(64)            DEFAULT '' COMMENT '创建者（用户ID字符串）',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`     VARCHAR(64)            DEFAULT '' COMMENT '更新者',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     BIT(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除（软删除）',
    `tenant_id`   BIGINT        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_path_tenant` (`path`, `tenant_id`, `deleted`),
    INDEX `idx_tenant` (`tenant_id`),
    INDEX `idx_creator` (`creator`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='LuckReport 报表模板（XML 直接存储）';

-- -------------------------------------------
-- 2. 版本历史表（每次 saveReport 自动快照）
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `lreport_template_version` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `template_id` BIGINT        NOT NULL COMMENT '报表模板ID',
    `version`     INT           NOT NULL COMMENT '版本号',
    `content`     LONGTEXT      NOT NULL COMMENT '该版本完整 XML 快照',
    `change_log`  VARCHAR(256)           DEFAULT NULL COMMENT '变更说明（预留）',
    -- yudao 标准字段（version 表不需要 updater/deleted/tenant_id）
    `creator`     VARCHAR(64)            DEFAULT '' COMMENT '保存人（用户ID）',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '保存时间',
    `updater`     VARCHAR(64)            DEFAULT '',
    `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     BIT(1)        NOT NULL DEFAULT b'0',
    `tenant_id`   BIGINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    INDEX `idx_template` (`template_id`),
    INDEX `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='LuckReport 报表版本历史';

-- -------------------------------------------
-- 3. 细粒度权限表（user/role/dept × view/edit/manage）
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `lreport_permission` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `template_id`  BIGINT        NOT NULL COMMENT '报表模板ID',
    `subject_type` VARCHAR(16)   NOT NULL COMMENT '授权对象类型：user / role / dept',
    `subject_id`   BIGINT        NOT NULL COMMENT '授权对象ID（用户ID/角色ID/部门ID）',
    `permission`   VARCHAR(16)   NOT NULL COMMENT '权限级别：view=查看 / edit=编辑 / manage=管理',
    -- yudao 标准字段
    `creator`      VARCHAR(64)            DEFAULT '',
    `create_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updater`      VARCHAR(64)            DEFAULT '',
    `update_time`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      BIT(1)        NOT NULL DEFAULT b'0',
    `tenant_id`    BIGINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_template_subject` (`template_id`, `subject_type`, `subject_id`, `deleted`),
    INDEX `idx_template` (`template_id`),
    INDEX `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='LuckReport 报表细粒度权限';
