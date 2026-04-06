-- =============================================
-- 新模块字典类型和字典数据
-- =============================================

-- ========== 字典类型 ==========
INSERT INTO `system_dict_type` (`name`, `type`, `status`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
('HR 员工类型', 'hr_employee_type', 0, 'HR 员工类型（正式、试用、实习、外包）', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 员工状态', 'hr_employee_status', 0, 'HR 员工在职状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 员工学历', 'hr_employee_education', 0, 'HR 员工学历', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 薪资状态', 'hr_salary_status', 0, 'HR 月度薪资状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 培训状态', 'hr_training_status', 0, 'HR 培训计划状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 招聘状态', 'hr_recruitment_status', 0, 'HR 招聘需求状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 考核周期', 'hr_performance_period_type', 0, 'HR 绩效考核周期类型', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 考核方案状态', 'hr_performance_status', 0, 'HR 绩效方案状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('HR 异动类型', 'hr_transfer_type', 0, 'HR 员工异动类型', 'admin', NOW(), 'admin', NOW(), b'0'),
('CRM 经销商级别', 'crm_dealer_level', 0, 'CRM 经销商级别', 'admin', NOW(), 'admin', NOW(), b'0'),
('CRM 经销商状态', 'crm_dealer_status', 0, 'CRM 经销商状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('CRM 竞品事件类型', 'crm_competitor_event_type', 0, 'CRM 竞品动态事件类型', 'admin', NOW(), 'admin', NOW(), b'0'),
('CRM 注册证器械分类', 'crm_registration_cert_device_class', 0, 'CRM 医疗器械注册证分类', 'admin', NOW(), 'admin', NOW(), b'0'),
('CRM 注册证状态', 'crm_registration_cert_status', 0, 'CRM 注册证有效状态', 'admin', NOW(), 'admin', NOW(), b'0'),
('ERP 质量检验类型', 'erp_quality_inspection_type', 0, 'ERP 质量检验类型', 'admin', NOW(), 'admin', NOW(), b'0');

-- ========== 字典数据 ==========

-- HR 员工类型
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '正式', '1', 'hr_employee_type', 0, 'success', '', '正式员工', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '试用', '2', 'hr_employee_type', 0, 'warning', '', '试用期员工', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '实习', '3', 'hr_employee_type', 0, 'info', '', '实习生', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '外包', '4', 'hr_employee_type', 0, 'danger', '', '外包人员', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 员工状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '在职', '0', 'hr_employee_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '离职', '1', 'hr_employee_status', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 员工学历
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '高中', '1', 'hr_employee_education', 0, '', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '大专', '2', 'hr_employee_education', 0, '', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '本科', '3', 'hr_employee_education', 0, 'primary', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '硕士', '4', 'hr_employee_education', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(5, '博士', '5', 'hr_employee_education', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 薪资状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '计算中', '0', 'hr_salary_status', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '待审核', '1', 'hr_salary_status', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '已审核', '2', 'hr_salary_status', 0, 'primary', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '已发放', '3', 'hr_salary_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 培训状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '计划中', '0', 'hr_training_status', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '进行中', '1', 'hr_training_status', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '已完成', '2', 'hr_training_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '已取消', '3', 'hr_training_status', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 招聘状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '草稿', '0', 'hr_recruitment_status', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '审批中', '1', 'hr_recruitment_status', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '招聘中', '2', 'hr_recruitment_status', 0, 'primary', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '已完成', '3', 'hr_recruitment_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 考核周期
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '月度', '1', 'hr_performance_period_type', 0, '', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '季度', '2', 'hr_performance_period_type', 0, '', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '半年度', '3', 'hr_performance_period_type', 0, '', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '年度', '4', 'hr_performance_period_type', 0, '', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 考核方案状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '草稿', '0', 'hr_performance_status', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '启用', '1', 'hr_performance_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '停用', '2', 'hr_performance_status', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- HR 异动类型
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '晋升', '1', 'hr_transfer_type', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '降级', '2', 'hr_transfer_type', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '部门调动', '3', 'hr_transfer_type', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '岗位调整', '4', 'hr_transfer_type', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- CRM 经销商级别
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '总代', '1', 'crm_dealer_level', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '省代', '2', 'crm_dealer_level', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '市代', '3', 'crm_dealer_level', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- CRM 经销商状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '正常', '0', 'crm_dealer_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '冻结', '1', 'crm_dealer_status', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '终止', '2', 'crm_dealer_status', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- CRM 竞品事件类型
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '竞品入驻', '1', 'crm_competitor_event_type', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '竞品降价', '2', 'crm_competitor_event_type', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '竞品学术活动', '3', 'crm_competitor_event_type', 0, 'primary', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(4, '竞品中标', '4', 'crm_competitor_event_type', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(5, '其他', '5', 'crm_competitor_event_type', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- CRM 注册证器械分类
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '一类', '1', 'crm_registration_cert_device_class', 0, 'info', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '二类', '2', 'crm_registration_cert_device_class', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '三类', '3', 'crm_registration_cert_device_class', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- CRM 注册证状态
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '有效', '0', 'crm_registration_cert_status', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '即将过期', '1', 'crm_registration_cert_status', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '已过期', '2', 'crm_registration_cert_status', 0, 'danger', '', '', 'admin', NOW(), 'admin', NOW(), b'0');

-- ERP 质量检验类型
INSERT INTO `system_dict_data` (`sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`) VALUES
(1, '来料检验', '1', 'erp_quality_inspection_type', 0, 'primary', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(2, '过程检验', '2', 'erp_quality_inspection_type', 0, 'warning', '', '', 'admin', NOW(), 'admin', NOW(), b'0'),
(3, '成品检验', '3', 'erp_quality_inspection_type', 0, 'success', '', '', 'admin', NOW(), 'admin', NOW(), b'0');
