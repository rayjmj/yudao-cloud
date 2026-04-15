-- =============================================
-- 全量合并 SQL（可重复执行）
-- 生成时间：2026-04-01
-- =============================================
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
SET SQL_SAFE_UPDATES = 0;

-- ===================== 清理旧数据（幂等处理） =====================

-- 清理父级菜单（按依赖顺序：先删子级，再删父级，下面 DELETE 语句会处理子级）
DELETE FROM `system_menu` WHERE `name` = '合规与追溯' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '渠道管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '注册证管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'UDI追溯' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商资质' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '不良事件' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格政策' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '项目报备' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '学术营销' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '售后质量' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '佣金激励' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '生产管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '人事管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'OA行政' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '学术活动' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '试戴片管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师培训' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质量投诉' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品召回' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质检管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '检验模板' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质检单' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '发票管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '发票列表' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '发票查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '发票创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '发票更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '发票删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '开票申请' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '开票申请查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '开票申请创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '开票申请更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '开票申请删除' AND `deleted` = 0;
-- 注意：不要删除 SHR（path=/hr）一级菜单，人事管理和 OA 行政挂在其下

-- 清理菜单
DELETE FROM `system_menu` WHERE `name` = 'BOM修改' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'BOM创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'BOM删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'BOM导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'BOM查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'BOM物料清单' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'UDI追溯创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'UDI追溯删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'UDI追溯导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'UDI追溯更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = 'UDI追溯查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '不良事件创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '不良事件删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '不良事件导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '不良事件更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '不良事件查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品召回创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品召回删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品召回更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品召回查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品批次创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品批次删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品批次导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品批次更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品批次查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '产品批次管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '付款申请' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '付款申请创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '付款申请删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '付款申请更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '付款申请查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格政策创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格政策删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格政策导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格政策更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '价格政策查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师KOL创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师KOL删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师KOL更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师KOL查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师KOL管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师培训创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师培训删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师培训更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '医师培训查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '员工档案' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '员工档案创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '员工档案删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '员工档案更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '员工档案查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '固定资产' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '固定资产创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '固定资产删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '固定资产更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '固定资产查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '培训管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '培训管理创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '培训管理删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '培训管理更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '培训管理查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '学术活动创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '学术活动删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '学术活动更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '学术活动查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '客户科室创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '客户科室删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '客户科室更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '客户科室查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '客户科室管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '工单修改' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '工单创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '工单导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '工单查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '库位创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '库位删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '库位导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '库位更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '库位查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '库位管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '批次创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '批次删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '批次导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '批次更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '批次查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '招聘管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '招聘管理创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '招聘管理删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '招聘管理更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '招聘管理查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成明细' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成明细创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成明细删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成明细更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成明细查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成规则' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成规则创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成规则删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成规则更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '提成规则查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '检验模板' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '注册证创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '注册证删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '注册证导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '注册证更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '注册证查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '生产工单' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '用印管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '用印管理创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '用印管理删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '用印管理更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '用印管理查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章签署' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '电子签章撤回' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '竞品动态创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '竞品动态删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '竞品动态更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '竞品动态查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '竞品动态管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商资质创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商资质删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商资质导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商资质更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '经销商资质查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效方案' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效方案创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效方案删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效方案更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效方案查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效评分' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效评分创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效评分删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效评分更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '绩效评分查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '薪酬管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '薪酬管理创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '薪酬管理删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '薪酬管理更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '薪酬管理查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '证照管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '证照管理创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '证照管理删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '证照管理更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '证照管理查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '试戴片创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '试戴片删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '试戴片更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '试戴片查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质检单' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质量投诉创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质量投诉删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质量投诉更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '质量投诉查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '费用报销' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '费用报销创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '费用报销删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '费用报销更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '费用报销查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利政策' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利政策创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利政策删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利政策更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利政策查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利核算' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利核算创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利核算删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利核算更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '返利核算查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '销售目标' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '销售目标创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '销售目标删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '销售目标更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '销售目标查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '项目报备创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '项目报备删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '项目报备导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '项目报备更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '项目报备查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '领料修改' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '领料出库' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '领料创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '领料导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '领料查询' AND `deleted` = 0;

DELETE FROM `system_menu` WHERE `name` = '会计期间' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '会计科目' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '会计维度' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '凭证创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '凭证删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '凭证审批' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '凭证导出' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '凭证更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '凭证查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '分录查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '多账簿' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '总账分录' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '成本中心' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '成本中心创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '成本中心删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '成本中心更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '成本中心查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '执行结转' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '报表查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '拉取流水' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期初余额' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期初余额导入' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期初余额查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期末结转' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期间创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期间删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期间更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '期间查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '汇率创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '汇率删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '汇率更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '汇率查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '汇率管理' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '流水查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '渠道创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '渠道删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '渠道更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '渠道查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '科目创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '科目删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '科目更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '科目查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '税率创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '税率删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '税率更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '税率查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '税率模板' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '结转查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '维度创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '维度删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '维度更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '维度查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '记账凭证' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '财务报表' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '财务配置' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '账簿创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '账簿删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '账簿更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '账簿查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '转账创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '转账删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '转账指令' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '转账提交' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '转账更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '转账查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银企对账' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银企直连' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行流水' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行渠道' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行账户' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行账户创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行账户删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行账户更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '银行账户查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '预算创建' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '预算删除' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '预算审批' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '预算更新' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '预算查询' AND `deleted` = 0;
DELETE FROM `system_menu` WHERE `name` = '预算管理' AND `deleted` = 0;

-- 清理通知模板
DELETE FROM `system_notify_template` WHERE `code` IN ('batch_expiry_alert', 'budget_exceed_alert', 'certificate_expiry_alert', 'contract_expiry_alert', 'receivable_overdue_alert', 'stock_low_alert') AND `deleted` = 0;

-- 清理定时任务
DELETE FROM `infra_job` WHERE `handler_name` = 'businessAlertJob' AND `deleted` = 0;
DELETE FROM `infra_job` WHERE `handler_name` = 'contractOrderCompensationJob' AND `deleted` = 0;
DELETE FROM `infra_job` WHERE `handler_name` = 'costClosingJob' AND `deleted` = 0;
DELETE FROM `infra_job` WHERE `handler_name` = 'electronicSignRetryJob' AND `deleted` = 0;
DELETE FROM `infra_job` WHERE `handler_name` = 'productBatchExpiryWarningJob' AND `deleted` = 0;
DELETE FROM `infra_job` WHERE `handler_name` = 'purchaseRequirementJob' AND `deleted` = 0;
DELETE FROM `infra_job` WHERE `handler_name` = 'stockTransferSuggestionJob' AND `deleted` = 0;

-- ===== 来源: crm-attendance-integration.sql =====
-- CRM与考勤集成
-- 2026-03-31

-- 拜访记录表增加考勤关联

-- 商机表增加来源字段

-- ===== 来源: crm-compliance.sql =====
-- CRM 合规与追溯模块 - 建表 SQL
-- Phase 2 Step 2.3: 注册证管理 / UDI追溯 / 经销商资质 / 不良事件
-- ----------------------------
-- 1. 注册证管理
-- ----------------------------
DROP TABLE IF EXISTS `compliance_registration_cert`;
CREATE TABLE `compliance_registration_cert` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `cert_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '注册证编号',
  `cert_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '注册证名称',
  `device_class` tinyint NULL DEFAULT NULL COMMENT '医疗器械分类（1-一类 2-二类 3-三类）',
  `registrant` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '注册人/备案人',
  `manufacturer` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '生产企业',
  `valid_from` date NULL DEFAULT NULL COMMENT '有效期开始日期',
  `valid_to` date NULL DEFAULT NULL COMMENT '有效期截止日期',
  `scope` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '产品适用范围',
  `file_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '证书文件地址',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0-有效 1-即将过期 2-已过期）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_cert_no` (`cert_no`, `tenant_id`) USING BTREE COMMENT '注册证编号唯一索引',
  INDEX `idx_product_id` (`product_id`) USING BTREE COMMENT '产品编号索引',
  INDEX `idx_status` (`status`) USING BTREE COMMENT '状态索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'CRM 注册证管理';

-- ----------------------------
-- 2. UDI 追溯
-- ----------------------------
DROP TABLE IF EXISTS `compliance_udi_trace`;
CREATE TABLE `compliance_udi_trace` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `udi_code` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'UDI码',
  `batch_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '批次号',
  `serial_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '序列号',
  `manufacture_date` date NULL DEFAULT NULL COMMENT '生产日期',
  `expiry_date` date NULL DEFAULT NULL COMMENT '有效期至',
  `supplier_id` bigint NULL DEFAULT NULL COMMENT '供应商编号',
  `dealer_id` bigint NULL DEFAULT NULL COMMENT '经销商编号',
  `customer_id` bigint NULL DEFAULT NULL COMMENT '医院客户编号',
  `sale_order_id` bigint NULL DEFAULT NULL COMMENT '销售订单编号',
  `stock_out_id` bigint NULL DEFAULT NULL COMMENT '出库单编号',
  `trace_status` tinyint NOT NULL DEFAULT 1 COMMENT '追溯状态（1-在库 2-已出库 3-已到院 4-已召回）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_udi_code` (`udi_code`, `tenant_id`) USING BTREE COMMENT 'UDI码唯一索引',
  INDEX `idx_product_id` (`product_id`) USING BTREE COMMENT '产品编号索引',
  INDEX `idx_batch_no` (`batch_no`) USING BTREE COMMENT '批次号索引',
  INDEX `idx_customer_id` (`customer_id`) USING BTREE COMMENT '客户编号索引',
  INDEX `idx_trace_status` (`trace_status`) USING BTREE COMMENT '追溯状态索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'CRM UDI追溯';

-- ----------------------------
-- 3. 经销商资质
-- ----------------------------
DROP TABLE IF EXISTS `compliance_dealer_qualification`;
CREATE TABLE `compliance_dealer_qualification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `dealer_id` bigint NOT NULL COMMENT '经销商编号',
  `qual_type` tinyint NOT NULL COMMENT '资质类型（1-营业执照 2-经营许可证 3-GSP证书）',
  `qual_no` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '资质编号',
  `valid_from` date NULL DEFAULT NULL COMMENT '有效期开始日期',
  `valid_to` date NULL DEFAULT NULL COMMENT '有效期截止日期',
  `file_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '资质文件地址',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0-有效 1-即将过期 2-已过期）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_dealer_id` (`dealer_id`) USING BTREE COMMENT '经销商编号索引',
  INDEX `idx_qual_type_status` (`qual_type`, `status`) USING BTREE COMMENT '资质类型和状态联合索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'CRM 经销商资质';

-- ----------------------------
-- 4. 不良事件
-- ----------------------------
DROP TABLE IF EXISTS `compliance_adverse_event`;
CREATE TABLE `compliance_adverse_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键编号',
  `event_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '事件编号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `batch_no` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '批次号',
  `source_type` tinyint NULL DEFAULT NULL COMMENT '来源类型（1-经销商 2-医院）',
  `source_id` bigint NULL DEFAULT NULL COMMENT '来源编号',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '事件描述',
  `severity` tinyint NULL DEFAULT NULL COMMENT '严重程度（1-一般 2-严重 3-危急）',
  `process_instance_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '审批流程实例编号',
  `trigger_recall` bit(1) NULL DEFAULT b'0' COMMENT '是否触发召回',
  `nmpa_report_status` tinyint NOT NULL DEFAULT 0 COMMENT '国家药监局上报状态（0-未上报 1-已上报 2-反馈已收）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '审批状态（0-草稿 1-审批中 2-已通过 3-已驳回）',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_event_no` (`event_no`, `tenant_id`) USING BTREE COMMENT '事件编号唯一索引',
  INDEX `idx_product_id` (`product_id`) USING BTREE COMMENT '产品编号索引',
  INDEX `idx_severity` (`severity`) USING BTREE COMMENT '严重程度索引',
  INDEX `idx_nmpa_report_status` (`nmpa_report_status`) USING BTREE COMMENT 'NMPA上报状态索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'CRM 不良事件';

-- ----------------------------
-- 菜单 SQL（插入到系统菜单表）
-- 父菜单：CRM 合规与追溯（需要先确认 CRM 模块的顶级菜单 ID，此处假设父级为 CRM 菜单，示例 parentId=2320）
-- ----------------------------

-- 合规与追溯 父菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('合规与追溯', '', 1, 100, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = 'CRM 系统' AND deleted = 0 LIMIT 1) t), 'compliance', 'ep:document-checked', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 注册证管理 菜单
SET @compliance_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('注册证管理', '', 1, 1, @compliance_menu_id, 'registration-cert', 'ep:document', 'crm/compliance/registrationCert/index', 'CrmComplianceRegistrationCert', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @reg_cert_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('注册证查询', 'crm:compliance-registration-cert:query', 3, 1, @reg_cert_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('注册证创建', 'crm:compliance-registration-cert:create', 3, 2, @reg_cert_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('注册证更新', 'crm:compliance-registration-cert:update', 3, 3, @reg_cert_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('注册证删除', 'crm:compliance-registration-cert:delete', 3, 4, @reg_cert_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('注册证导出', 'crm:compliance-registration-cert:export', 3, 5, @reg_cert_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- UDI追溯 菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('UDI追溯', '', 1, 2, @compliance_menu_id, 'udi-trace', 'ep:link', 'crm/compliance/udiTrace/index', 'CrmComplianceUdiTrace', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @udi_trace_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('UDI追溯查询', 'crm:compliance-udi-trace:query', 3, 1, @udi_trace_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('UDI追溯创建', 'crm:compliance-udi-trace:create', 3, 2, @udi_trace_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('UDI追溯更新', 'crm:compliance-udi-trace:update', 3, 3, @udi_trace_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('UDI追溯删除', 'crm:compliance-udi-trace:delete', 3, 4, @udi_trace_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('UDI追溯导出', 'crm:compliance-udi-trace:export', 3, 5, @udi_trace_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 经销商资质 菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商资质', '', 1, 3, @compliance_menu_id, 'dealer-qualification', 'ep:medal', 'crm/compliance/dealerQualification/index', 'CrmComplianceDealerQualification', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @dealer_qual_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商资质查询', 'crm:compliance-dealer-qualification:query', 3, 1, @dealer_qual_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商资质创建', 'crm:compliance-dealer-qualification:create', 3, 2, @dealer_qual_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商资质更新', 'crm:compliance-dealer-qualification:update', 3, 3, @dealer_qual_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商资质删除', 'crm:compliance-dealer-qualification:delete', 3, 4, @dealer_qual_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商资质导出', 'crm:compliance-dealer-qualification:export', 3, 5, @dealer_qual_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 不良事件 菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('不良事件', '', 1, 4, @compliance_menu_id, 'adverse-event', 'ep:warning', 'crm/compliance/adverseEvent/index', 'CrmComplianceAdverseEvent', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @adverse_event_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('不良事件查询', 'crm:compliance-adverse-event:query', 3, 1, @adverse_event_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('不良事件创建', 'crm:compliance-adverse-event:create', 3, 2, @adverse_event_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('不良事件更新', 'crm:compliance-adverse-event:update', 3, 3, @adverse_event_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('不良事件删除', 'crm:compliance-adverse-event:delete', 3, 4, @adverse_event_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('不良事件导出', 'crm:compliance-adverse-event:export', 3, 5, @adverse_event_menu_id, '', '', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: crm-contract-sign-fields.sql =====
-- CRM 合同表新增电子签署字段

-- ===== 来源: crm-dealer.sql =====
-- =============================================
-- CRM 渠道管理（经销商 / 价格政策 / 项目报备）DDL
-- Phase 2: Step 2.1
-- =============================================

-- ----------------------------
-- 经销商表
-- ----------------------------
DROP TABLE IF EXISTS `crm_dealer`;
CREATE TABLE `crm_dealer` (
  `id`                  bigint       NOT NULL AUTO_INCREMENT COMMENT '经销商编号',
  `name`                varchar(128) NOT NULL COMMENT '经销商名称',
  `dealer_no`           varchar(64)  NOT NULL COMMENT '经销商编号（唯一业务编号）',
  `level`               tinyint      DEFAULT NULL COMMENT '经销商级别：1-总代 2-省代 3-市代',
  `parent_id`           bigint       DEFAULT NULL COMMENT '上级经销商编号',
  `region_ids`          varchar(512) DEFAULT NULL COMMENT '覆盖区域编号列表（JSON 字符串）',
  `contact_person`      varchar(64)  DEFAULT NULL COMMENT '联系人',
  `mobile`              varchar(20)  DEFAULT NULL COMMENT '手机号',
  `license_no`          varchar(64)  DEFAULT NULL COMMENT '营业执照编号',
  `license_expire_date` date         DEFAULT NULL COMMENT '营业执照到期日期',
  `status`              tinyint      NOT NULL DEFAULT '0' COMMENT '状态：0-正常 1-冻结 2-终止',
  `remark`              varchar(512) DEFAULT NULL COMMENT '备注',
  `credit_limit`        decimal(24,6) DEFAULT NULL COMMENT '信用额度',
  `payment_terms`       int          DEFAULT NULL COMMENT '账期天数',
  `creator`             varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`         datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`             varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`         datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`             bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`           bigint       NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dealer_no` (`dealer_no`, `tenant_id`, `deleted`),
  KEY `idx_level` (`level`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CRM 经销商表';

-- ----------------------------
-- 经销商价格政策表
-- ----------------------------
DROP TABLE IF EXISTS `crm_dealer_price_policy`;
CREATE TABLE `crm_dealer_price_policy` (
  `id`              bigint         NOT NULL AUTO_INCREMENT COMMENT '价格政策编号',
  `dealer_id`       bigint         NOT NULL COMMENT '经销商编号',
  `product_id`      bigint         NOT NULL COMMENT '产品编号',
  `dealer_price`    decimal(20, 2) NOT NULL COMMENT '经销商价格（元）',
  `rebate_percent`  decimal(10, 2) DEFAULT NULL COMMENT '返点比例（%）',
  `effective_date`  date           DEFAULT NULL COMMENT '生效日期',
  `expiry_date`     date           DEFAULT NULL COMMENT '到期日期',
  `creator`         varchar(64)    DEFAULT '' COMMENT '创建者',
  `create_time`     datetime       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`         varchar(64)    DEFAULT '' COMMENT '更新者',
  `update_time`     datetime       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`         bit(1)         NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`       bigint         NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_dealer_id` (`dealer_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_expiry_date` (`expiry_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CRM 经销商价格政策表';

-- ----------------------------
-- 项目报备表
-- ----------------------------
DROP TABLE IF EXISTS `crm_dealer_project_filing`;
CREATE TABLE `crm_dealer_project_filing` (
  `id`                 bigint      NOT NULL AUTO_INCREMENT COMMENT '报备编号',
  `dealer_id`          bigint      NOT NULL COMMENT '经销商编号',
  `customer_id`        bigint      NOT NULL COMMENT '客户编号',
  `product_id`         bigint      NOT NULL COMMENT '产品编号',
  `filing_no`          varchar(64) DEFAULT NULL COMMENT '报备单编号（唯一业务编号）',
  `status`             tinyint     NOT NULL DEFAULT '0' COMMENT '报备状态：0-待审 1-已通过 2-已驳回 3-已过期',
  `protect_end_date`   date        DEFAULT NULL COMMENT '保护截止日期',
  `process_instance_id` varchar(64) DEFAULT NULL COMMENT '工作流编号',
  `audit_status`       tinyint     DEFAULT NULL COMMENT '审批状态',
  `remark`             varchar(512) DEFAULT NULL COMMENT '备注',
  `creator`            varchar(64)  DEFAULT '' COMMENT '创建者',
  `create_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater`            varchar(64)  DEFAULT '' COMMENT '更新者',
  `update_time`        datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`            bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id`          bigint       NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_filing_no` (`filing_no`, `tenant_id`, `deleted`),
  KEY `idx_dealer_id` (`dealer_id`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_status` (`status`),
  KEY `idx_protect_end_date` (`protect_end_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CRM 项目报备表';

-- =============================================
-- 菜单 SQL（CRM 渠道管理）
-- =============================================

-- 渠道管理父菜单（挂在 CRM 模块下，假设 CRM 根菜单 ID 为 2010）
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('渠道管理', '', 1, 30, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = 'CRM 系统' AND deleted = 0 LIMIT 1) t), 'channel', 'ep:share', NULL, NULL, 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

-- 经销商管理菜单
SET @channel_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商管理', '', 1, 1, @channel_menu_id, 'dealer', 'ep:avatar', 'crm/dealer/index', 'CrmDealer', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

SET @dealer_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('经销商查询', 'crm:dealer:query', 3, 1, @dealer_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('经销商创建', 'crm:dealer:create', 3, 2, @dealer_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('经销商更新', 'crm:dealer:update', 3, 3, @dealer_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('经销商删除', 'crm:dealer:delete', 3, 4, @dealer_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('经销商导出', 'crm:dealer:export', 3, 5, @dealer_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

-- 经销商价格政策菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('价格政策', '', 1, 2, @channel_menu_id, 'dealer-price-policy', 'ep:price-tag', 'crm/dealer/pricePolicy/index', 'CrmDealerPricePolicy', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

SET @policy_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('价格政策查询', 'crm:dealer-price-policy:query', 3, 1, @policy_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('价格政策创建', 'crm:dealer-price-policy:create', 3, 2, @policy_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('价格政策更新', 'crm:dealer-price-policy:update', 3, 3, @policy_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('价格政策删除', 'crm:dealer-price-policy:delete', 3, 4, @policy_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('价格政策导出', 'crm:dealer-price-policy:export', 3, 5, @policy_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

-- 项目报备菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('项目报备', '', 1, 3, @channel_menu_id, 'dealer-project-filing', 'ep:folder-opened', 'crm/dealer/projectFiling/index', 'CrmDealerProjectFiling', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

SET @filing_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('项目报备查询', 'crm:dealer-filing:query', 3, 1, @filing_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('项目报备创建', 'crm:dealer-filing:create', 3, 2, @filing_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('项目报备更新', 'crm:dealer-filing:update', 3, 3, @filing_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('项目报备删除', 'crm:dealer-filing:delete', 3, 4, @filing_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0'),
       ('项目报备导出', 'crm:dealer-filing:export', 3, 5, @filing_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), b'0');

-- ===== 来源: crm-hospital.sql =====
-- ========================================================
-- CRM 医院/视光中心管理模块 DDL
-- Phase 2 Step 2.2
-- ========================================================

-- --------------------------------------------------------
-- 1. 扩展 crm_customer 表（医院/视光中心相关字段）
-- --------------------------------------------------------

-- --------------------------------------------------------
-- 2. 创建 crm_customer_department（客户科室）表
-- --------------------------------------------------------
DROP TABLE IF EXISTS `crm_customer_department`;
CREATE TABLE `crm_customer_department`
(
    `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `customer_id`      BIGINT       NOT NULL COMMENT '客户编号',
    `name`             VARCHAR(100) NOT NULL COMMENT '科室名称',
    `contact_person`   VARCHAR(50)  NULL COMMENT '联系人',
    `contact_mobile`   VARCHAR(20)  NULL COMMENT '联系电话',
    `installed_devices` TEXT        NULL COMMENT '已安装设备信息（JSON格式）',
    `competitor_info`  TEXT         NULL COMMENT '竞品信息（JSON格式）',
    `remark`           VARCHAR(500) NULL COMMENT '备注',
    -- BaseDO 公共字段
    `creator`          VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`          VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '更新者',
    `update_time`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`          BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`        BIGINT       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_customer_id` (`customer_id`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = 'CRM 客户科室';

-- --------------------------------------------------------
-- 3. 创建 crm_doctor（医师/KOL）表
-- --------------------------------------------------------
DROP TABLE IF EXISTS `crm_doctor`;
CREATE TABLE `crm_doctor`
(
    `id`                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `customer_id`         BIGINT       NOT NULL COMMENT '客户编号',
    `department_id`       BIGINT       NULL COMMENT '所属科室编号',
    `name`                VARCHAR(50)  NOT NULL COMMENT '医师姓名',
    `title`               VARCHAR(50)  NULL COMMENT '职称（如：主任医师、副主任医师等）',
    `specialty`           VARCHAR(200) NULL COMMENT '专业方向',
    `kol_level`           TINYINT      NULL COMMENT 'KOL级别：1-国家级 2-省级 3-区域级 4-普通',
    `academic_info`       TEXT         NULL COMMENT '学术信息（发表论文、参会等）',
    `training_certified`  BIT(1)       NULL COMMENT '是否完成培训认证',
    `remark`              VARCHAR(500) NULL COMMENT '备注',
    -- BaseDO 公共字段
    `creator`             VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`             VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '更新者',
    `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`             BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`           BIGINT       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_customer_id` (`customer_id`),
    INDEX `idx_department_id` (`department_id`),
    INDEX `idx_kol_level` (`kol_level`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = 'CRM 医师/KOL';

-- --------------------------------------------------------
-- 4. 创建 crm_competitor_record（竞品动态）表
-- --------------------------------------------------------
DROP TABLE IF EXISTS `crm_competitor_record`;
CREATE TABLE `crm_competitor_record`
(
    `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '编号',
    `customer_id`       BIGINT       NOT NULL COMMENT '客户编号',
    `department_id`     BIGINT       NULL COMMENT '科室编号',
    `competitor_brand`  VARCHAR(100) NULL COMMENT '竞品品牌',
    `competitor_product` VARCHAR(200) NULL COMMENT '竞品产品名称',
    `event_type`        TINYINT      NOT NULL COMMENT '事件类型：1-竞品入驻 2-竞品降价 3-竞品学术活动 4-竞品中标 5-其他',
    `content`           TEXT         NOT NULL COMMENT '事件内容详情',
    `record_date`       DATE         NULL COMMENT '记录日期',
    `recorder_id`       BIGINT       NULL COMMENT '记录人用户编号',
    -- BaseDO 公共字段
    `creator`           VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '创建者',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '更新者',
    `update_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           BIT(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         BIGINT       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    INDEX `idx_customer_id` (`customer_id`),
    INDEX `idx_department_id` (`department_id`),
    INDEX `idx_event_type` (`event_type`),
    INDEX `idx_record_date` (`record_date`)
) ENGINE = InnoDB
  AUTO_INCREMENT = 1
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
    COMMENT = 'CRM 竞品动态';

-- --------------------------------------------------------
-- 5. 菜单 SQL（插入到 system_menu 表）
-- --------------------------------------------------------
-- 注意：parent_id 需根据实际 CRM 父菜单编号调整

-- 客户科室管理菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`,
                            `path`, `icon`, `component`, `component_name`,
                            `status`, `visible`, `keep_alive`, `always_show`,
                            `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('客户科室管理', '', 2, 10, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '客户管理' AND deleted = 0 LIMIT 1) t),
        'customer-department', 'ep:office-building', 'crm/customer/department/index', 'CrmCustomerDepartment',
        0, 1, 1, 1,
        '1', NOW(), '1', NOW(), 0);

SET @dept_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    ('客户科室查询', 'crm:customer-department:query',  3, 1, @dept_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('客户科室创建', 'crm:customer-department:create', 3, 2, @dept_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('客户科室更新', 'crm:customer-department:update', 3, 3, @dept_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('客户科室删除', 'crm:customer-department:delete', 3, 4, @dept_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 医师/KOL 管理菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`,
                            `path`, `icon`, `component`, `component_name`,
                            `status`, `visible`, `keep_alive`, `always_show`,
                            `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('医师KOL管理', '', 2, 11, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '客户管理' AND deleted = 0 LIMIT 1) t),
        'doctor', 'ep:user', 'crm/doctor/index', 'CrmDoctor',
        0, 1, 1, 1,
        '1', NOW(), '1', NOW(), 0);

SET @doctor_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    ('医师KOL查询', 'crm:doctor:query',  3, 1, @doctor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('医师KOL创建', 'crm:doctor:create', 3, 2, @doctor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('医师KOL更新', 'crm:doctor:update', 3, 3, @doctor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('医师KOL删除', 'crm:doctor:delete', 3, 4, @doctor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- 竞品动态管理菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`,
                            `path`, `icon`, `component`, `component_name`,
                            `status`, `visible`, `keep_alive`, `always_show`,
                            `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('竞品动态管理', '', 2, 12, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '客户管理' AND deleted = 0 LIMIT 1) t),
        'competitor-record', 'ep:data-analysis', 'crm/competitor/index', 'CrmCompetitorRecord',
        0, 1, 1, 1,
        '1', NOW(), '1', NOW(), 0);

SET @competitor_menu_id = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES
    ('竞品动态查询', 'crm:competitor-record:query',  3, 1, @competitor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('竞品动态创建', 'crm:competitor-record:create', 3, 2, @competitor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('竞品动态更新', 'crm:competitor-record:update', 3, 3, @competitor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
    ('竞品动态删除', 'crm:competitor-record:delete', 3, 4, @competitor_menu_id, '', '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: crm-customer-credit.sql =====
-- CRM 客户表新增信用额度字段

-- ===== 来源: crm-phase3-marketing-quality.sql =====
-- =============================================
-- Phase 3: 学术营销 + 售后质量 DDL
-- =============================================

-- 学术会议/活动
DROP TABLE IF EXISTS `marketing_academic_event`;
CREATE TABLE `marketing_academic_event` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(200) NOT NULL COMMENT '活动名称',
  `event_type` tinyint NOT NULL COMMENT '类型：1-全国年会 2-区域沙龙 3-科室会 4-手术演示',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-筹备中 1-进行中 2-已结束 3-已取消',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `location` varchar(500) DEFAULT NULL COMMENT '地点',
  `budget_amount` decimal(14,2) DEFAULT NULL COMMENT '预算金额',
  `budget_id` bigint DEFAULT NULL COMMENT '关联ERP预算',
  `actual_cost` decimal(14,2) DEFAULT NULL COMMENT '实际费用',
  `owner_user_id` bigint DEFAULT NULL COMMENT '负责人',
  `process_instance_id` varchar(64) DEFAULT NULL COMMENT '费用审批BPM流程',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `account_id` bigint DEFAULT NULL COMMENT '费用科目（ERP科目编号）',
  `journal_entry_id` bigint DEFAULT NULL COMMENT 'ERP记账凭证编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='学术会议/活动';

-- 参会人员
DROP TABLE IF EXISTS `marketing_event_participant`;
CREATE TABLE `marketing_event_participant` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `event_id` bigint NOT NULL COMMENT '活动编号',
  `doctor_id` bigint NOT NULL COMMENT '医师编号',
  `invite_status` tinyint NOT NULL DEFAULT 0 COMMENT '邀请状态：0-已邀请 1-已确认 2-已拒绝',
  `check_in_status` tinyint NOT NULL DEFAULT 0 COMMENT '签到状态：0-未签到 1-已签到',
  `check_in_time` datetime DEFAULT NULL COMMENT '签到时间',
  `follow_up_created` bit(1) NOT NULL DEFAULT b'0' COMMENT '会后跟进任务是否已生成',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_event_id` (`event_id`)
) ENGINE=InnoDB COMMENT='参会人员';

-- 试戴片/样品库存
DROP TABLE IF EXISTS `marketing_demo_stock`;
CREATE TABLE `marketing_demo_stock` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `spec_params` varchar(500) DEFAULT NULL COMMENT '参数规格（BC/DIA/Power，JSON）',
  `quantity` int NOT NULL DEFAULT 0 COMMENT '数量',
  `location_type` tinyint NOT NULL DEFAULT 1 COMMENT '存放位置类型：1-公司 2-已铺到医院',
  `customer_id` bigint DEFAULT NULL COMMENT '铺货到的医院',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB COMMENT='试戴片/样品库存';

-- 样品铺货/借出记录
DROP TABLE IF EXISTS `marketing_demo_record`;
CREATE TABLE `marketing_demo_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `demo_stock_id` bigint NOT NULL COMMENT '样品库存编号',
  `customer_id` bigint DEFAULT NULL COMMENT '医院',
  `doctor_id` bigint DEFAULT NULL COMMENT '医师',
  `lend_date` date DEFAULT NULL COMMENT '铺货/借出日期',
  `return_date` date DEFAULT NULL COMMENT '归还日期',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-在用 1-已归还 2-已转采购 3-遗失',
  `process_instance_id` varchar(64) DEFAULT NULL COMMENT '补货申请BPM流程',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_demo_stock_id` (`demo_stock_id`)
) ENGINE=InnoDB COMMENT='样品铺货/借出记录';

-- 医师培训
DROP TABLE IF EXISTS `marketing_training`;
CREATE TABLE `marketing_training` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(200) NOT NULL COMMENT '培训课程名称',
  `training_type` tinyint DEFAULT NULL COMMENT '类型：1-OK镜验配 2-RGP验配 3-护理指导 4-其他',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `location` varchar(500) DEFAULT NULL COMMENT '地点',
  `budget_amount` decimal(14,2) DEFAULT NULL COMMENT '培训费用',
  `owner_user_id` bigint DEFAULT NULL COMMENT '负责人',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='医师培训';

-- 培训记录
DROP TABLE IF EXISTS `marketing_training_record`;
CREATE TABLE `marketing_training_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `training_id` bigint NOT NULL COMMENT '培训编号',
  `doctor_id` bigint NOT NULL COMMENT '医师编号',
  `exam_result` tinyint DEFAULT 0 COMMENT '考核结果：0-未参考 1-通过 2-未通过',
  `certified` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否授予验配资格',
  `cert_no` varchar(64) DEFAULT NULL COMMENT '认证编号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_training_id` (`training_id`)
) ENGINE=InnoDB COMMENT='培训记录';

-- 质量投诉
DROP TABLE IF EXISTS `service_quality_complaint`;
CREATE TABLE `service_quality_complaint` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `complaint_no` varchar(64) NOT NULL COMMENT '投诉编号',
  `source_type` tinyint NOT NULL COMMENT '来源：1-经销商 2-医院',
  `source_id` bigint DEFAULT NULL COMMENT '来源ID',
  `product_id` bigint DEFAULT NULL COMMENT '产品编号',
  `batch_no` varchar(64) DEFAULT NULL COMMENT '批次号',
  `complaint_type` tinyint NOT NULL COMMENT '类型：1-产品质量 2-包装问题 3-运输损坏',
  `description` text COMMENT '问题描述',
  `file_urls` varchar(2000) DEFAULT NULL COMMENT '图片/附件（JSON）',
  `process_instance_id` varchar(64) DEFAULT NULL COMMENT 'BPM处理流程',
  `handle_result` tinyint DEFAULT NULL COMMENT '处理结果：1-换货 2-退款 3-赔偿 4-无效投诉',
  `erp_return_id` bigint DEFAULT NULL COMMENT '关联ERP退货单',
  `erp_payment_id` bigint DEFAULT NULL COMMENT '关联ERP赔偿付款单',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已关闭',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_complaint_no` (`complaint_no`)
) ENGINE=InnoDB COMMENT='质量投诉';

-- 产品召回
DROP TABLE IF EXISTS `service_product_recall`;
CREATE TABLE `service_product_recall` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `recall_no` varchar(64) NOT NULL COMMENT '召回编号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `batch_no` varchar(64) NOT NULL COMMENT '召回批次',
  `reason` text NOT NULL COMMENT '召回原因',
  `adverse_event_id` bigint DEFAULT NULL COMMENT '关联不良事件',
  `affected_dealer_ids` varchar(2000) DEFAULT NULL COMMENT '涉及经销商（JSON）',
  `affected_customer_ids` varchar(2000) DEFAULT NULL COMMENT '涉及医院（JSON）',
  `notify_status` tinyint NOT NULL DEFAULT 0 COMMENT '通知状态：0-未通知 1-已通知',
  `recall_count` int DEFAULT 0 COMMENT '应回收数量',
  `returned_count` int DEFAULT 0 COMMENT '已回收数量',
  `return_rate` decimal(5,2) DEFAULT 0 COMMENT '回收率',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-进行中 1-已完成',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_recall_no` (`recall_no`)
) ENGINE=InnoDB COMMENT='产品召回';

-- 菜单数据
-- 学术营销一级菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('学术营销', '', 1, 50, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = 'CRM 系统' AND deleted = 0 LIMIT 1) t), 'marketing', 'ep:collection', NULL, 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @marketingMenuId = LAST_INSERT_ID();

-- 学术活动
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('学术活动', '', 2, 1, @marketingMenuId, 'academic-event', 'ep:calendar', 'crm/marketing/academicEvent/index', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @academicEventMenuId = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('学术活动查询', 'crm:academic-event:query', 3, 1, @academicEventMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('学术活动创建', 'crm:academic-event:create', 3, 2, @academicEventMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('学术活动更新', 'crm:academic-event:update', 3, 3, @academicEventMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('学术活动删除', 'crm:academic-event:delete', 3, 4, @academicEventMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);

-- 试戴片管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('试戴片管理', '', 2, 2, @marketingMenuId, 'demo-stock', 'ep:box', 'crm/marketing/demoStock/index', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @demoStockMenuId = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('试戴片查询', 'crm:demo-stock:query', 3, 1, @demoStockMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('试戴片创建', 'crm:demo-stock:create', 3, 2, @demoStockMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('试戴片更新', 'crm:demo-stock:update', 3, 3, @demoStockMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('试戴片删除', 'crm:demo-stock:delete', 3, 4, @demoStockMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);

-- 医师培训
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('医师培训', '', 2, 3, @marketingMenuId, 'training', 'ep:reading', 'crm/marketing/training/index', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @trainingMenuId = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('医师培训查询', 'crm:training:query', 3, 1, @trainingMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('医师培训创建', 'crm:training:create', 3, 2, @trainingMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('医师培训更新', 'crm:training:update', 3, 3, @trainingMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('医师培训删除', 'crm:training:delete', 3, 4, @trainingMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);

-- 售后质量一级菜单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('售后质量', '', 1, 55, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = 'CRM 系统' AND deleted = 0 LIMIT 1) t), 'service-quality', 'ep:warning-filled', NULL, 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @serviceQualityMenuId = LAST_INSERT_ID();

-- 质量投诉
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('质量投诉', '', 2, 1, @serviceQualityMenuId, 'quality-complaint', 'ep:document', 'crm/serviceQuality/complaint/index', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @qualityComplaintMenuId = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('质量投诉查询', 'crm:quality-complaint:query', 3, 1, @qualityComplaintMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('质量投诉创建', 'crm:quality-complaint:create', 3, 2, @qualityComplaintMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('质量投诉更新', 'crm:quality-complaint:update', 3, 3, @qualityComplaintMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('质量投诉删除', 'crm:quality-complaint:delete', 3, 4, @qualityComplaintMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);

-- 产品召回
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('产品召回', '', 2, 2, @serviceQualityMenuId, 'product-recall', 'ep:refresh-left', 'crm/serviceQuality/recall/index', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);
SET @productRecallMenuId = LAST_INSERT_ID();
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('产品召回查询', 'crm:product-recall:query', 3, 1, @productRecallMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('产品召回创建', 'crm:product-recall:create', 3, 2, @productRecallMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('产品召回更新', 'crm:product-recall:update', 3, 3, @productRecallMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0),
       ('产品召回删除', 'crm:product-recall:delete', 3, 4, @productRecallMenuId, '', '', '', 0, true, true, true, 'admin', NOW(), 'admin', NOW(), 0);

-- ===== 来源: crm-phase4-incentive.sql =====
-- =============================================
-- Phase 4: 佣金激励模块
-- =============================================

-- 销售目标表
DROP TABLE IF EXISTS `incentive_sales_target`;
CREATE TABLE `incentive_sales_target` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dimension_type`  tinyint      NOT NULL COMMENT '维度类型：1-公司 2-大区 3-个人 4-经销商',
    `dimension_id`    bigint       NULL     DEFAULT NULL COMMENT '维度ID（大区ID/用户ID/经销商ID）',
    `product_line`    tinyint      NOT NULL DEFAULT 0 COMMENT '产品线：0-全部 1-OK镜 2-RGP 3-护理液',
    `period_type`     tinyint      NOT NULL COMMENT '周期类型：1-年度 2-季度 3-月度',
    `period_value`    varchar(20)  NOT NULL COMMENT '周期值（如2026、2026-Q1、2026-03）',
    `target_amount`   decimal(14,2) NOT NULL DEFAULT 0 COMMENT '目标金额',
    `actual_amount`   decimal(14,2) NOT NULL DEFAULT 0 COMMENT '实际金额',
    `completion_rate`  decimal(6,2) NOT NULL DEFAULT 0 COMMENT '完成率（%）',
    `remark`          varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售目标';

-- 提成规则表
DROP TABLE IF EXISTS `incentive_commission_rule`;
CREATE TABLE `incentive_commission_rule` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`            varchar(200) NOT NULL COMMENT '规则名称',
    `apply_post_ids`  json         NULL     DEFAULT NULL COMMENT '适用岗位ID列表',
    `ladder_rules`    json         NULL     DEFAULT NULL COMMENT '阶梯规则（JSON: [{min,max,rate}]）',
    `base_type`       tinyint      NOT NULL DEFAULT 1 COMMENT '基数类型：1-按回款 2-按出货',
    `effective_date`  date         NULL     DEFAULT NULL COMMENT '生效日期',
    `expiry_date`     date         NULL     DEFAULT NULL COMMENT '失效日期',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-禁用',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提成规则';

-- 提成明细表
DROP TABLE IF EXISTS `incentive_commission_record`;
CREATE TABLE `incentive_commission_record` (
    `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`           bigint        NOT NULL COMMENT '员工ID',
    `period_value`      varchar(20)   NOT NULL COMMENT '周期值（如2026-03）',
    `rule_id`           bigint        NULL     DEFAULT NULL COMMENT '提成规则ID',
    `base_amount`       decimal(14,2) NOT NULL DEFAULT 0 COMMENT '基数金额',
    `commission_amount` decimal(14,2) NOT NULL DEFAULT 0 COMMENT '提成金额',
    `process_instance_id` varchar(64) NULL     DEFAULT NULL COMMENT '审批流程实例ID',
    `audit_status`      tinyint       NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核 1-审核中 2-已通过 3-已驳回',
    `payment_id`        bigint        NULL     DEFAULT NULL COMMENT '付款单ID',
    `payment_status`    tinyint       NOT NULL DEFAULT 0 COMMENT '发放状态：0-未发放 1-已发放',
    `creator`           varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提成明细';

-- 经销商返利政策表
DROP TABLE IF EXISTS `incentive_dealer_rebate_policy`;
CREATE TABLE `incentive_dealer_rebate_policy` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`            varchar(200) NOT NULL COMMENT '政策名称',
    `dealer_id`       bigint       NULL     DEFAULT NULL COMMENT '经销商ID（空=通用）',
    `dealer_level`    varchar(50)  NULL     DEFAULT NULL COMMENT '经销商级别',
    `rebate_type`     tinyint      NOT NULL COMMENT '返利类型：1-年返 2-季返 3-达量奖',
    `ladder_rules`    json         NULL     DEFAULT NULL COMMENT '阶梯规则（JSON: [{min,max,rate}]）',
    `effective_date`  date         NULL     DEFAULT NULL COMMENT '生效日期',
    `expiry_date`     date         NULL     DEFAULT NULL COMMENT '失效日期',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-禁用',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='经销商返利政策';

-- 经销商返利核算表
DROP TABLE IF EXISTS `incentive_dealer_rebate_record`;
CREATE TABLE `incentive_dealer_rebate_record` (
    `id`                  bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dealer_id`           bigint        NOT NULL COMMENT '经销商ID',
    `policy_id`           bigint        NULL     DEFAULT NULL COMMENT '返利政策ID',
    `period_value`        varchar(20)   NOT NULL COMMENT '周期值（如2026、2026-Q1）',
    `purchase_amount`     decimal(14,2) NOT NULL DEFAULT 0 COMMENT '采购金额',
    `rebate_amount`       decimal(14,2) NOT NULL DEFAULT 0 COMMENT '返利金额',
    `process_instance_id` varchar(64)   NULL     DEFAULT NULL COMMENT '审批流程实例ID',
    `audit_status`        tinyint       NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核 1-审核中 2-已通过 3-已驳回',
    `settle_type`         tinyint       NOT NULL DEFAULT 1 COMMENT '结算方式：1-现金 2-抵扣货款',
    `payment_id`          bigint        NULL     DEFAULT NULL COMMENT '付款单ID',
    `creator`             varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`         datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`             varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`         datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`             bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`           bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='经销商返利核算';

-- 菜单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('佣金激励', '', 1, 0, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = 'CRM 系统' AND deleted = 0 LIMIT 1) t), 'incentive', 'ep:money', '', '');

-- 获取佣金激励菜单ID
SET @incentiveMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('销售目标', '', 2, 1, @incentiveMenuId, 'sales-target', 'ep:aim', 'crm/incentive/salesTarget/index', 'CrmSalesTarget');
SET @salesTargetMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('销售目标查询', 'crm:incentive:query', 3, 1, @salesTargetMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('销售目标创建', 'crm:incentive:create', 3, 2, @salesTargetMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('销售目标更新', 'crm:incentive:update', 3, 3, @salesTargetMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('销售目标删除', 'crm:incentive:delete', 3, 4, @salesTargetMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('提成规则', '', 2, 2, @incentiveMenuId, 'commission-rule', 'ep:document', 'crm/incentive/commissionRule/index', 'CrmCommissionRule');
SET @commissionRuleMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成规则查询', 'crm:incentive:query', 3, 1, @commissionRuleMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成规则创建', 'crm:incentive:create', 3, 2, @commissionRuleMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成规则更新', 'crm:incentive:update', 3, 3, @commissionRuleMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成规则删除', 'crm:incentive:delete', 3, 4, @commissionRuleMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('提成明细', '', 2, 3, @incentiveMenuId, 'commission-record', 'ep:tickets', 'crm/incentive/commissionRecord/index', 'CrmCommissionRecord');
SET @commissionRecordMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成明细查询', 'crm:incentive:query', 3, 1, @commissionRecordMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成明细创建', 'crm:incentive:create', 3, 2, @commissionRecordMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成明细更新', 'crm:incentive:update', 3, 3, @commissionRecordMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('提成明细删除', 'crm:incentive:delete', 3, 4, @commissionRecordMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('返利政策', '', 2, 4, @incentiveMenuId, 'rebate-policy', 'ep:price-tag', 'crm/incentive/rebatePolicy/index', 'CrmRebatePolicy');
SET @rebatePolicyMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利政策查询', 'crm:incentive:query', 3, 1, @rebatePolicyMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利政策创建', 'crm:incentive:create', 3, 2, @rebatePolicyMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利政策更新', 'crm:incentive:update', 3, 3, @rebatePolicyMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利政策删除', 'crm:incentive:delete', 3, 4, @rebatePolicyMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('返利核算', '', 2, 5, @incentiveMenuId, 'rebate-record', 'ep:coin', 'crm/incentive/rebateRecord/index', 'CrmRebateRecord');
SET @rebateRecordMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利核算查询', 'crm:incentive:query', 3, 1, @rebateRecordMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利核算创建', 'crm:incentive:create', 3, 2, @rebateRecordMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利核算更新', 'crm:incentive:update', 3, 3, @rebateRecordMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name)
VALUES ('返利核算删除', 'crm:incentive:delete', 3, 4, @rebateRecordMenuId, '', '', '', '');

-- ===== 来源: erp-after-sales-loop.sql =====
-- 售后服务闭环：投诉单关联ERP退货单字段已存在于 service_quality_complaint 表
-- 字段：erp_return_id, erp_payment_id

-- 无需额外DDL，现有表结构已支持

-- ===== 来源: erp-auto-voucher.sql =====
-- =============================================
-- ERP 凭证模板表 DDL
-- Phase 1: Step 1.7 — 自动凭证生成
-- =============================================

-- ----------------------------
-- 凭证模板表
-- ----------------------------
DROP TABLE IF EXISTS `erp_voucher_template`;
CREATE TABLE `erp_voucher_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '模板编号',
  `biz_type` varchar(32) NOT NULL COMMENT '业务类型：purchase_in/purchase_return/sale_out/sale_return/finance_receipt/finance_payment',
  `name` varchar(128) NOT NULL COMMENT '模板名称',
  `voucher_type` int NOT NULL DEFAULT '1' COMMENT '凭证类型：1-记账 2-收款 3-付款 4-转账',
  `debit_account_id` bigint NOT NULL COMMENT '借方科目编号',
  `credit_account_id` bigint NOT NULL COMMENT '贷方科目编号',
  `enabled` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否启用',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_type` (`biz_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 凭证模板表';

-- ----------------------------
-- 现有表加字段：erp_sale_order 加 contract_id + source_type
-- ----------------------------

-- ----------------------------
-- 现有表加字段：crm_product 加 erp_product_id
-- ----------------------------

-- ===== 来源: erp-batch-expiry-warning-job.sql =====
-- 批次近效期预警定时任务配置
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('批次近效期预警', 0, 'productBatchExpiryWarningJob', '', '0 0 9 * * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: erp-batch-location.sql =====
-- =============================================
-- ERP 产品批次管理 + 库位管理 DDL
-- Phase 1: Step 1.8 + Step 1.9
-- =============================================

-- ----------------------------
-- 产品批次表
-- ----------------------------
DROP TABLE IF EXISTS `erp_product_batch`;
CREATE TABLE `erp_product_batch` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '批次编号',
  `batch_no` varchar(64) NOT NULL COMMENT '批次号（唯一）',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `manufacture_date` date DEFAULT NULL COMMENT '生产日期',
  `expiry_date` date DEFAULT NULL COMMENT '有效期至',
  `total_count` decimal(24,6) NOT NULL DEFAULT '0.000000' COMMENT '入库总数量',
  `remain_count` decimal(24,6) NOT NULL DEFAULT '0.000000' COMMENT '剩余可用数量',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '批次状态：0-正常 1-已锁定 2-已耗尽',
  `supplier_id` bigint DEFAULT NULL COMMENT '供应商编号',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_batch_no` (`batch_no`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_expiry_date` (`expiry_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 产品批次表';

-- ----------------------------
-- 仓库库位表
-- ----------------------------
DROP TABLE IF EXISTS `erp_warehouse_location`;
CREATE TABLE `erp_warehouse_location` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '库位编号',
  `warehouse_id` bigint NOT NULL COMMENT '仓库编号',
  `location_code` varchar(64) NOT NULL COMMENT '库位编码（唯一）',
  `location_name` varchar(128) NOT NULL COMMENT '库位名称',
  `area_code` varchar(32) DEFAULT NULL COMMENT '库区编码',
  `shelf_code` varchar(32) DEFAULT NULL COMMENT '货架编码',
  `level` int DEFAULT NULL COMMENT '层数',
  `temperature` tinyint DEFAULT '1' COMMENT '温控类型：1-常温 2-阴凉 3-冷藏 4-冷冻',
  `capacity` decimal(24,6) DEFAULT NULL COMMENT '最大容量',
  `used_capacity` decimal(24,6) DEFAULT '0.000000' COMMENT '已占用容量',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '开启状态：0-启用 1-停用',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_location_code` (`location_code`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_area_code` (`area_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 仓库库位表';

-- ----------------------------
-- 现有表加字段：erp_stock 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_stock_in_item 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_stock_out_item 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_stock_move_item 加 batch_id + from_location_id + to_location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_stock_check_item 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_stock_record 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_sale_out_items 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 现有表加字段：erp_purchase_in_items 加 batch_id + location_id
-- ----------------------------

-- ----------------------------
-- 菜单 SQL（产品批次）
-- ----------------------------
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('产品批次管理', '', 2, 10, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '库存管理' AND deleted = 0 LIMIT 1) t), 'product-batch', 'ep:box', 'erp/stock/batch/index', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @batchMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('批次查询', 'erp:product-batch:query', 3, 1, @batchMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('批次创建', 'erp:product-batch:create', 3, 2, @batchMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('批次更新', 'erp:product-batch:update', 3, 3, @batchMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('批次删除', 'erp:product-batch:delete', 3, 4, @batchMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('批次导出', 'erp:product-batch:export', 3, 5, @batchMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- ----------------------------
-- 菜单 SQL（仓库库位）
-- ----------------------------
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('库位管理', '', 2, 11, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '库存管理' AND deleted = 0 LIMIT 1) t), 'warehouse-location', 'ep:location', 'erp/stock/location/index', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

SET @locationMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('库位查询', 'erp:warehouse-location:query', 3, 1, @locationMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('库位创建', 'erp:warehouse-location:create', 3, 2, @locationMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('库位更新', 'erp:warehouse-location:update', 3, 3, @locationMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('库位删除', 'erp:warehouse-location:delete', 3, 4, @locationMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0),
       ('库位导出', 'erp:warehouse-location:export', 3, 5, @locationMenuId, '', '', '', 0, 1, 1, 1, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: erp-bom-item.sql =====
-- BOM明细表
DROP TABLE IF EXISTS `erp_bom_item`;
CREATE TABLE `erp_bom_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `bom_id` bigint NOT NULL COMMENT 'BOM编号',
  `material_id` bigint NOT NULL COMMENT '物料（产品）编号',
  `quantity` decimal(24,6) NOT NULL COMMENT '用量',
  `unit_id` bigint NOT NULL COMMENT '单位编号',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_bom_id` (`bom_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='BOM物料清单明细';

-- ===== 来源: erp-bom.sql =====
-- BOM（物料清单）表
DROP TABLE IF EXISTS `erp_bom`;
CREATE TABLE `erp_bom` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `bom_no` varchar(50) NOT NULL COMMENT 'BOM编号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `version` varchar(20) DEFAULT 'V1.0' COMMENT '版本号',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-启用 2-停用',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bom_no` (`bom_no`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='BOM物料清单';

-- ===== 来源: erp-contract-order-compensation-job.sql =====
-- 合同订单补偿定时任务配置
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('合同订单补偿', 0, 'contractOrderCompensationJob', '', '0 */5 * * * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: erp-contract-order-compensation.sql =====
-- 合同创建订单失败补偿表
DROP TABLE IF EXISTS `erp_contract_order_compensation`;
CREATE TABLE `erp_contract_order_compensation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `contract_id` bigint NOT NULL COMMENT 'CRM合同ID',
  `contract_no` varchar(50) NOT NULL COMMENT '合同编号',
  `retry_count` int DEFAULT 0 COMMENT '重试次数',
  `max_retry` int DEFAULT 3 COMMENT '最大重试次数',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-成功 3-失败',
  `error_msg` text COMMENT '最后一次失败原因',
  `success_order_id` bigint DEFAULT NULL COMMENT '成功创建的订单ID',
  `next_retry_time` datetime DEFAULT NULL COMMENT '下次重试时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`),
  KEY `idx_status` (`status`),
  KEY `idx_next_retry_time` (`next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='合同创建订单失败补偿表';

-- ===== 业务流程闭环优化 =====

-- CRM 回款→ERP收款单 补偿表
DROP TABLE IF EXISTS `crm_receivable_receipt_compensation`;
CREATE TABLE `crm_receivable_receipt_compensation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `receivable_id` bigint NOT NULL COMMENT 'CRM回款编号',
  `retry_count` int DEFAULT 0 COMMENT '重试次数',
  `max_retry` int DEFAULT 3 COMMENT '最大重试次数',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-成功 3-失败',
  `error_msg` text COMMENT '最后一次失败原因',
  `success_receipt_id` bigint DEFAULT NULL COMMENT '成功创建的收款单ID',
  `next_retry_time` datetime DEFAULT NULL COMMENT '下次重试时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_receivable_id` (`receivable_id`),
  KEY `idx_status` (`status`),
  KEY `idx_next_retry_time` (`next_retry_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='CRM回款收款单补偿表';

-- 回款收款单补偿定时任务
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('回款收款单补偿', 0, 'receivableReceiptCompensationJob', '', '0 */5 * * * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ===== 来源: erp-cost-closing-job.sql =====
-- 月末成本结转定时任务配置
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('月末成本结转', 0, 'costClosingJob', '', '0 0 2 1 * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: erp-invoice.sql =====
-- ERP 发票管理模块
-- 2026-03-31

-- 发票表
DROP TABLE IF EXISTS `erp_invoice`;
CREATE TABLE `erp_invoice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '发票ID',
  `invoice_no` varchar(50) NOT NULL COMMENT '发票号',
  `invoice_type` tinyint NOT NULL COMMENT '发票类型：1-销售发票 2-采购发票 3-费用发票',
  `invoice_code` varchar(20) DEFAULT NULL COMMENT '发票代码',
  `invoice_number` varchar(20) NOT NULL COMMENT '发票号码',
  `invoice_date` datetime NOT NULL COMMENT '开票日期',
  `buyer_name` varchar(100) NOT NULL COMMENT '购方名称',
  `buyer_tax_no` varchar(30) NOT NULL COMMENT '购方税号',
  `seller_name` varchar(100) NOT NULL COMMENT '销方名称',
  `seller_tax_no` varchar(30) NOT NULL COMMENT '销方税号',
  `total_amount` decimal(24,6) NOT NULL COMMENT '价税合计',
  `tax_exclusive_amount` decimal(24,6) DEFAULT NULL COMMENT '不含税金额',
  `tax_amount` decimal(24,6) DEFAULT NULL COMMENT '税额',
  `tax_rate` decimal(5,4) DEFAULT NULL COMMENT '税率',
  `biz_id` bigint DEFAULT NULL COMMENT '关联业务单据ID',
  `biz_type` tinyint DEFAULT NULL COMMENT '业务类型：1-销售订单 2-采购订单 3-费用报销',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待认证 10-已认证 20-已核销 30-已作废',
  `verify_date` datetime DEFAULT NULL COMMENT '认证日期',
  `file_url` varchar(500) DEFAULT NULL COMMENT '发票文件URL',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_no` (`invoice_no`),
  KEY `idx_invoice_type` (`invoice_type`),
  KEY `idx_biz` (`biz_id`, `biz_type`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 发票表';

-- 开票申请表
DROP TABLE IF EXISTS `erp_invoice_apply`;
CREATE TABLE `erp_invoice_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `apply_no` varchar(50) NOT NULL COMMENT '申请单号',
  `apply_type` tinyint NOT NULL COMMENT '申请类型：1-销售开票 2-采购索票',
  `order_id` bigint NOT NULL COMMENT '关联订单ID',
  `partner_id` bigint NOT NULL COMMENT '客户/供应商ID',
  `apply_amount` decimal(24,6) NOT NULL COMMENT '申请金额',
  `invoice_title` varchar(100) NOT NULL COMMENT '发票抬头',
  `tax_no` varchar(30) NOT NULL COMMENT '税号',
  `apply_date` datetime NOT NULL COMMENT '申请日期',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待审核 10-已审核 20-已开票 30-已拒绝',
  `auditor_id` bigint DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `invoice_id` bigint DEFAULT NULL COMMENT '发票ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_apply_no` (`apply_no`),
  KEY `idx_order` (`order_id`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 开票申请表';

-- 发票核销表
DROP TABLE IF EXISTS `erp_invoice_match`;
CREATE TABLE `erp_invoice_match` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '核销ID',
  `invoice_id` bigint NOT NULL COMMENT '发票ID',
  `biz_id` bigint NOT NULL COMMENT '业务单据ID',
  `biz_type` tinyint NOT NULL COMMENT '业务类型：1-销售订单 2-采购订单 3-收款单 4-付款单',
  `match_amount` decimal(24,6) NOT NULL COMMENT '核销金额',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_invoice` (`invoice_id`),
  KEY `idx_biz` (`biz_id`, `biz_type`),
  KEY `idx_tenant` (`tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 发票核销表';

-- 发票管理菜单（挂在 ERP 系统下）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('发票管理', '', 1, 45, (SELECT t.id FROM (SELECT id FROM system_menu WHERE path = '/erp' AND parent_id = 0 AND deleted = b'0' LIMIT 1) t), 'invoice', 'ep:tickets', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @invoiceMenuId = LAST_INSERT_ID();

-- 发票列表
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('发票列表', '', 2, 1, @invoiceMenuId, 'list', 'ep:document', 'erp/finance/invoice/index', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @invoiceListMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('发票查询', 'erp:invoice:query', 3, 1, @invoiceListMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('发票创建', 'erp:invoice:create', 3, 2, @invoiceListMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('发票更新', 'erp:invoice:update', 3, 3, @invoiceListMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('发票删除', 'erp:invoice:delete', 3, 4, @invoiceListMenuId, '', '', '', '');

-- 开票申请
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('开票申请', '', 2, 2, @invoiceMenuId, 'apply', 'ep:edit', 'erp/finance/invoiceApply/index', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
SET @invoiceApplyMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('开票申请查询', 'erp:invoice-apply:query', 3, 1, @invoiceApplyMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('开票申请创建', 'erp:invoice-apply:create', 3, 2, @invoiceApplyMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('开票申请更新', 'erp:invoice-apply:update', 3, 3, @invoiceApplyMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('开票申请删除', 'erp:invoice-apply:delete', 3, 4, @invoiceApplyMenuId, '', '', '', '');

-- ===== 来源: erp-logistics.sql =====
-- ERP 物流配送补充
-- 2026-03-31

-- 销售出库表增加物流字段

-- 添加索引

-- ===== 来源: erp-material-picking-item.sql =====
-- 物料领料单明细表
DROP TABLE IF EXISTS `erp_material_picking_item`;
CREATE TABLE `erp_material_picking_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `picking_id` bigint NOT NULL COMMENT '领料单编号',
  `material_id` bigint NOT NULL COMMENT '物料编号',
  `required_qty` decimal(24,6) NOT NULL COMMENT '需求数量',
  `picked_qty` decimal(24,6) NOT NULL COMMENT '实际领料数量',
  `batch_id` bigint DEFAULT NULL COMMENT '批次编号',
  `location_id` bigint DEFAULT NULL COMMENT '库位编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_picking_id` (`picking_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物料领料单明细';

-- ===== 来源: erp-material-picking.sql =====
-- 物料领料单表
DROP TABLE IF EXISTS `erp_material_picking`;
CREATE TABLE `erp_material_picking` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `picking_no` varchar(50) NOT NULL COMMENT '领料单号',
  `work_order_id` bigint NOT NULL COMMENT '工单编号',
  `warehouse_id` bigint NOT NULL COMMENT '仓库编号',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 10-已审核',
  `pick_date` date DEFAULT NULL COMMENT '领料日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_picking_no` (`picking_no`),
  KEY `idx_work_order_id` (`work_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物料领料单';

-- ===== 来源: erp-phase2-steps.sql =====
-- =============================================
-- Phase 2 Steps 2.4-2.9 DDL
-- =============================================

-- Step 2.4: 销售订单新增经销商/报备字段

-- Step 2.6: 产品标准价目表
DROP TABLE IF EXISTS `erp_product_price`;
CREATE TABLE `erp_product_price` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
    product_id BIGINT NOT NULL COMMENT '产品编号',
    price_type TINYINT NOT NULL COMMENT '价格类型：1-出厂价 2-总代价 3-省代价 4-市代价 5-医院直销价',
    price DECIMAL(24,6) NOT NULL COMMENT '价格',
    floor_price DECIMAL(24,6) DEFAULT NULL COMMENT '底价',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
    remark VARCHAR(512) DEFAULT NULL COMMENT '备注',
    creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (id),
    INDEX idx_product_id (product_id)
) COMMENT = 'ERP 产品标准价目表';

-- Step 2.6: 调价记录表
DROP TABLE IF EXISTS `erp_price_change_log`;
CREATE TABLE `erp_price_change_log` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
    product_price_id BIGINT NOT NULL COMMENT '产品价目编号',
    product_id BIGINT NOT NULL COMMENT '产品编号',
    price_type TINYINT NOT NULL COMMENT '价格类型',
    old_price DECIMAL(24,6) NOT NULL COMMENT '调价前价格',
    new_price DECIMAL(24,6) NOT NULL COMMENT '调价后价格',
    operator_id BIGINT DEFAULT NULL COMMENT '操作人',
    change_time DATETIME DEFAULT NULL COMMENT '调价时间',
    process_instance_id VARCHAR(64) DEFAULT NULL COMMENT '审批流程实例编号',
    remark VARCHAR(512) DEFAULT NULL COMMENT '备注',
    creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (id),
    INDEX idx_product_price_id (product_price_id)
) COMMENT = 'ERP 调价记录表';

-- Step 2.8: 检验模板
DROP TABLE IF EXISTS `erp_quality_template`;
CREATE TABLE `erp_quality_template` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
    name VARCHAR(255) NOT NULL COMMENT '模板名称',
    product_id BIGINT DEFAULT NULL COMMENT '适用产品编号',
    category_id BIGINT DEFAULT NULL COMMENT '适用品类编号',
    inspection_type TINYINT NOT NULL COMMENT '检验类型：1-来料IQC 2-出库OQC 3-过程检验',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-停用',
    creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (id)
) COMMENT = 'ERP 检验模板';

-- Step 2.8: 检验模板项
DROP TABLE IF EXISTS `erp_quality_template_item`;
CREATE TABLE `erp_quality_template_item` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
    template_id BIGINT NOT NULL COMMENT '检验模板编号',
    item_name VARCHAR(255) NOT NULL COMMENT '检验项名称',
    standard VARCHAR(512) DEFAULT NULL COMMENT '标准值/标准描述',
    method VARCHAR(512) DEFAULT NULL COMMENT '检验方法',
    is_required BIT(1) NOT NULL DEFAULT b'1' COMMENT '是否必检',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序',
    creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (id),
    INDEX idx_template_id (template_id)
) COMMENT = 'ERP 检验模板项';

-- Step 2.8: 检验单
DROP TABLE IF EXISTS `erp_quality_inspection`;
CREATE TABLE `erp_quality_inspection` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
    inspection_no VARCHAR(64) NOT NULL COMMENT '检验单号',
    inspection_type TINYINT NOT NULL COMMENT '检验类型：1-来料IQC 2-出库OQC',
    template_id BIGINT DEFAULT NULL COMMENT '检验模板编号',
    biz_type VARCHAR(32) DEFAULT NULL COMMENT '关联业务类型',
    biz_id BIGINT DEFAULT NULL COMMENT '关联业务单据ID',
    batch_id BIGINT DEFAULT NULL COMMENT '批次编号',
    product_id BIGINT NOT NULL COMMENT '产品编号',
    quantity DECIMAL(24,6) DEFAULT NULL COMMENT '检验数量',
    sample_quantity DECIMAL(24,6) DEFAULT NULL COMMENT '抽样数量',
    inspector_id BIGINT DEFAULT NULL COMMENT '检验员',
    inspection_date DATETIME DEFAULT NULL COMMENT '检验时间',
    result TINYINT NOT NULL DEFAULT 0 COMMENT '结果：0-待检 1-合格 2-不合格 3-让步接收',
    remark VARCHAR(512) DEFAULT NULL COMMENT '备注',
    creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_inspection_no (inspection_no)
) COMMENT = 'ERP 检验单';

-- Step 2.8: 检验单明细
DROP TABLE IF EXISTS `erp_quality_inspection_item`;
CREATE TABLE `erp_quality_inspection_item` (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '编号',
    inspection_id BIGINT NOT NULL COMMENT '检验单编号',
    template_item_id BIGINT DEFAULT NULL COMMENT '检验模板项编号',
    actual_value VARCHAR(255) DEFAULT NULL COMMENT '实测值',
    result TINYINT DEFAULT NULL COMMENT '结果：0-合格 1-不合格',
    remark VARCHAR(512) DEFAULT NULL COMMENT '备注',
    creator VARCHAR(64) DEFAULT '' COMMENT '创建者',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updater VARCHAR(64) DEFAULT '' COMMENT '更新者',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
    tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (id),
    INDEX idx_inspection_id (inspection_id)
) COMMENT = 'ERP 检验单明细';

-- Step 2.9: 电子签署记录（定义在 system-electronic-sign.sql 中，此处跳过）

-- 菜单SQL
-- 价格管理
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('价格管理', '', 2, 10, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '销售管理' LIMIT 1) t), 'product-price', 'ep:money', 'erp/sale/productPrice/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @priceMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('价格管理查询', 'erp:product-price:query',  3, 1, @priceMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('价格管理创建', 'erp:product-price:create', 3, 2, @priceMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('价格管理更新', 'erp:product-price:update', 3, 3, @priceMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('价格管理删除', 'erp:product-price:delete', 3, 4, @priceMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 质检管理
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('质检管理', '', 1, 0, (SELECT t.id FROM (SELECT id FROM system_menu WHERE path = '/erp' AND parent_id = 0 AND deleted = b'0' LIMIT 1) t), 'quality', 'ep:finished', NULL, 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @qualityMenuId = LAST_INSERT_ID();

-- 检验模板
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('检验模板', '', 2, 1, @qualityMenuId, 'quality-template', 'ep:document', 'erp/quality/template/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @templateMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('检验模板查询', 'erp:quality-template:query',  3, 1, @templateMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('检验模板创建', 'erp:quality-template:create', 3, 2, @templateMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('检验模板更新', 'erp:quality-template:update', 3, 3, @templateMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('检验模板删除', 'erp:quality-template:delete', 3, 4, @templateMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 质检单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('质检单', '', 2, 2, @qualityMenuId, 'quality-inspection', 'ep:list', 'erp/quality/inspection/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @inspectionMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('质检单查询', 'erp:quality-inspection:query',  3, 1, @inspectionMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('质检单创建', 'erp:quality-inspection:create', 3, 2, @inspectionMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('质检单更新', 'erp:quality-inspection:update', 3, 3, @inspectionMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0'),
('质检单删除', 'erp:quality-inspection:delete', 3, 4, @inspectionMenuId, '', '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 电子签章
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('电子签章', '', 2, 99, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = 'CRM 系统' AND deleted = 0 LIMIT 1) t), 'electronic-sign', 'ep:edit-pen', 'crm/sign/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @signMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('电子签章查询', 'system:electronic-sign-record:query', 3, 1, @signMenuId, '', '', '', ''),
('电子签章创建', 'system:electronic-sign-record:create', 3, 2, @signMenuId, '', '', '', ''),
('电子签章更新', 'system:electronic-sign-record:update', 3, 3, @signMenuId, '', '', '', ''),
('电子签章删除', 'system:electronic-sign-record:delete', 3, 4, @signMenuId, '', '', '', ''),
('电子签章签署', 'system:electronic-sign-record:sign', 3, 5, @signMenuId, '', '', '', ''),
('电子签章撤回', 'system:electronic-sign-record:cancel', 3, 6, @signMenuId, '', '', '', '');

-- ===== 来源: erp-product-procurement-type.sql =====
-- 产品表新增采购类型字段

-- ===== 来源: erp-production-menu.sql =====
-- ======================= 生产制造模块菜单 =======================
-- 注意：id 和 parent_id 需要根据实际数据库中最大id调整

-- 一级菜单：生产管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('生产管理', '', 1, 40, (SELECT t.id FROM (SELECT id FROM system_menu WHERE path = '/erp' AND parent_id = 0 AND deleted = b'0' LIMIT 1) t), 'production', 'ep:setting', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @productionMenuId = LAST_INSERT_ID();

-- BOM 管理
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('BOM物料清单', '', 2, 1, @productionMenuId, 'bom', 'ep:list', 'erp/production/bom/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @bomMenuId = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('BOM查询', 'erp:bom:query', 3, 1, @bomMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('BOM创建', 'erp:bom:create', 3, 2, @bomMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('BOM修改', 'erp:bom:update', 3, 3, @bomMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('BOM删除', 'erp:bom:delete', 3, 4, @bomMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('BOM导出', 'erp:bom:export', 3, 5, @bomMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 生产工单
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('生产工单', '', 2, 2, @productionMenuId, 'work-order', 'ep:document', 'erp/production/workOrder/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @workOrderMenuId = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('工单查询', 'erp:work-order:query', 3, 1, @workOrderMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('工单创建', 'erp:work-order:create', 3, 2, @workOrderMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('工单修改', 'erp:work-order:update', 3, 3, @workOrderMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('工单导出', 'erp:work-order:export', 3, 4, @workOrderMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- 领料出库
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('领料出库', '', 2, 3, @productionMenuId, 'material-picking', 'ep:box', 'erp/production/materialPicking/index', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

SET @pickingMenuId = LAST_INSERT_ID();

INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('领料查询', 'erp:material-picking:query', 3, 1, @pickingMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('领料创建', 'erp:material-picking:create', 3, 2, @pickingMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('领料修改', 'erp:material-picking:update', 3, 3, @pickingMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
INSERT INTO `system_menu` (`name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('领料导出', 'erp:material-picking:export', 3, 4, @pickingMenuId, '', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');

-- ===== 来源: erp-purchase-requirement-job.sql =====
-- 采购需求生成定时任务配置
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('采购需求生成', 0, 'purchaseRequirementJob', '', '0 0 8 * * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: erp-purchase-requirement.sql =====
-- 采购需求计划表
DROP TABLE IF EXISTS `erp_purchase_requirement`;
CREATE TABLE `erp_purchase_requirement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `no` varchar(50) NOT NULL COMMENT '需求单号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `warehouse_id` bigint NOT NULL COMMENT '仓库编号',
  `required_quantity` decimal(24,6) NOT NULL COMMENT '需求数量',
  `current_stock` decimal(24,6) DEFAULT 0 COMMENT '当前库存',
  `safety_stock` decimal(24,6) DEFAULT 0 COMMENT '安全库存',
  `suggested_quantity` decimal(24,6) NOT NULL COMMENT '建议采购数量',
  `required_date` date NOT NULL COMMENT '需求日期',
  `source_type` tinyint NOT NULL COMMENT '来源类型：1-销售预测 2-最小库存预警 3-手动创建',
  `source_id` bigint DEFAULT NULL COMMENT '来源单据ID',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-已转采购 2-已取消',
  `purchase_order_id` bigint DEFAULT NULL COMMENT '关联采购订单ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_no` (`no`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购需求计划表';

-- ===== 来源: erp-stock-in-work-order.sql =====
-- 入库单表新增工单关联字段

-- ===== 来源: erp-stock-transfer-suggestion-job.sql =====
-- 智能调拨建议定时任务配置
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('库存调拨建议生成', 0, 'stockTransferSuggestionJob', '', '0 0 6 * * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: erp-stock-transfer-suggestion.sql =====
-- ERP 库存调拨建议表
DROP TABLE IF EXISTS `erp_stock_transfer_suggestion`;
CREATE TABLE `erp_stock_transfer_suggestion` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `from_warehouse_id` bigint NOT NULL COMMENT '调出仓库',
  `to_warehouse_id` bigint NOT NULL COMMENT '调入仓库',
  `suggested_quantity` decimal(24,6) NOT NULL COMMENT '建议调拨数量',
  `from_stock` decimal(24,6) NOT NULL COMMENT '调出仓库库存',
  `to_stock` decimal(24,6) NOT NULL COMMENT '调入仓库库存',
  `reason` varchar(500) DEFAULT NULL COMMENT '建议原因',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-已采纳 2-已忽略',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ERP 库存调拨建议表';

-- ===== 来源: erp-work-order-item.sql =====
-- 生产工单明细表（物料需求）
DROP TABLE IF EXISTS `erp_work_order_item`;
CREATE TABLE `erp_work_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `work_order_id` bigint NOT NULL COMMENT '工单编号',
  `material_id` bigint NOT NULL COMMENT '物料（产品）编号',
  `required_quantity` decimal(24,6) NOT NULL COMMENT '需求数量',
  `picked_quantity` decimal(24,6) DEFAULT 0 COMMENT '已领料数量',
  `unit_id` bigint NOT NULL COMMENT '单位编号',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_work_order_id` (`work_order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生产工单物料明细';

-- ===== 来源: erp-work-order.sql =====
-- 生产工单表
DROP TABLE IF EXISTS `erp_work_order`;
CREATE TABLE `erp_work_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `work_order_no` varchar(50) NOT NULL COMMENT '工单号',
  `product_id` bigint NOT NULL COMMENT '产品编号',
  `bom_id` bigint NOT NULL COMMENT 'BOM编号',
  `plan_quantity` decimal(24,6) NOT NULL COMMENT '计划生产数量',
  `completed_quantity` decimal(24,6) DEFAULT 0 COMMENT '已完工数量',
  `warehouse_id` bigint NOT NULL COMMENT '入库仓库',
  `plan_start_date` date DEFAULT NULL COMMENT '计划开始日期',
  `plan_end_date` date DEFAULT NULL COMMENT '计划完成日期',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 10-已下达 20-生产中 30-已完工 40-已入库',
  `source_type` tinyint DEFAULT NULL COMMENT '来源类型：1-销售订单 2-手动创建',
  `source_id` bigint DEFAULT NULL COMMENT '来源单据ID',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_work_order_no` (`work_order_no`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='生产工单';

-- ===== 来源: system-alert-templates.sql =====
-- 业务预警消息模板
-- 2026-03-31

INSERT INTO system_notify_template (name, code, nickname, content, type, params, status, remark, creator, create_time, updater, update_time, deleted) VALUES
('合同到期预警', 'contract_expiry_alert', '系统通知', '合同【{contractNo}】将在{daysLeft}天后到期，请及时处理', 1, '["contractNo","daysLeft"]', 0, '合同到期提醒', 'admin', NOW(), 'admin', NOW(), 0),
('回款逾期预警', 'receivable_overdue_alert', '系统通知', '客户【{customerName}】回款已逾期{overdueDays}天，请及时跟进', 1, '["customerName","overdueDays"]', 0, '回款逾期提醒', 'admin', NOW(), 'admin', NOW(), 0),
('库存不足预警', 'stock_low_alert', '系统通知', '产品【{productName}】库存不足，当前库存{currentStock}，最低库存{minStock}', 1, '["productName","currentStock","minStock"]', 0, '库存不足提醒', 'admin', NOW(), 'admin', NOW(), 0),
('批次近效期预警', 'batch_expiry_alert', '系统通知', '批次【{batchNo}】产品【{productName}】将在{daysLeft}天后到期', 1, '["batchNo","productName","daysLeft"]', 0, '批次近效期提醒', 'admin', NOW(), 'admin', NOW(), 0),
('证照到期预警', 'certificate_expiry_alert', '系统通知', '证照【{certName}】将在{daysLeft}天后到期，请及时续期', 1, '["certName","daysLeft"]', 0, '证照到期提醒', 'admin', NOW(), 'admin', NOW(), 0),
('预算超支预警', 'budget_exceed_alert', '系统通知', '预算【{budgetName}】已超支，当前金额{amount}，预算金额{budgetAmount}', 1, '["budgetName","amount","budgetAmount"]', 0, '预算超支提醒', 'admin', NOW(), 'admin', NOW(), 0);

-- ===== 来源: system-business-alert-job.sql =====
-- =============================================
-- 业务预警定时任务注册（统一归口到 基础设施 -> 定时任务）
-- =============================================

-- 业务预警 Job（默认启用，每天早8点执行）
-- handler_param 支持: ALL / CONTRACT / BATCH / CERTIFICATE / STOCK / RECEIVABLE
INSERT INTO `infra_job` (
  `name`, `status`, `handler_name`, `handler_param`, `cron_expression`,
  `retry_count`, `retry_interval`, `monitor_timeout`,
  `creator`, `create_time`, `updater`, `update_time`, `deleted`
) VALUES (
  '业务预警检查 Job', 1, 'businessAlertJob', 'ALL', '0 0 8 * * ?',
  2, 1500, 0, '1', NOW(), '1', NOW(), b'0'
);

-- 说明：
-- 1) 任务创建后请在「基础设施 -> 定时任务」页面统一启停、改 cron、执行日志排查
-- 2) handler_name = 'businessAlertJob' 对应 @Component("businessAlertJob")
-- 3) handler_param 可选值：
--    ALL         - 执行全部5项检查
--    CONTRACT    - 仅检查合同到期
--    BATCH       - 仅检查批次近效期
--    CERTIFICATE - 仅检查证照到期
--    STOCK       - 仅检查库存不足
--    RECEIVABLE  - 仅检查回款逾期
-- 4) 默认 cron '0 0 8 * * ?' 表示每天早8点执行，可在页面调整
-- 5) status=1 表示开启，status=2 表示暂停

-- ===== 来源: system-electronic-sign-retry-job.sql =====
-- 电子签署重试定时任务配置
INSERT INTO `infra_job` (`name`, `status`, `handler_name`, `handler_param`, `cron_expression`, `retry_count`, `retry_interval`, `monitor_timeout`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES ('电子签署重试', 0, 'electronicSignRetryJob', '', '0 */5 * * * ?', 3, 0, 0, '1', NOW(), '1', NOW(), 0);

-- ===== 来源: system-electronic-sign-retry.sql =====
-- 电子签署失败重试表
DROP TABLE IF EXISTS `system_electronic_sign_retry`;
CREATE TABLE `system_electronic_sign_retry` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '编号',
  `sign_record_id` bigint NOT NULL COMMENT '签署记录ID',
  `biz_type` varchar(50) NOT NULL COMMENT '业务类型',
  `biz_id` bigint NOT NULL COMMENT '业务ID',
  `retry_count` int DEFAULT 0 COMMENT '重试次数',
  `max_retry` int DEFAULT 3 COMMENT '最大重试次数',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待重试 1-重试中 2-成功 3-失败',
  `error_msg` text COMMENT '最后失败原因',
  `next_retry_time` datetime DEFAULT NULL COMMENT '下次重试时间',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_sign_record_id` (`sign_record_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='电子签署失败重试表';

-- ===== 来源: system-electronic-sign.sql =====
-- 电子签章表（如果不存在则创建）
DROP TABLE IF EXISTS `sys_electronic_sign_record`;
CREATE TABLE `sys_electronic_sign_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `biz_type` varchar(50) NOT NULL COMMENT '业务类型',
  `biz_id` bigint NOT NULL COMMENT '业务ID',
  `provider` varchar(20) DEFAULT 'esign' COMMENT '签章服务商',
  `flow_id` varchar(100) DEFAULT NULL COMMENT '第三方流程ID',
  `document_url` varchar(500) NOT NULL COMMENT '待签文件URL',
  `signed_url` varchar(500) DEFAULT NULL COMMENT '签署完成文件URL',
  `signers` text COMMENT '签署方信息JSON',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-待签署 1-签署中 2-已完成 3-已拒签 4-已撤回',
  `complete_time` datetime DEFAULT NULL COMMENT '签署完成时间',
  `creator` varchar(64) DEFAULT '',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updater` varchar(64) DEFAULT '',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` bit(1) NOT NULL DEFAULT b'0',
  `tenant_id` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电子签章记录表';

-- ===== 来源: system-multi-currency.sql =====
-- 多币种支持
-- 2026-03-31

DROP TABLE IF EXISTS `system_exchange_rate`;
CREATE TABLE `system_exchange_rate` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '汇率ID',
  `currency_code` varchar(10) NOT NULL COMMENT '货币代码',
  `currency_name` varchar(50) NOT NULL COMMENT '货币名称',
  `exchange_rate` decimal(18,6) NOT NULL COMMENT '汇率（相对于基准货币）',
  `effective_date` date NOT NULL COMMENT '生效日期',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-启用 1-禁用',
  `creator` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  KEY `idx_currency` (`currency_code`),
  KEY `idx_date` (`effective_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='汇率表';

-- 销售订单增加币种字段

-- ===== 来源: system-phase5-hr-oa.sql =====
-- =============================================
-- Phase 5: HR + 绩效 + 薪酬 + OA行政 + 招聘培训
-- =============================================

-- ===== 模块⑦ 员工档案 =====
DROP TABLE IF EXISTS `hr_employee`;
CREATE TABLE `hr_employee` (
    `id`                    bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`               bigint       NOT NULL COMMENT '关联系统用户ID',
    `employee_no`           varchar(50)  NOT NULL COMMENT '工号',
    `name`                  varchar(100) NOT NULL COMMENT '姓名',
    `gender`                tinyint      NULL     DEFAULT NULL COMMENT '性别：1-男 2-女',
    `id_card`               varchar(100) NULL     DEFAULT NULL COMMENT '身份证号（加密存储）',
    `birth_date`            date         NULL     DEFAULT NULL COMMENT '出生日期',
    `education`             tinyint      NULL     DEFAULT NULL COMMENT '学历：1-高中 2-大专 3-本科 4-硕士 5-博士',
    `entry_date`            date         NULL     DEFAULT NULL COMMENT '入职日期',
    `regularization_date`   date         NULL     DEFAULT NULL COMMENT '转正日期',
    `contract_start_date`   date         NULL     DEFAULT NULL COMMENT '劳动合同起始日',
    `contract_end_date`     date         NULL     DEFAULT NULL COMMENT '劳动合同到期日',
    `job_level`             int          NULL     DEFAULT NULL COMMENT '职级',
    `employee_type`         tinyint      NOT NULL DEFAULT 1 COMMENT '类型：1-正式 2-试用 3-实习 4-外包',
    `status`                tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-在职 1-离职',
    `leave_date`            date         NULL     DEFAULT NULL COMMENT '离职日期',
    `emergency_contact`     varchar(100) NULL     DEFAULT NULL COMMENT '紧急联系人',
    `emergency_mobile`      varchar(20)  NULL     DEFAULT NULL COMMENT '紧急联系人电话',
    `creator`               varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`, `deleted`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工档案';

-- ===== 模块⑧ 绩效管理 =====
DROP TABLE IF EXISTS `hr_performance_scheme`;
CREATE TABLE `hr_performance_scheme` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`            varchar(200) NOT NULL COMMENT '方案名称',
    `apply_post_ids`  varchar(500) NULL     DEFAULT NULL COMMENT '适用岗位（JSON）',
    `period_type`     tinyint      NOT NULL COMMENT '考核周期：1-月度 2-季度 3-半年度 4-年度',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-启用 2-停用',
    `remark`          varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='绩效方案';

DROP TABLE IF EXISTS `hr_performance_indicator`;
CREATE TABLE `hr_performance_indicator` (
    `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `scheme_id`       bigint        NOT NULL COMMENT '绩效方案ID',
    `name`            varchar(200)  NOT NULL COMMENT '指标名称',
    `indicator_type`  tinyint       NOT NULL COMMENT '类型：1-定量 2-定性',
    `data_source`     varchar(500)  NULL     DEFAULT NULL COMMENT '数据来源',
    `weight`          decimal(5,2)  NOT NULL DEFAULT 0 COMMENT '权重（%）',
    `target_value`    decimal(14,2) NULL     DEFAULT NULL COMMENT '目标值',
    `scoring_rule`    text          NULL     DEFAULT NULL COMMENT '评分规则（JSON）',
    `sort`            int           NOT NULL DEFAULT 0 COMMENT '排序',
    `creator`         varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='绩效指标';

DROP TABLE IF EXISTS `hr_performance_score`;
CREATE TABLE `hr_performance_score` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `scheme_id`             bigint        NOT NULL COMMENT '绩效方案ID',
    `user_id`               bigint        NOT NULL COMMENT '被考核人',
    `period_value`          varchar(20)   NOT NULL COMMENT '考核期间',
    `total_score`           decimal(6,2)  NULL     DEFAULT 0 COMMENT '总分',
    `grade`                 varchar(5)    NULL     DEFAULT NULL COMMENT '等级 S/A/B/C/D',
    `self_comment`          text          NULL     DEFAULT NULL COMMENT '自评',
    `manager_comment`       text          NULL     DEFAULT NULL COMMENT '上级评语',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT '审批流程实例ID',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '0-待自评 1-待上级评 2-待HR确认 3-已完成',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='绩效评分';

DROP TABLE IF EXISTS `hr_performance_score_item`;
CREATE TABLE `hr_performance_score_item` (
    `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `score_id`        bigint        NOT NULL COMMENT '评分主表ID',
    `indicator_id`    bigint        NOT NULL COMMENT '绩效指标ID',
    `actual_value`    decimal(14,2) NULL     DEFAULT NULL COMMENT '实际值',
    `score`           decimal(6,2)  NULL     DEFAULT NULL COMMENT '得分',
    `comment`         varchar(500)  NULL     DEFAULT NULL COMMENT '备注',
    `creator`         varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='绩效评分明细';

-- ===== 模块⑪ 薪酬管理 =====
DROP TABLE IF EXISTS `hr_salary_structure`;
CREATE TABLE `hr_salary_structure` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`            varchar(200) NOT NULL COMMENT '结构名称',
    `apply_post_ids`  varchar(500) NULL     DEFAULT NULL COMMENT '适用岗位（JSON）',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '0-启用 1-停用',
    `remark`          varchar(500) NULL     DEFAULT NULL COMMENT '备注',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='薪资结构';

DROP TABLE IF EXISTS `hr_salary_item`;
CREATE TABLE `hr_salary_item` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `structure_id`    bigint       NOT NULL COMMENT '薪资结构ID',
    `name`            varchar(100) NOT NULL COMMENT '薪资项名称',
    `code`            varchar(50)  NOT NULL COMMENT '编码',
    `item_type`       tinyint      NOT NULL COMMENT '类型：1-固定 2-浮动 3-扣减',
    `category`        tinyint      NOT NULL COMMENT '分类：1-基本工资 2-岗位工资 3-绩效工资 4-提成 5-补贴 6-加班费 7-社保个人 8-公积金个人 9-个税 10-其他扣款',
    `calc_formula`    varchar(500) NULL     DEFAULT NULL COMMENT '计算公式',
    `account_id`      bigint       NULL     DEFAULT NULL COMMENT '对应费用科目',
    `sort`            int          NOT NULL DEFAULT 0 COMMENT '排序',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='薪资项定义';

DROP TABLE IF EXISTS `hr_social_insurance_scheme`;
CREATE TABLE `hr_social_insurance_scheme` (
    `id`                            bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                          varchar(200)  NOT NULL COMMENT '方案名称',
    `city`                          varchar(50)   NOT NULL COMMENT '参保城市',
    `pension_company_rate`          decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '养老-单位比例',
    `pension_personal_rate`         decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '养老-个人比例',
    `medical_company_rate`          decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '医疗-单位比例',
    `medical_personal_rate`         decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '医疗-个人比例',
    `unemployment_company_rate`     decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '失业-单位比例',
    `unemployment_personal_rate`    decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '失业-个人比例',
    `injury_company_rate`           decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '工伤-单位比例',
    `maternity_company_rate`        decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '生育-单位比例',
    `housing_fund_company_rate`     decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '公积金-单位比例',
    `housing_fund_personal_rate`    decimal(5,4)  NOT NULL DEFAULT 0 COMMENT '公积金-个人比例',
    `base_min`                      decimal(14,2) NOT NULL DEFAULT 0 COMMENT '缴费基数下限',
    `base_max`                      decimal(14,2) NOT NULL DEFAULT 0 COMMENT '缴费基数上限',
    `status`                        tinyint       NOT NULL DEFAULT 0 COMMENT '0-启用 1-停用',
    `creator`                       varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`                   datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`                       varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`                   datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`                       bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`                     bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社保公积金方案';

DROP TABLE IF EXISTS `hr_employee_salary`;
CREATE TABLE `hr_employee_salary` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `employee_id`           bigint        NOT NULL COMMENT '员工档案ID',
    `structure_id`          bigint        NULL     DEFAULT NULL COMMENT '薪资结构ID',
    `insurance_scheme_id`   bigint        NULL     DEFAULT NULL COMMENT '社保方案ID',
    `base_salary`           decimal(14,2) NOT NULL DEFAULT 0 COMMENT '基本工资',
    `post_salary`           decimal(14,2) NOT NULL DEFAULT 0 COMMENT '岗位工资',
    `performance_salary`    decimal(14,2) NOT NULL DEFAULT 0 COMMENT '绩效工资基数',
    `insurance_base`        decimal(14,2) NOT NULL DEFAULT 0 COMMENT '社保缴费基数',
    `housing_fund_base`     decimal(14,2) NOT NULL DEFAULT 0 COMMENT '公积金缴费基数',
    `bank_name`             varchar(100)  NULL     DEFAULT NULL COMMENT '工资卡银行',
    `bank_account`          varchar(50)   NULL     DEFAULT NULL COMMENT '工资卡账号',
    `effective_date`        date          NULL     DEFAULT NULL COMMENT '生效日期',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT '调薪审批流',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '审批状态',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工薪资档案';

DROP TABLE IF EXISTS `hr_salary_record`;
CREATE TABLE `hr_salary_record` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `salary_month`          varchar(10)   NOT NULL COMMENT '薪资月份（如2026-03）',
    `dept_id`               bigint        NULL     DEFAULT NULL COMMENT '部门',
    `total_employees`       int           NOT NULL DEFAULT 0 COMMENT '应发人数',
    `total_gross`           decimal(14,2) NOT NULL DEFAULT 0 COMMENT '应发合计',
    `total_deduction`       decimal(14,2) NOT NULL DEFAULT 0 COMMENT '扣款合计',
    `total_net`             decimal(14,2) NOT NULL DEFAULT 0 COMMENT '实发合计',
    `total_company_cost`    decimal(14,2) NOT NULL DEFAULT 0 COMMENT '单位承担合计',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '0-计算中 1-待审核 2-已审核 3-已发放',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT 'BPM审批',
    `payment_id`            bigint        NULL     DEFAULT NULL COMMENT 'ERP付款单ID',
    `journal_entry_id`      bigint        NULL     DEFAULT NULL COMMENT '会计凭证ID',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='月度薪资计算';

DROP TABLE IF EXISTS `hr_salary_record_item`;
CREATE TABLE `hr_salary_record_item` (
    `id`                      bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `record_id`               bigint        NOT NULL COMMENT '月度薪资主表ID',
    `employee_id`             bigint        NOT NULL COMMENT '员工ID',
    `base_salary`             decimal(14,2) NOT NULL DEFAULT 0 COMMENT '基本工资',
    `post_salary`             decimal(14,2) NOT NULL DEFAULT 0 COMMENT '岗位工资',
    `performance_salary`      decimal(14,2) NOT NULL DEFAULT 0 COMMENT '绩效工资',
    `performance_ratio`       decimal(5,2)  NOT NULL DEFAULT 1.00 COMMENT '绩效系数',
    `commission`              decimal(14,2) NOT NULL DEFAULT 0 COMMENT '提成',
    `overtime_pay`            decimal(14,2) NOT NULL DEFAULT 0 COMMENT '加班费',
    `allowance`               decimal(14,2) NOT NULL DEFAULT 0 COMMENT '补贴合计',
    `gross_salary`            decimal(14,2) NOT NULL DEFAULT 0 COMMENT '应发合计',
    `pension_personal`        decimal(14,2) NOT NULL DEFAULT 0 COMMENT '养老个人',
    `medical_personal`        decimal(14,2) NOT NULL DEFAULT 0 COMMENT '医疗个人',
    `unemployment_personal`   decimal(14,2) NOT NULL DEFAULT 0 COMMENT '失业个人',
    `housing_fund_personal`   decimal(14,2) NOT NULL DEFAULT 0 COMMENT '公积金个人',
    `tax`                     decimal(14,2) NOT NULL DEFAULT 0 COMMENT '个人所得税',
    `other_deduction`         decimal(14,2) NOT NULL DEFAULT 0 COMMENT '其他扣款',
    `net_salary`              decimal(14,2) NOT NULL DEFAULT 0 COMMENT '实发工资',
    `pension_company`         decimal(14,2) NOT NULL DEFAULT 0 COMMENT '养老单位',
    `medical_company`         decimal(14,2) NOT NULL DEFAULT 0 COMMENT '医疗单位',
    `unemployment_company`    decimal(14,2) NOT NULL DEFAULT 0 COMMENT '失业单位',
    `injury_company`          decimal(14,2) NOT NULL DEFAULT 0 COMMENT '工伤单位',
    `maternity_company`       decimal(14,2) NOT NULL DEFAULT 0 COMMENT '生育单位',
    `housing_fund_company`    decimal(14,2) NOT NULL DEFAULT 0 COMMENT '公积金单位',
    `company_total_cost`      decimal(14,2) NOT NULL DEFAULT 0 COMMENT '单位总成本',
    `creator`                 varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`             datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`                 varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`             datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`                 bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`               bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='月度薪资明细';

DROP TABLE IF EXISTS `hr_tax_cumulative`;
CREATE TABLE `hr_tax_cumulative` (
    `id`                      bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `employee_id`             bigint        NOT NULL COMMENT '员工ID',
    `tax_year`                int           NOT NULL COMMENT '纳税年度',
    `cumulative_income`       decimal(14,2) NOT NULL DEFAULT 0 COMMENT '累计收入',
    `cumulative_deduction`    decimal(14,2) NOT NULL DEFAULT 0 COMMENT '累计减除费用',
    `cumulative_special`      decimal(14,2) NOT NULL DEFAULT 0 COMMENT '累计专项扣除',
    `cumulative_additional`   decimal(14,2) NOT NULL DEFAULT 0 COMMENT '累计专项附加扣除',
    `cumulative_tax`          decimal(14,2) NOT NULL DEFAULT 0 COMMENT '累计已预扣税额',
    `creator`                 varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`             datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`                 varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`             datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`                 bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`               bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_employee_year` (`employee_id`, `tax_year`, `deleted`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='个税累计预扣';

-- ===== 模块⑨ OA 行政办公 =====
DROP TABLE IF EXISTS `bpm_oa_expense`;
CREATE TABLE `bpm_oa_expense` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`               bigint        NOT NULL COMMENT '申请人',
    `expense_no`            varchar(50)   NOT NULL COMMENT '报销单号',
    `expense_type`          tinyint       NOT NULL COMMENT '报销类型：1-差旅 2-交通 3-餐饮 4-办公用品 5-业务招待 6-通讯 7-其他',
    `total_amount`          decimal(14,2) NOT NULL DEFAULT 0 COMMENT '报销总金额',
    `dept_id`               bigint        NULL     DEFAULT NULL COMMENT '费用归属部门',
    `cost_center_id`        bigint        NULL     DEFAULT NULL COMMENT '成本中心',
    `account_id`            bigint        NULL     DEFAULT NULL COMMENT '费用科目',
    `biz_type`              varchar(50)   NULL     DEFAULT NULL COMMENT '关联业务类型',
    `biz_id`                bigint        NULL     DEFAULT NULL COMMENT '关联业务ID',
    `description`           text          NULL     DEFAULT NULL COMMENT '事由说明',
    `attachment_urls`       text          NULL     DEFAULT NULL COMMENT '附件（JSON）',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT 'BPM审批流',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '0-草稿 1-审批中 2-已通过 3-已驳回 4-已付款',
    `budget_freeze_id`      bigint        NULL     DEFAULT NULL COMMENT '预算冻结记录ID',
    `payment_id`            bigint        NULL     DEFAULT NULL COMMENT 'ERP付款单ID',
    `journal_entry_id`      bigint        NULL     DEFAULT NULL COMMENT 'ERP记账凭证ID',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='费用报销';

DROP TABLE IF EXISTS `bpm_oa_expense_item`;
CREATE TABLE `bpm_oa_expense_item` (
    `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `expense_id`      bigint        NOT NULL COMMENT '报销单ID',
    `expense_date`    date          NOT NULL COMMENT '费用发生日期',
    `category`        varchar(100)  NULL     DEFAULT NULL COMMENT '费用类别',
    `amount`          decimal(14,2) NOT NULL DEFAULT 0 COMMENT '金额',
    `invoice_no`      varchar(50)   NULL     DEFAULT NULL COMMENT '发票号码',
    `invoice_type`    tinyint       NULL     DEFAULT NULL COMMENT '发票类型：1-增值税专用 2-增值税普通 3-电子发票 4-其他',
    `tax_amount`      decimal(14,2) NULL     DEFAULT 0 COMMENT '税额',
    `remark`          varchar(500)  NULL     DEFAULT NULL COMMENT '备注',
    `creator`         varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='费用报销明细';

DROP TABLE IF EXISTS `bpm_oa_payment_request`;
CREATE TABLE `bpm_oa_payment_request` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`               bigint        NOT NULL COMMENT '申请人',
    `request_no`            varchar(50)   NOT NULL COMMENT '申请单号',
    `payment_type`          tinyint       NOT NULL COMMENT '付款类型：1-采购款 2-服务费 3-租金 4-其他',
    `payee_name`            varchar(200)  NOT NULL COMMENT '收款方名称',
    `payee_bank`            varchar(200)  NULL     DEFAULT NULL COMMENT '收款银行',
    `payee_account`         varchar(50)   NULL     DEFAULT NULL COMMENT '收款账号',
    `amount`                decimal(14,2) NOT NULL DEFAULT 0 COMMENT '付款金额',
    `dept_id`               bigint        NULL     DEFAULT NULL COMMENT '费用归属部门',
    `cost_center_id`        bigint        NULL     DEFAULT NULL COMMENT '成本中心',
    `account_id`            bigint        NULL     DEFAULT NULL COMMENT '费用科目',
    `contract_no`           varchar(50)   NULL     DEFAULT NULL COMMENT '关联合同编号',
    `purchase_order_id`     bigint        NULL     DEFAULT NULL COMMENT '关联采购订单',
    `invoice_received`      bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否已收到发票',
    `expected_date`         date          NULL     DEFAULT NULL COMMENT '期望付款日期',
    `description`           text          NULL     DEFAULT NULL COMMENT '付款事由',
    `attachment_urls`       text          NULL     DEFAULT NULL COMMENT '附件（JSON）',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT 'BPM审批流',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '0-草稿 1-审批中 2-已通过 3-已驳回 4-已付款',
    `budget_freeze_id`      bigint        NULL     DEFAULT NULL COMMENT '预算冻结记录ID',
    `payment_id`            bigint        NULL     DEFAULT NULL COMMENT 'ERP付款单ID',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='付款申请';

DROP TABLE IF EXISTS `oa_fixed_asset`;
CREATE TABLE `oa_fixed_asset` (
    `id`                          bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `asset_no`                    varchar(50)   NOT NULL COMMENT '资产编号',
    `name`                        varchar(200)  NOT NULL COMMENT '资产名称',
    `category`                    tinyint       NOT NULL COMMENT '分类：1-办公设备 2-电子设备 3-家具 4-车辆 5-软件 6-其他',
    `brand`                       varchar(200)  NULL     DEFAULT NULL COMMENT '品牌型号',
    `purchase_date`               date          NULL     DEFAULT NULL COMMENT '购入日期',
    `original_value`              decimal(14,2) NOT NULL DEFAULT 0 COMMENT '原值',
    `depreciation_method`         tinyint       NOT NULL DEFAULT 1 COMMENT '折旧方式：1-直线法 2-双倍余额递减',
    `useful_life`                 int           NOT NULL DEFAULT 36 COMMENT '使用年限（月）',
    `salvage_rate`                decimal(5,4)  NOT NULL DEFAULT 0.05 COMMENT '残值率',
    `accumulated_depreciation`    decimal(14,2) NOT NULL DEFAULT 0 COMMENT '累计折旧',
    `net_value`                   decimal(14,2) NOT NULL DEFAULT 0 COMMENT '净值',
    `dept_id`                     bigint        NULL     DEFAULT NULL COMMENT '使用部门',
    `user_id`                     bigint        NULL     DEFAULT NULL COMMENT '使用人',
    `location`                    varchar(200)  NULL     DEFAULT NULL COMMENT '存放位置',
    `status`                      tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-在用 1-闲置 2-维修中 3-已报废',
    `account_id`                  bigint        NULL     DEFAULT NULL COMMENT '资产科目',
    `depreciation_account_id`     bigint        NULL     DEFAULT NULL COMMENT '折旧费用科目',
    `creator`                     varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`                 datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`                     varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`                 datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`                     bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`                   bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_asset_no` (`asset_no`, `deleted`, `tenant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='固定资产';

DROP TABLE IF EXISTS `oa_fixed_asset_record`;
CREATE TABLE `oa_fixed_asset_record` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `asset_id`              bigint        NOT NULL COMMENT '资产ID',
    `record_type`           tinyint       NOT NULL COMMENT '变动类型：1-领用 2-调拨 3-维修 4-报废 5-盘盈 6-盘亏',
    `from_dept_id`          bigint        NULL     DEFAULT NULL COMMENT '原部门',
    `to_dept_id`            bigint        NULL     DEFAULT NULL COMMENT '新部门',
    `from_user_id`          bigint        NULL     DEFAULT NULL COMMENT '原使用人',
    `to_user_id`            bigint        NULL     DEFAULT NULL COMMENT '新使用人',
    `amount`                decimal(14,2) NULL     DEFAULT NULL COMMENT '涉及金额',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT 'BPM审批',
    `remark`                varchar(500)  NULL     DEFAULT NULL COMMENT '备注',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资产变动记录';

DROP TABLE IF EXISTS `bpm_oa_seal`;
CREATE TABLE `bpm_oa_seal` (
    `id`                    bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`               bigint       NOT NULL COMMENT '申请人',
    `request_no`            varchar(100) NULL     DEFAULT NULL COMMENT '申请单号',
    `seal_type`             tinyint      NOT NULL COMMENT '印章类型：1-公章 2-合同章 3-财务章 4-法人章',
    `use_purpose`           varchar(500) NOT NULL COMMENT '用印目的',
    `document_name`         varchar(200) NOT NULL COMMENT '文件名称',
    `copies`                int          NOT NULL DEFAULT 1 COMMENT '盖印份数',
    `use_time`              datetime     NULL     DEFAULT NULL COMMENT '用印时间',
    `biz_type`              varchar(50)  NULL     DEFAULT NULL COMMENT '关联业务类型',
    `biz_id`                bigint       NULL     DEFAULT NULL COMMENT '关联业务ID',
    `process_instance_id`   varchar(64)  NULL     DEFAULT NULL COMMENT 'BPM审批流',
    `status`                tinyint      NOT NULL DEFAULT 0 COMMENT '0-待审批 1-已通过 2-已驳回 3-已用印',
    `creator`               varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用印申请';

DROP TABLE IF EXISTS `oa_certificate`;
CREATE TABLE `oa_certificate` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`            varchar(200) NOT NULL COMMENT '证照名称',
    `cert_no`         varchar(100) NOT NULL COMMENT '证照编号',
    `cert_type`       tinyint      NOT NULL COMMENT '类型：1-营业执照 2-经营许可 3-GSP 4-注册证 5-其他',
    `issue_date`      date         NULL     DEFAULT NULL COMMENT '发证日期',
    `expiry_date`     date         NULL     DEFAULT NULL COMMENT '到期日期',
    `issue_authority` varchar(200) NULL     DEFAULT NULL COMMENT '发证机关',
    `file_url`        varchar(500) NULL     DEFAULT NULL COMMENT '电子件',
    `custodian_id`    bigint       NULL     DEFAULT NULL COMMENT '保管人',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0-有效 1-即将到期 2-已过期',
    `remind_days`     int          NOT NULL DEFAULT 30 COMMENT '提前提醒天数',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='证照管理';

-- ===== 模块⑩ 招聘培训 =====
DROP TABLE IF EXISTS `hr_recruitment_demand`;
CREATE TABLE `hr_recruitment_demand` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `title`                 varchar(200)  NOT NULL COMMENT '职位名称',
    `dept_id`               bigint        NOT NULL COMMENT '需求部门',
    `headcount`             int           NOT NULL DEFAULT 1 COMMENT '招聘人数',
    `job_level`             int           NULL     DEFAULT NULL COMMENT '职级要求',
    `salary_min`            decimal(14,2) NULL     DEFAULT NULL COMMENT '薪资范围下限',
    `salary_max`            decimal(14,2) NULL     DEFAULT NULL COMMENT '薪资范围上限',
    `requirements`          text          NULL     DEFAULT NULL COMMENT '任职要求',
    `reason`                tinyint       NOT NULL COMMENT '招聘原因：1-扩编 2-补缺 3-储备',
    `expect_date`           date          NULL     DEFAULT NULL COMMENT '期望到岗日',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT 'BPM审批',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '0-待审批 1-招聘中 2-已完成 3-已取消',
    `budget_freeze_id`      bigint        NULL     DEFAULT NULL COMMENT '人力预算冻结ID',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='招聘需求';

DROP TABLE IF EXISTS `hr_candidate`;
CREATE TABLE `hr_candidate` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `demand_id`       bigint       NOT NULL COMMENT '招聘需求ID',
    `name`            varchar(100) NOT NULL COMMENT '姓名',
    `mobile`          varchar(20)  NULL     DEFAULT NULL COMMENT '手机号',
    `email`           varchar(100) NULL     DEFAULT NULL COMMENT '邮箱',
    `resume_url`      varchar(500) NULL     DEFAULT NULL COMMENT '简历附件',
    `source`          tinyint      NOT NULL COMMENT '来源：1-招聘网站 2-内推 3-猎头 4-校招',
    `status`          tinyint      NOT NULL DEFAULT 0 COMMENT '0-初筛 1-面试中 2-已发offer 3-已入职 4-已淘汰 5-放弃',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='候选人';

DROP TABLE IF EXISTS `hr_interview`;
CREATE TABLE `hr_interview` (
    `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `candidate_id`    bigint       NOT NULL COMMENT '候选人ID',
    `round`           int          NOT NULL COMMENT '面试轮次',
    `interviewer_id`  bigint       NOT NULL COMMENT '面试官',
    `interview_time`  datetime     NOT NULL COMMENT '面试时间',
    `evaluation`      text         NULL     DEFAULT NULL COMMENT '面试评价',
    `score`           int          NULL     DEFAULT NULL COMMENT '评分1-5',
    `result`          tinyint      NULL     DEFAULT NULL COMMENT '结果：1-通过 2-待定 3-不通过',
    `creator`         varchar(64)  NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)  NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)       NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint       NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='面试记录';

DROP TABLE IF EXISTS `hr_training_plan`;
CREATE TABLE `hr_training_plan` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`                  varchar(200)  NOT NULL COMMENT '培训计划名称',
    `training_type`         tinyint       NOT NULL COMMENT '类型：1-入职培训 2-技能培训 3-管理培训 4-合规培训 5-产品知识',
    `dept_ids`              varchar(500)  NULL     DEFAULT NULL COMMENT '参训部门（JSON）',
    `plan_year`             int           NOT NULL COMMENT '计划年度',
    `total_budget`          decimal(14,2) NULL     DEFAULT 0 COMMENT '培训预算',
    `process_instance_id`   varchar(64)   NULL     DEFAULT NULL COMMENT 'BPM审批',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '0-草稿 1-已批准 2-执行中 3-已完成',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训计划';

DROP TABLE IF EXISTS `hr_training_course`;
CREATE TABLE `hr_training_course` (
    `id`              bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `plan_id`         bigint        NOT NULL COMMENT '培训计划ID',
    `name`            varchar(200)  NOT NULL COMMENT '课程名称',
    `trainer`         varchar(100)  NULL     DEFAULT NULL COMMENT '讲师',
    `trainer_type`    tinyint       NULL     DEFAULT NULL COMMENT '讲师类型：1-内训师 2-外聘',
    `start_time`      datetime      NULL     DEFAULT NULL COMMENT '开始时间',
    `end_time`        datetime      NULL     DEFAULT NULL COMMENT '结束时间',
    `location`        varchar(200)  NULL     DEFAULT NULL COMMENT '培训地点',
    `cost`            decimal(14,2) NULL     DEFAULT 0 COMMENT '费用',
    `material_urls`   text          NULL     DEFAULT NULL COMMENT '培训资料（JSON）',
    `status`          tinyint       NOT NULL DEFAULT 0 COMMENT '0-待开始 1-进行中 2-已完成 3-已取消',
    `creator`         varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`         varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`     datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`         bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`       bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训课程';

DROP TABLE IF EXISTS `hr_training_record`;
CREATE TABLE `hr_training_record` (
    `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `course_id`         bigint        NOT NULL COMMENT '培训课程ID',
    `user_id`           bigint        NOT NULL COMMENT '参训人',
    `attendance`        tinyint       NOT NULL DEFAULT 0 COMMENT '出席状态：0-出席 1-缺席 2-请假',
    `exam_score`        decimal(6,2)  NULL     DEFAULT NULL COMMENT '考试成绩',
    `certificate_url`   varchar(500)  NULL     DEFAULT NULL COMMENT '证书附件',
    `evaluation`        varchar(500)  NULL     DEFAULT NULL COMMENT '培训评价',
    `creator`           varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='培训记录';

DROP TABLE IF EXISTS `hr_employee_transfer`;
CREATE TABLE `hr_employee_transfer` (
    `id`                bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `employee_id`       bigint        NOT NULL COMMENT '员工ID',
    `transfer_type`     tinyint       NOT NULL COMMENT '异动类型：1-调岗 2-调薪 3-晋升 4-降级 5-转正 6-离职',
    `effective_date`    date          NOT NULL COMMENT '生效日期',
    `old_dept_id`       bigint        NULL     DEFAULT NULL COMMENT '原部门ID',
    `new_dept_id`       bigint        NULL     DEFAULT NULL COMMENT '新部门ID',
    `old_post_id`       bigint        NULL     DEFAULT NULL COMMENT '原岗位ID',
    `new_post_id`       bigint        NULL     DEFAULT NULL COMMENT '新岗位ID',
    `old_job_level`     int           NULL     DEFAULT NULL COMMENT '原职级',
    `new_job_level`     int           NULL     DEFAULT NULL COMMENT '新职级',
    `old_salary`        decimal(14,2) NULL     DEFAULT NULL COMMENT '原薪资',
    `new_salary`        decimal(14,2) NULL     DEFAULT NULL COMMENT '新薪资',
    `reason`            text          NULL     DEFAULT NULL COMMENT '异动原因',
    `attachment_urls`   text          NULL     DEFAULT NULL COMMENT '附件',
    `status`            tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-草稿 1-审批中 2-已生效 3-已驳回',
    `creator`           varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`           varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`           bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`         bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工异动';

-- ===== 菜单 =====
-- 注意：SHR（path=/hr）一级菜单为系统已有，此处不创建

-- 清理已有菜单（防止重复执行产生重复数据）
DELETE FROM system_menu WHERE name IN (
    '人事管理',
    '员工档案', '员工档案查询', '员工档案创建', '员工档案更新', '员工档案删除',
    '绩效方案', '绩效方案查询', '绩效方案创建', '绩效方案更新', '绩效方案删除',
    '绩效评分', '绩效评分查询', '绩效评分创建', '绩效评分更新', '绩效评分删除',
    '薪酬管理', '薪酬管理查询', '薪酬管理创建', '薪酬管理更新', '薪酬管理删除',
    '招聘管理', '招聘管理查询', '招聘管理创建', '招聘管理更新', '招聘管理删除',
    '培训管理', '培训管理查询', '培训管理创建', '培训管理更新', '培训管理删除',
    '员工异动', '员工异动查询', '员工异动创建', '员工异动更新', '员工异动删除',
    'OA行政',
    '费用报销', '费用报销查询', '费用报销创建', '费用报销更新', '费用报销删除',
    '付款申请', '付款申请查询', '付款申请创建', '付款申请更新', '付款申请删除',
    '固定资产', '固定资产查询', '固定资产创建', '固定资产更新', '固定资产删除',
    '用印管理', '用印管理查询', '用印管理创建', '用印管理更新', '用印管理删除',
    '证照管理', '证照管理查询', '证照管理创建', '证照管理更新', '证照管理删除'
) AND deleted = 0;

-- HR 人事管理
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('人事管理', '', 1, 10, (SELECT t.id FROM (SELECT id FROM system_menu WHERE path = '/hr' AND parent_id = 0 AND deleted = 0 LIMIT 1) t), 'hr', 'ep:user', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @hrMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('员工档案', '', 2, 1, @hrMenuId, 'employee', 'ep:user-filled', 'hr/employee/index', 'HrEmployee', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @empMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('员工档案查询', 'system:hr-employee:query', 3, 1, @empMenuId, '', '', '', ''),
('员工档案创建', 'system:hr-employee:create', 3, 2, @empMenuId, '', '', '', ''),
('员工档案更新', 'system:hr-employee:update', 3, 3, @empMenuId, '', '', '', ''),
('员工档案删除', 'system:hr-employee:delete', 3, 4, @empMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('绩效方案', '', 2, 2, @hrMenuId, 'performance-scheme', 'ep:data-analysis', 'hr/performanceScheme/index', 'HrPerformanceScheme', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @schemeMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('绩效方案查询', 'system:hr-performance:query', 3, 1, @schemeMenuId, '', '', '', ''),
('绩效方案创建', 'system:hr-performance:create', 3, 2, @schemeMenuId, '', '', '', ''),
('绩效方案更新', 'system:hr-performance:update', 3, 3, @schemeMenuId, '', '', '', ''),
('绩效方案删除', 'system:hr-performance:delete', 3, 4, @schemeMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('绩效评分', '', 2, 3, @hrMenuId, 'performance-score', 'ep:reading', 'hr/performanceScore/index', 'HrPerformanceScore', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @scoreMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('绩效评分查询', 'system:hr-performance:query', 3, 1, @scoreMenuId, '', '', '', ''),
('绩效评分创建', 'system:hr-performance:create', 3, 2, @scoreMenuId, '', '', '', ''),
('绩效评分更新', 'system:hr-performance:update', 3, 3, @scoreMenuId, '', '', '', ''),
('绩效评分删除', 'system:hr-performance:delete', 3, 4, @scoreMenuId, '', '', '', '');

-- 薪酬管理 菜单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('薪酬管理', '', 2, 4, @hrMenuId, 'salary', 'ep:money', 'hr/salary/index', 'HrSalary', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @salaryMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('薪酬管理查询', 'system:hr-salary:query', 3, 1, @salaryMenuId, '', '', '', ''),
('薪酬管理创建', 'system:hr-salary:create', 3, 2, @salaryMenuId, '', '', '', ''),
('薪酬管理更新', 'system:hr-salary:update', 3, 3, @salaryMenuId, '', '', '', ''),
('薪酬管理删除', 'system:hr-salary:delete', 3, 4, @salaryMenuId, '', '', '', '');

-- 招聘管理 菜单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('招聘管理', '', 2, 5, @hrMenuId, 'recruitment', 'ep:postcard', 'hr/recruitment/index', 'HrRecruitment', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @recruitMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('招聘管理查询', 'system:hr-recruitment:query', 3, 1, @recruitMenuId, '', '', '', ''),
('招聘管理创建', 'system:hr-recruitment:create', 3, 2, @recruitMenuId, '', '', '', ''),
('招聘管理更新', 'system:hr-recruitment:update', 3, 3, @recruitMenuId, '', '', '', ''),
('招聘管理删除', 'system:hr-recruitment:delete', 3, 4, @recruitMenuId, '', '', '', '');

-- 培训管理 菜单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('培训管理', '', 2, 6, @hrMenuId, 'training', 'ep:notebook', 'hr/training/index', 'HrTraining', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @trainingMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('培训管理查询', 'system:hr-training:query', 3, 1, @trainingMenuId, '', '', '', ''),
('培训管理创建', 'system:hr-training:create', 3, 2, @trainingMenuId, '', '', '', ''),
('培训管理更新', 'system:hr-training:update', 3, 3, @trainingMenuId, '', '', '', ''),
('培训管理删除', 'system:hr-training:delete', 3, 4, @trainingMenuId, '', '', '', '');

-- 员工异动 菜单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('员工异动', '', 2, 7, @hrMenuId, 'employee-transfer', 'ep:switch', 'hr/employeeTransfer/index', 'HrEmployeeTransfer', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @transferMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('员工异动查询', 'system:hr-employee-transfer:query', 3, 1, @transferMenuId, '', '', '', ''),
('员工异动创建', 'system:hr-employee-transfer:create', 3, 2, @transferMenuId, '', '', '', ''),
('员工异动更新', 'system:hr-employee-transfer:update', 3, 3, @transferMenuId, '', '', '', ''),
('员工异动删除', 'system:hr-employee-transfer:delete', 3, 4, @transferMenuId, '', '', '', '');

-- OA行政 菜单
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted)
VALUES ('OA行政', '', 1, 20, (SELECT t.id FROM (SELECT id FROM system_menu WHERE path = '/hr' AND parent_id = 0 AND deleted = 0 LIMIT 1) t), 'oa', 'ep:office-building', '', '', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @oaMenuId = LAST_INSERT_ID();

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('固定资产', '', 2, 1, @oaMenuId, 'fixed-asset', 'ep:box', 'system/oa/asset/index', 'SystemOaFixedAsset', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @assetMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('固定资产查询', 'system:oa-asset:query', 3, 1, @assetMenuId, '', '', '', ''),
('固定资产创建', 'system:oa-asset:create', 3, 2, @assetMenuId, '', '', '', ''),
('固定资产更新', 'system:oa-asset:update', 3, 3, @assetMenuId, '', '', '', ''),
('固定资产删除', 'system:oa-asset:delete', 3, 4, @assetMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('用印管理', '', 2, 2, @oaMenuId, 'seal', 'ep:stamp', 'system/oa/seal/index', 'SystemOaSeal', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @sealMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('用印管理查询', 'bpm:oa-seal:query', 3, 1, @sealMenuId, '', '', '', ''),
('用印管理创建', 'bpm:oa-seal:create', 3, 2, @sealMenuId, '', '', '', ''),
('用印管理更新', 'bpm:oa-seal:update', 3, 3, @sealMenuId, '', '', '', ''),
('用印管理删除', 'bpm:oa-seal:delete', 3, 4, @sealMenuId, '', '', '', '');

INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('证照管理', '', 2, 3, @oaMenuId, 'certificate', 'ep:document-copy', 'system/oa/certificate/index', 'SystemOaCertificate', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @certMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('证照管理查询', 'system:oa-certificate:query', 3, 1, @certMenuId, '', '', '', ''),
('证照管理创建', 'system:oa-certificate:create', 3, 2, @certMenuId, '', '', '', ''),
('证照管理更新', 'system:oa-certificate:update', 3, 3, @certMenuId, '', '', '', ''),
('证照管理删除', 'system:oa-certificate:delete', 3, 4, @certMenuId, '', '', '', '');

-- 费用报销（BpmOaExpenseController，按钮权限 bpm:oa-expense:* 与 @PreAuthorize 一致）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('费用报销', '', 2, 4, @oaMenuId, 'expense', 'ep:wallet-filled', 'system/oa/expense/index', 'SystemOaExpense', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @oaExpenseMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('费用报销查询', 'bpm:oa-expense:query', 3, 1, @oaExpenseMenuId, '', '', '', ''),
('费用报销创建', 'bpm:oa-expense:create', 3, 2, @oaExpenseMenuId, '', '', '', ''),
('费用报销更新', 'bpm:oa-expense:update', 3, 3, @oaExpenseMenuId, '', '', '', ''),
('费用报销删除', 'bpm:oa-expense:delete', 3, 4, @oaExpenseMenuId, '', '', '', '');

-- 付款申请（BpmOaPaymentRequestController，按钮权限 bpm:oa-payment-request:*）
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator, create_time, updater, update_time, deleted) VALUES
('付款申请', '', 2, 5, @oaMenuId, 'payment-request', 'ep:money', 'system/oa/payment-request/index', 'SystemOaPaymentRequest', 0, b'1', b'1', b'1', '1', NOW(), '1', NOW(), b'0');
SET @oaPayReqMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES
('付款申请查询', 'bpm:oa-payment-request:query', 3, 1, @oaPayReqMenuId, '', '', '', ''),
('付款申请创建', 'bpm:oa-payment-request:create', 3, 2, @oaPayReqMenuId, '', '', '', ''),
('付款申请更新', 'bpm:oa-payment-request:update', 3, 3, @oaPayReqMenuId, '', '', '', ''),
('付款申请删除', 'bpm:oa-payment-request:delete', 3, 4, @oaPayReqMenuId, '', '', '', '');

-- ===== HR + OA 菜单分配给超级管理员（role_id=1） =====
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.id IN (
    @hrMenuId, @empMenuId, @schemeMenuId, @scoreMenuId, @salaryMenuId,
    @recruitMenuId, @trainingMenuId, @transferMenuId,
    @oaMenuId, @assetMenuId, @sealMenuId, @certMenuId,
    @oaExpenseMenuId, @oaPayReqMenuId
  );

-- HR + OA 按钮权限分配给超级管理员
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.type = 3
  AND m.parent_id IN (
    @empMenuId, @schemeMenuId, @scoreMenuId, @salaryMenuId,
    @recruitMenuId, @trainingMenuId, @transferMenuId,
    @assetMenuId, @sealMenuId, @certMenuId,
    @oaExpenseMenuId, @oaPayReqMenuId
  );

-- ===== 签收确认 DDL =====
DROP TABLE IF EXISTS `erp_delivery_confirmation`;
CREATE TABLE `erp_delivery_confirmation` (
    `id`                    bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `confirmation_no`       varchar(50)   NOT NULL COMMENT '签收确认单号',
    `sale_out_id`           bigint        NOT NULL COMMENT '销售出库单ID',
    `customer_id`           bigint        NOT NULL COMMENT '客户ID',
    `dealer_id`             bigint        NULL     DEFAULT NULL COMMENT '经销商ID',
    `confirmation_token`    varchar(64)   NOT NULL COMMENT '签收令牌(唯一)',
    `confirm_time`          datetime      NULL     DEFAULT NULL COMMENT '签收时间',
    `confirm_method`        tinyint       NULL     DEFAULT NULL COMMENT '签收方式：1-H5签收 2-销售代确认',
    `signer_name`           varchar(100)  NULL     DEFAULT NULL COMMENT '签收人姓名',
    `signer_phone`          varchar(20)   NULL     DEFAULT NULL COMMENT '签收人电话',
    `photo_urls`            text          NULL     DEFAULT NULL COMMENT '签收照片JSON',
    `credit_term_days`      int           NOT NULL DEFAULT 30 COMMENT '账期天数',
    `due_date`              date          NULL     DEFAULT NULL COMMENT '应收日(签收日+账期)',
    `status`                tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0-待签收 1-已签收 2-已过期',
    `remark`                varchar(500)  NULL     DEFAULT NULL COMMENT '备注',
    `creator`               varchar(64)   NULL     DEFAULT '' COMMENT '创建者',
    `create_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updater`               varchar(64)   NULL     DEFAULT '' COMMENT '更新者',
    `update_time`           datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`               bit(1)        NOT NULL DEFAULT b'0' COMMENT '是否删除',
    `tenant_id`             bigint        NOT NULL DEFAULT 0 COMMENT '租户编号',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_token` (`confirmation_token`),
    KEY `idx_sale_out_id` (`sale_out_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='签收确认';

-- 签收确认菜单（挂在ERP销售管理下）
DELETE FROM system_menu WHERE name IN ('签收确认', '签收确认查询', '签收确认创建', '签收确认更新', '签收确认删除') AND deleted = 0;
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('签收确认', '', 2, 10, (SELECT t.id FROM (SELECT id FROM system_menu WHERE name = '销售管理' AND deleted = 0 LIMIT 1) t), 'delivery-confirmation', 'ep:finished', 'erp/sale/deliveryConfirmation/index', 'ErpDeliveryConfirmation');
SET @dcMenuId = LAST_INSERT_ID();
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('签收确认查询', 'erp:delivery-confirmation:query', 3, 1, @dcMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('签收确认创建', 'erp:delivery-confirmation:create', 3, 2, @dcMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('签收确认更新', 'erp:delivery-confirmation:update', 3, 3, @dcMenuId, '', '', '', '');
INSERT INTO system_menu(name, permission, type, sort, parent_id, path, icon, component, component_name) VALUES ('签收确认删除', 'erp:delivery-confirmation:delete', 3, 4, @dcMenuId, '', '', '', '');



-- ===== 来源: erp-finance-accounting.sql =====
-- ERP 专业财务会计模块 - 建表 SQL
-- 基于中国《企业会计准则》设计

-- =============================================
-- ERP 专业财务会计模块 - 建表 SQL
-- 基于中国《企业会计准则》设计，所有代码原创
-- =============================================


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

-- ===== 来源: erp-finance-accounting-menu.sql =====
-- ERP 专业财务会计模块 - 菜单权限 SQL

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
VALUES ('银行账户', '', 2, 2, @bank_direct_parent_id, 'bank-account', 'ep:wallet', 'erp/finance/bankaccount/index', 'ErpBankAccount', 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0');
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

-- ===== CRM 模块菜单分配给超级管理员（role_id=1） =====
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.id IN (
    @compliance_menu_id, @reg_cert_menu_id, @udi_trace_menu_id, @dealer_qual_menu_id, @adverse_event_menu_id,
    @channel_menu_id, @dealer_menu_id, @policy_menu_id, @filing_menu_id,
    @dept_menu_id, @doctor_menu_id, @competitor_menu_id,
    @marketingMenuId, @academicEventMenuId, @demoStockMenuId, @trainingMenuId,
    @serviceQualityMenuId, @qualityComplaintMenuId, @productRecallMenuId,
    @incentiveMenuId, @salesTargetMenuId, @commissionRuleMenuId, @commissionRecordMenuId,
    @rebatePolicyMenuId, @rebateRecordMenuId
  );

-- CRM 按钮权限分配给超级管理员
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.type = 3
  AND m.parent_id IN (
    @reg_cert_menu_id, @udi_trace_menu_id, @dealer_qual_menu_id, @adverse_event_menu_id,
    @dealer_menu_id, @policy_menu_id, @filing_menu_id,
    @dept_menu_id, @doctor_menu_id, @competitor_menu_id,
    @academicEventMenuId, @demoStockMenuId, @trainingMenuId,
    @qualityComplaintMenuId, @productRecallMenuId,
    @salesTargetMenuId, @commissionRuleMenuId, @commissionRecordMenuId,
    @rebatePolicyMenuId, @rebateRecordMenuId
  );

-- ===== ERP 模块菜单分配给超级管理员（role_id=1） =====
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.id IN (
    @batchMenuId, @locationMenuId,
    @invoiceMenuId, @invoiceListMenuId, @invoiceApplyMenuId,
    @priceMenuId,
    @qualityMenuId, @templateMenuId, @inspectionMenuId,
    @signMenuId,
    @productionMenuId, @bomMenuId, @workOrderMenuId, @pickingMenuId,
    @dcMenuId
  );

-- ERP 按钮权限分配给超级管理员
INSERT INTO system_role_menu (role_id, menu_id, creator, create_time, updater, update_time, deleted, tenant_id)
SELECT 1, m.id, '1', NOW(), '1', NOW(), b'0', 1
FROM system_menu m
WHERE m.deleted = b'0'
  AND m.type = 3
  AND m.parent_id IN (
    @batchMenuId, @locationMenuId,
    @invoiceListMenuId, @invoiceApplyMenuId,
    @priceMenuId,
    @templateMenuId, @inspectionMenuId,
    @signMenuId,
    @bomMenuId, @workOrderMenuId, @pickingMenuId,
    @dcMenuId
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



-- ===== 来源: erp-bank-direct-connect.sql =====
-- ERP 银企直连模块 DDL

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


-- ===================== 幂等 ALTER TABLE（防止重复添加列/索引报错） =====================

-- Helper procedure: add column if not exists
DROP PROCEDURE IF EXISTS `_add_column_if_not_exists`;
DELIMITER $$
CREATE PROCEDURE `_add_column_if_not_exists`(
    IN p_table VARCHAR(200),
    IN p_column VARCHAR(200),
    IN p_definition TEXT
)
BEGIN
    DECLARE col_count INT;
    SELECT COUNT(*) INTO col_count
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = p_table
      AND COLUMN_NAME = p_column;
    IF col_count = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN ', p_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- Helper procedure: add index if not exists
DROP PROCEDURE IF EXISTS `_add_index_if_not_exists`;
DELIMITER $$
CREATE PROCEDURE `_add_index_if_not_exists`(
    IN p_table VARCHAR(200),
    IN p_index VARCHAR(200),
    IN p_definition TEXT
)
BEGIN
    DECLARE idx_count INT;
    SELECT COUNT(*) INTO idx_count
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = p_table
      AND INDEX_NAME = p_index;
    IF idx_count = 0 THEN
        SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD ', p_definition);
        PREPARE stmt FROM @ddl;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL _add_column_if_not_exists('crm_follow_up_record', 'attendance_id', '`attendance_id` bigint DEFAULT NULL COMMENT \'关联考勤ID\'');
CALL _add_index_if_not_exists('crm_follow_up_record', 'idx_attendance', 'INDEX `idx_attendance` (`attendance_id`)');
CALL _add_column_if_not_exists('crm_business', 'source_type', '`source_type` tinyint DEFAULT 1 COMMENT \'来源类型：1-手动创建 2-拜访自动生成 3-报告自动生成\'');
CALL _add_column_if_not_exists('crm_business', 'source_id', '`source_id` bigint DEFAULT NULL COMMENT \'来源ID\'');
CALL _add_column_if_not_exists('crm_contract', 'sign_status', '`sign_status` tinyint DEFAULT 0 COMMENT \'电子签署状态：0-未发起 1-签署中 2-已签署 3-已拒签 4-已撤回\'');
CALL _add_column_if_not_exists('crm_contract', 'signed_file_url', '`signed_file_url` varchar(500) DEFAULT NULL COMMENT \'签署完成文件URL\'');
CALL _add_column_if_not_exists('crm_customer', 'customer_type', '`customer_type` TINYINT          NULL COMMENT \'客户类型：1-医院 2-视光中心 3-眼科诊所 4-经销商\'');
CALL _add_column_if_not_exists('crm_customer', 'hospital_level', '`hospital_level` TINYINT          NULL COMMENT \'医院等级：1-三甲 2-三乙 3-二甲 4-二乙 5-一甲 6-一乙 7-未评级\'');
CALL _add_column_if_not_exists('crm_customer', 'bed_count', '`bed_count` INT              NULL COMMENT \'床位数\'');
CALL _add_column_if_not_exists('crm_customer', 'annual_purchase', '`annual_purchase` DECIMAL(19, 4)   NULL COMMENT \'年采购额（万元）\'');
CALL _add_column_if_not_exists('crm_customer', 'parent_customer_id', '`parent_customer_id` BIGINT           NULL COMMENT \'上级客户ID（集团→分院层级）\'');
CALL _add_column_if_not_exists('crm_customer', 'credit_limit', '`credit_limit` decimal(24,6) DEFAULT NULL COMMENT \'信用额度（元）\'');
CALL _add_column_if_not_exists('crm_customer', 'used_credit', '`used_credit` decimal(24,6) DEFAULT 0 COMMENT \'已用信用额度（元）\'');
CALL _add_column_if_not_exists('erp_sale_order', 'contract_id', '`contract_id` bigint DEFAULT NULL COMMENT \'CRM合同编号（来源）\'');
CALL _add_column_if_not_exists('erp_sale_order', 'source_type', '`source_type` int DEFAULT \'1\' COMMENT \'来源类型：1-手动 2-合同自动\'');
CALL _add_column_if_not_exists('crm_product', 'erp_product_id', '`erp_product_id` bigint DEFAULT NULL COMMENT \'ERP产品编号（关联ERP产品主数据）\'');
CALL _add_column_if_not_exists('erp_stock', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_stock', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_index_if_not_exists('erp_stock', 'idx_batch_id', 'INDEX `idx_batch_id` (`batch_id`)');
CALL _add_index_if_not_exists('erp_stock', 'idx_location_id', 'INDEX `idx_location_id` (`location_id`)');
CALL _add_column_if_not_exists('erp_stock_in_item', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_stock_in_item', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_column_if_not_exists('erp_stock_out_item', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_stock_out_item', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_column_if_not_exists('erp_stock_move_item', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_stock_move_item', 'from_location_id', '`from_location_id` bigint DEFAULT NULL COMMENT \'调出库位编号\'');
CALL _add_column_if_not_exists('erp_stock_move_item', 'to_location_id', '`to_location_id` bigint DEFAULT NULL COMMENT \'调入库位编号\'');
CALL _add_column_if_not_exists('erp_stock_check_item', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_stock_check_item', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_column_if_not_exists('erp_stock_record', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_stock_record', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_column_if_not_exists('erp_sale_out_items', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_sale_out_items', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_column_if_not_exists('erp_purchase_in_items', 'batch_id', '`batch_id` bigint DEFAULT NULL COMMENT \'批次编号\'');
CALL _add_column_if_not_exists('erp_purchase_in_items', 'location_id', '`location_id` bigint DEFAULT NULL COMMENT \'库位编号\'');
CALL _add_column_if_not_exists('erp_sale_out', 'logistics_company', '`logistics_company` varchar(100) DEFAULT NULL COMMENT \'物流公司\'');
CALL _add_column_if_not_exists('erp_sale_out', 'tracking_no', '`tracking_no` varchar(100) DEFAULT NULL COMMENT \'物流单号\'');
CALL _add_column_if_not_exists('erp_sale_out', 'shipping_date', '`shipping_date` datetime DEFAULT NULL COMMENT \'发货日期\'');
CALL _add_index_if_not_exists('erp_sale_out', 'idx_tracking_no', 'INDEX `idx_tracking_no` (`tracking_no`)');
CALL _add_column_if_not_exists('erp_sale_order', 'dealer_id', '`dealer_id` BIGINT DEFAULT NULL COMMENT \'经销商编号\'');
CALL _add_column_if_not_exists('erp_sale_order', 'filing_id', '`filing_id` BIGINT DEFAULT NULL COMMENT \'项目报备编号\'');
CALL _add_column_if_not_exists('erp_product', 'procurement_type', '`procurement_type` tinyint DEFAULT 2 COMMENT \'采购类型：1-自产 2-外采 3-委外加工\'');
CALL _add_column_if_not_exists('erp_product', 'bom_id', '`bom_id` bigint DEFAULT NULL COMMENT \'BOM编号（自产品必填）\'');
CALL _add_column_if_not_exists('erp_stock_in', 'work_order_id', '`work_order_id` bigint DEFAULT NULL COMMENT \'关联工单ID（生产完工入库）\'');
CALL _add_column_if_not_exists('erp_sale_order', 'currency_code', '`currency_code` varchar(10) DEFAULT \'CNY\' COMMENT \'币种代码\'');
CALL _add_column_if_not_exists('erp_purchase_order', 'currency_code', '`currency_code` varchar(10) DEFAULT \'CNY\' COMMENT \'币种代码\'');


-- Cleanup helper procedures
DROP PROCEDURE IF EXISTS `_add_column_if_not_exists`;
DROP PROCEDURE IF EXISTS `_add_index_if_not_exists`;

SET SQL_SAFE_UPDATES = 1;
SET FOREIGN_KEY_CHECKS = 1;
