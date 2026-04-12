-- =============================================
-- 简历库模块 — 数据库建表
-- =============================================

-- 1. 简历主表
CREATE TABLE IF NOT EXISTS `hr_resume` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '姓名',
  `gender` tinyint DEFAULT NULL COMMENT '性别',
  `phone` varchar(20) NOT NULL DEFAULT '' COMMENT '手机号',
  `email` varchar(128) DEFAULT '' COMMENT '邮箱',
  `avatar_url` varchar(512) DEFAULT '' COMMENT '头像URL',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `current_city` varchar(64) DEFAULT '' COMMENT '现居城市',
  `work_years` int DEFAULT NULL COMMENT '工作年限',
  `highest_education` tinyint DEFAULT NULL COMMENT '最高学历',
  `current_company` varchar(128) DEFAULT '' COMMENT '当前公司',
  `current_position` varchar(128) DEFAULT '' COMMENT '当前职位',
  `job_status` tinyint DEFAULT NULL COMMENT '求职状态: 0在职 1离职 2在职看机会',
  `expected_position` varchar(128) DEFAULT '' COMMENT '期望职位',
  `expected_city` varchar(64) DEFAULT '' COMMENT '期望城市',
  `expected_salary_min` int DEFAULT NULL COMMENT '期望薪资下限（元/月）',
  `expected_salary_max` int DEFAULT NULL COMMENT '期望薪资上限（元/月）',
  `available_date` date DEFAULT NULL COMMENT '可到岗日期',
  `self_evaluation` text COMMENT '自我评价',
  `resume_url` varchar(512) DEFAULT '' COMMENT '简历附件URL',
  `source` tinyint DEFAULT NULL COMMENT '来源渠道',
  `source_remark` varchar(256) DEFAULT '' COMMENT '来源备注',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0待筛选 1筛选通过 2面试中 3已发Offer 4已入职 5已淘汰 6人才库',
  `eliminate_reason` varchar(256) DEFAULT '' COMMENT '淘汰原因',
  `talent_pool_id` bigint DEFAULT NULL COMMENT '所属人才库分组ID',
  `demand_id` bigint DEFAULT NULL COMMENT '关联招聘需求ID',
  `owner_user_id` bigint DEFAULT NULL COMMENT '负责人用户ID',
  `remark` varchar(512) DEFAULT '' COMMENT '备注',
  `process_instance_id` varchar(64) DEFAULT '' COMMENT '入职审批流程实例ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_phone` (`phone`),
  INDEX `idx_status` (`status`),
  INDEX `idx_talent_pool_id` (`talent_pool_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历主表';

-- 2. 教育经历
CREATE TABLE IF NOT EXISTS `hr_resume_education` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `school` varchar(128) DEFAULT '' COMMENT '学校名称',
  `major` varchar(128) DEFAULT '' COMMENT '专业',
  `degree` tinyint DEFAULT NULL COMMENT '学历',
  `start_date` date DEFAULT NULL COMMENT '开始时间',
  `end_date` date DEFAULT NULL COMMENT '结束时间',
  `description` text COMMENT '在校经历',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历教育经历';

-- 3. 工作经历
CREATE TABLE IF NOT EXISTS `hr_resume_work_exp` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `company` varchar(128) DEFAULT '' COMMENT '公司名称',
  `position` varchar(128) DEFAULT '' COMMENT '职位',
  `department` varchar(128) DEFAULT '' COMMENT '部门',
  `start_date` date DEFAULT NULL COMMENT '入职时间',
  `end_date` date DEFAULT NULL COMMENT '离职时间',
  `is_current` tinyint DEFAULT 0 COMMENT '是否在职 0否 1是',
  `description` text COMMENT '工作描述',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历工作经历';

-- 4. 项目经历
CREATE TABLE IF NOT EXISTS `hr_resume_project_exp` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `project_name` varchar(128) DEFAULT '' COMMENT '项目名称',
  `role` varchar(64) DEFAULT '' COMMENT '担任角色',
  `start_date` date DEFAULT NULL COMMENT '开始时间',
  `end_date` date DEFAULT NULL COMMENT '结束时间',
  `description` text COMMENT '项目描述',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历项目经历';

-- 5. 标签关联（多对多）
CREATE TABLE IF NOT EXISTS `hr_resume_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `tag_id` bigint NOT NULL COMMENT '标签ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`),
  INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历标签关联';

-- 6. 标签字典
CREATE TABLE IF NOT EXISTS `hr_tag` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '标签名称',
  `color` varchar(16) DEFAULT '#409EFF' COMMENT '标签颜色',
  `sort` int DEFAULT 0 COMMENT '排序',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历标签';

-- 7. 人才库分组
CREATE TABLE IF NOT EXISTS `hr_talent_pool` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '分组名称',
  `parent_id` bigint DEFAULT 0 COMMENT '父级ID',
  `sort` int DEFAULT 0 COMMENT '排序',
  `remark` varchar(256) DEFAULT '' COMMENT '描述',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人才库分组';

-- 8. 跟进记录
CREATE TABLE IF NOT EXISTS `hr_resume_follow_up` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `type` tinyint DEFAULT 0 COMMENT '类型: 0备注 1状态变更 2面试记录 3标签变更',
  `content` text COMMENT '内容',
  `old_status` tinyint DEFAULT NULL COMMENT '旧状态',
  `new_status` tinyint DEFAULT NULL COMMENT '新状态',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历跟进记录';

-- 9. 面试记录
CREATE TABLE IF NOT EXISTS `hr_interview_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '简历ID',
  `round` int DEFAULT 1 COMMENT '面试轮次',
  `round_name` varchar(32) DEFAULT '' COMMENT '轮次名称',
  `interviewer_user_id` bigint DEFAULT NULL COMMENT '面试官用户ID',
  `interview_time` datetime DEFAULT NULL COMMENT '面试时间',
  `duration` int DEFAULT NULL COMMENT '时长（分钟）',
  `result` tinyint DEFAULT 0 COMMENT '结果: 0待反馈 1通过 2未通过 3待定',
  `evaluation` text COMMENT '面试评价',
  `score` int DEFAULT NULL COMMENT '综合评分（1-5）',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试记录';

-- 10. 入职审批
CREATE TABLE IF NOT EXISTS `hr_onboarding` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `resume_id` bigint NOT NULL COMMENT '关联简历ID',
  `name` varchar(64) DEFAULT '' COMMENT '候选人姓名',
  `dept_id` bigint DEFAULT NULL COMMENT '入职部门',
  `post_id` bigint DEFAULT NULL COMMENT '入职岗位',
  `entry_date` date DEFAULT NULL COMMENT '入职日期',
  `salary` int DEFAULT NULL COMMENT '薪资（元/月）',
  `remark` varchar(512) DEFAULT '' COMMENT '备注',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态: 0待审批 1审批中 2已通过 3已驳回',
  `process_instance_id` varchar(64) DEFAULT '' COMMENT 'BPM流程实例ID',
  `employee_id` bigint DEFAULT NULL COMMENT '审批通过后生成的员工ID',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  INDEX `idx_resume_id` (`resume_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入职审批';


-- =============================================
-- 简历库模块 — 菜单与权限
-- =============================================

-- 清理（防止重复执行）
DELETE FROM system_menu WHERE name IN (
    '简历管理',
    '简历列表', '简历查询', '简历创建', '简历编辑', '简历删除', '简历导入', '简历导出', '简历状态推进', '简历AI解析',
    '人才库', '人才库查询', '人才库创建', '人才库编辑', '人才库删除',
    '简历标签', '简历标签查询', '简历标签创建', '简历标签编辑', '简历标签删除',
    '面试记录创建', '面试记录编辑', '面试记录删除',
    '入职审批', '入职审批查询', '入职审批创建', '入职审批提交'
) AND deleted = 0;

-- 简历管理（一级目录，挂在 SHR 下）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('简历管理', '', 1, 8, (SELECT t.id FROM (SELECT id FROM system_menu WHERE path = '/hr' AND parent_id = 0 AND deleted = 0 LIMIT 1) t),
  'resume-manage', 'ep:document', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @resumeMenuParentId = LAST_INSERT_ID();

-- 简历列表（菜单页）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('简历列表', '', 2, 1, @resumeMenuParentId, 'list', 'ep:document-copy', 'hr/resume/index', 'HrResume', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @resumeMenuId = LAST_INSERT_ID();

-- 简历列表 — 按钮权限
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('简历查询',     'hr:resume:query',          3, 1,  @resumeMenuId, '', '', '', ''),
('简历创建',     'hr:resume:create',         3, 2,  @resumeMenuId, '', '', '', ''),
('简历编辑',     'hr:resume:update',         3, 3,  @resumeMenuId, '', '', '', ''),
('简历删除',     'hr:resume:delete',         3, 4,  @resumeMenuId, '', '', '', ''),
('简历导入',     'hr:resume:import',         3, 5,  @resumeMenuId, '', '', '', ''),
('简历导出',     'hr:resume:export',         3, 6,  @resumeMenuId, '', '', '', ''),
('简历状态推进', 'hr:resume:update-status',   3, 7,  @resumeMenuId, '', '', '', ''),
('简历AI解析',   'hr:resume:parse',          3, 8,  @resumeMenuId, '', '', '', ''),
('面试记录创建', 'hr:interview:create',       3, 9,  @resumeMenuId, '', '', '', ''),
('面试记录编辑', 'hr:interview:update',       3, 10, @resumeMenuId, '', '', '', ''),
('面试记录删除', 'hr:interview:delete',       3, 11, @resumeMenuId, '', '', '', ''),
('入职审批创建', 'hr:onboarding:create',      3, 12, @resumeMenuId, '', '', '', ''),
('入职审批提交', 'hr:onboarding:submit',      3, 13, @resumeMenuId, '', '', '', '');

-- 简历详情（隐藏路由）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('简历详情', '', 2, 2, @resumeMenuParentId, 'detail/:id', '', 'hr/resume/detail/index', 'HrResumeDetail', 0, b'0', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 人才库（菜单页）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('人才库', '', 2, 3, @resumeMenuParentId, 'talent-pool', 'ep:folder-opened', 'hr/resume/talentPool/index', 'HrTalentPool', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @poolMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('人才库查询', 'hr:talent-pool:query',   3, 1, @poolMenuId, '', '', '', ''),
('人才库创建', 'hr:talent-pool:create',  3, 2, @poolMenuId, '', '', '', ''),
('人才库编辑', 'hr:talent-pool:update',  3, 3, @poolMenuId, '', '', '', ''),
('人才库删除', 'hr:talent-pool:delete',  3, 4, @poolMenuId, '', '', '', '');

-- 简历标签（菜单页）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('简历标签', '', 2, 4, @resumeMenuParentId, 'tag', 'ep:price-tag', 'hr/resumeTag/index', 'HrResumeTag', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @tagMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('简历标签查询', 'hr:resume-tag:query',   3, 1, @tagMenuId, '', '', '', ''),
('简历标签创建', 'hr:resume-tag:create',  3, 2, @tagMenuId, '', '', '', ''),
('简历标签编辑', 'hr:resume-tag:update',  3, 3, @tagMenuId, '', '', '', ''),
('简历标签删除', 'hr:resume-tag:delete',  3, 4, @tagMenuId, '', '', '', '');

-- 入职审批（菜单页）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('入职审批', '', 2, 5, @resumeMenuParentId, 'onboarding', 'ep:finished', 'hr/resume/onboarding/index', 'HrOnboarding', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @onboardMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('入职审批查询', 'hr:onboarding:query',  3, 1, @onboardMenuId, '', '', '', '');


-- =============================================
-- 字典数据
-- =============================================

-- 简历来源
INSERT INTO system_dict_type(name, type, status, remark, creator, create_time, updater, update_time, deleted) VALUES
('简历来源', 'hr_resume_source', 0, '简历库-来源渠道', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_dict_data(sort, label, value, dict_type, status, creator, create_time, updater, update_time, deleted) VALUES
(0, '招聘网站', '0', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(1, '内部推荐', '1', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(2, '猎头',     '2', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(3, '校园招聘', '3', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(4, '公司官网', '4', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(5, '社交媒体', '5', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(6, '人才库激活','6', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(7, '主动搜寻', '7', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0'),
(8, '其他',     '8', 'hr_resume_source', 0, '1', NOW(), '1', NOW(), b'0');

-- 简历状态
INSERT INTO system_dict_type(name, type, status, remark, creator, create_time, updater, update_time, deleted) VALUES
('简历状态', 'hr_resume_status', 0, '简历库-简历状态', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_dict_data(sort, label, value, dict_type, status, color_type, creator, create_time, updater, update_time, deleted) VALUES
(0, '待筛选',   '0', 'hr_resume_status', 0, 'info',    '1', NOW(), '1', NOW(), b'0'),
(1, '筛选通过', '1', 'hr_resume_status', 0, 'primary', '1', NOW(), '1', NOW(), b'0'),
(2, '面试中',   '2', 'hr_resume_status', 0, 'warning', '1', NOW(), '1', NOW(), b'0'),
(3, '已发Offer','3', 'hr_resume_status', 0, 'success', '1', NOW(), '1', NOW(), b'0'),
(4, '已入职',   '4', 'hr_resume_status', 0, 'success', '1', NOW(), '1', NOW(), b'0'),
(5, '已淘汰',   '5', 'hr_resume_status', 0, 'danger',  '1', NOW(), '1', NOW(), b'0'),
(6, '人才库',   '6', 'hr_resume_status', 0, 'info',    '1', NOW(), '1', NOW(), b'0');

-- 面试结果
INSERT INTO system_dict_type(name, type, status, remark, creator, create_time, updater, update_time, deleted) VALUES
('面试结果', 'hr_interview_result', 0, '简历库-面试结果', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_dict_data(sort, label, value, dict_type, status, color_type, creator, create_time, updater, update_time, deleted) VALUES
(0, '待反馈', '0', 'hr_interview_result', 0, 'info',    '1', NOW(), '1', NOW(), b'0'),
(1, '通过',   '1', 'hr_interview_result', 0, 'success', '1', NOW(), '1', NOW(), b'0'),
(2, '未通过', '2', 'hr_interview_result', 0, 'danger',  '1', NOW(), '1', NOW(), b'0'),
(3, '待定',   '3', 'hr_interview_result', 0, 'warning', '1', NOW(), '1', NOW(), b'0');

-- 求职状态
INSERT INTO system_dict_type(name, type, status, remark, creator, create_time, updater, update_time, deleted) VALUES
('求职状态', 'hr_job_status', 0, '简历库-求职状态', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_dict_data(sort, label, value, dict_type, status, creator, create_time, updater, update_time, deleted) VALUES
(0, '在职',         '0', 'hr_job_status', 0, '1', NOW(), '1', NOW(), b'0'),
(1, '离职',         '1', 'hr_job_status', 0, '1', NOW(), '1', NOW(), b'0'),
(2, '在职看机会',   '2', 'hr_job_status', 0, '1', NOW(), '1', NOW(), b'0');

-- 学历（通用）
INSERT INTO system_dict_type(name, type, status, remark, creator, create_time, updater, update_time, deleted) VALUES
('学历', 'hr_education', 0, 'HR-学历（通用）', '1', NOW(), '1', NOW(), b'0');
INSERT INTO system_dict_data(sort, label, value, dict_type, status, creator, create_time, updater, update_time, deleted) VALUES
(1, '高中',   '1', 'hr_education', 0, '1', NOW(), '1', NOW(), b'0'),
(2, '大专',   '2', 'hr_education', 0, '1', NOW(), '1', NOW(), b'0'),
(3, '本科',   '3', 'hr_education', 0, '1', NOW(), '1', NOW(), b'0'),
(4, '硕士',   '4', 'hr_education', 0, '1', NOW(), '1', NOW(), b'0'),
(5, '博士',   '5', 'hr_education', 0, '1', NOW(), '1', NOW(), b'0');
