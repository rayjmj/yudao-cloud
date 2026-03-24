-- 云盘模块 SQL 初始化脚本
-- 执行前请确认数据库环境

-- ----------------------------
-- 云盘文件夹表
-- ----------------------------
DROP TABLE IF EXISTS `infra_cloud_folder`;
CREATE TABLE `infra_cloud_folder` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name` varchar(255) NOT NULL COMMENT '文件夹名称',
    `parent_id` bigint DEFAULT NULL COMMENT '父文件夹ID，null表示根目录',
    `path` varchar(1000) NOT NULL DEFAULT '' COMMENT '完整路径',
    `space_type` tinyint NOT NULL COMMENT '空间类型：1-个人 2-部门 3-企业',
    `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID（部门空间时使用）',
    `user_id` bigint DEFAULT NULL COMMENT '所有者ID（个人空间时使用）',
    `permission` tinyint DEFAULT 1 COMMENT '默认权限级别：1-查看 2-上传 3-编辑 4-管理',
    `sort` int DEFAULT 0 COMMENT '排序',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除（回收站）',
    `deleted_time` datetime DEFAULT NULL COMMENT '删除时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_space_type` (`space_type`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云盘文件夹表';

-- ----------------------------
-- 云盘文件表
-- ----------------------------
DROP TABLE IF EXISTS `infra_cloud_file`;
CREATE TABLE `infra_cloud_file` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `name` varchar(255) NOT NULL COMMENT '文件名',
    `original_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
    `folder_id` bigint DEFAULT NULL COMMENT '所属文件夹ID',
    `path` varchar(1000) NOT NULL DEFAULT '' COMMENT '文件路径',
    `url` varchar(1000) NOT NULL COMMENT '访问URL',
    `size` bigint NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
    `type` varchar(128) DEFAULT NULL COMMENT '文件类型（MIME）',
    `extension` varchar(32) DEFAULT NULL COMMENT '文件扩展名',
    `space_type` tinyint NOT NULL COMMENT '空间类型：1-个人 2-部门 3-企业',
    `dept_id` bigint DEFAULT NULL COMMENT '所属部门ID',
    `user_id` bigint DEFAULT NULL COMMENT '上传者ID',
    `file_id` bigint DEFAULT NULL COMMENT '关联的文件ID（infra_file表）',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除（回收站）',
    `deleted_time` datetime DEFAULT NULL COMMENT '删除时间',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_folder_id` (`folder_id`),
    KEY `idx_space_type` (`space_type`),
    KEY `idx_dept_id` (`dept_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_deleted` (`deleted`),
    KEY `idx_file_id` (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云盘文件表';

-- ----------------------------
-- 云盘分享表
-- ----------------------------
DROP TABLE IF EXISTS `infra_cloud_share`;
CREATE TABLE `infra_cloud_share` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `share_type` tinyint NOT NULL COMMENT '分享类型：1-内部分享 2-外链分享',
    `resource_type` tinyint NOT NULL COMMENT '资源类型：1-文件 2-文件夹',
    `resource_id` bigint NOT NULL COMMENT '资源ID',
    `resource_name` varchar(255) DEFAULT NULL COMMENT '资源名称',
    `share_code` varchar(32) NOT NULL COMMENT '分享码',
    `password` varchar(32) DEFAULT NULL COMMENT '提取码',
    `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
    `view_count` int DEFAULT 0 COMMENT '查看次数',
    `download_count` int DEFAULT 0 COMMENT '下载次数',
    `max_download_count` int DEFAULT NULL COMMENT '最大下载次数，null表示不限制',
    `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-正常 2-已过期 3-已取消',
    `space_type` tinyint DEFAULT NULL COMMENT '空间类型：1-个人 2-部门 3-企业',
    `creator_user_id` bigint DEFAULT NULL COMMENT '创建者ID',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_share_code` (`share_code`),
    KEY `idx_resource` (`resource_type`, `resource_id`),
    KEY `idx_creator_user_id` (`creator_user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云盘分享表';

-- ----------------------------
-- 云盘文件夹权限表
-- ----------------------------
DROP TABLE IF EXISTS `infra_cloud_folder_permission`;
CREATE TABLE `infra_cloud_folder_permission` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `folder_id` bigint NOT NULL COMMENT '文件夹ID',
    `target_type` tinyint NOT NULL COMMENT '授权对象类型：1-用户 2-角色 3-部门',
    `target_id` bigint NOT NULL COMMENT '授权对象ID',
    `permission` tinyint NOT NULL COMMENT '权限级别：1-查看 2-上传 3-编辑 4-管理',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_folder_target` (`folder_id`, `target_type`, `target_id`),
    KEY `idx_folder_id` (`folder_id`),
    KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云盘文件夹权限表';

-- ----------------------------
-- 云盘传输记录表
-- ----------------------------
DROP TABLE IF EXISTS `infra_cloud_transfer_record`;
CREATE TABLE `infra_cloud_transfer_record` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
    `type` tinyint NOT NULL COMMENT '传输类型：1-下载 2-上传',
    `file_id` bigint DEFAULT NULL COMMENT '云盘文件ID',
    `file_name` varchar(255) NOT NULL COMMENT '文件名',
    `file_size` bigint DEFAULT NULL COMMENT '文件大小（字节）',
    `status` tinyint NOT NULL COMMENT '状态：1-进行中 2-成功 3-失败',
    `error_msg` varchar(500) DEFAULT NULL COMMENT '错误信息',
    `creator` varchar(64) DEFAULT '' COMMENT '创建者',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater` varchar(64) DEFAULT '' COMMENT '更新者',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    KEY `idx_creator` (`creator`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='云盘传输记录表';
