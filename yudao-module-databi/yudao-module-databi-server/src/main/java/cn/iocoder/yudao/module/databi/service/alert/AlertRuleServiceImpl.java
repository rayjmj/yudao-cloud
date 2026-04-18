package cn.iocoder.yudao.module.databi.service.alert;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.databi.dal.mysql.alert.AlertRuleMapper;
import cn.iocoder.yudao.module.databi.engine.alert.AlertCheckEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 告警规则 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class AlertRuleServiceImpl implements AlertRuleService {

    private final AlertRuleMapper alertRuleMapper;
    private final AlertCheckEngine alertCheckEngine;

    @Override
    public Long createAlertRule(AlertRuleDO rule) {
        // 默认启用
        if (rule.getEnabled() == null) {
            rule.setEnabled(true);
        }
        alertRuleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    public void updateAlertRule(AlertRuleDO rule) {
        // 校验存在
        validateAlertRuleExists(rule.getId());
        // 更新
        alertRuleMapper.updateById(rule);
    }

    @Override
    public void deleteAlertRule(Long id) {
        // 校验存在
        validateAlertRuleExists(id);
        // 删除
        alertRuleMapper.deleteById(id);
    }

    @Override
    public PageResult<AlertRuleDO> getAlertRulePage(PageParam pageParam) {
        return alertRuleMapper.selectPage(pageParam, new LambdaQueryWrapperX<AlertRuleDO>()
                .orderByDesc(AlertRuleDO::getId));
    }

    @Override
    public AlertCheckEngine.AlertCheckResult testAlert(Long id) {
        AlertRuleDO rule = validateAlertRuleExists(id);
        return alertCheckEngine.check(rule);
    }

    // ========== 校验方法 ==========

    private AlertRuleDO validateAlertRuleExists(Long id) {
        AlertRuleDO rule = alertRuleMapper.selectById(id);
        if (rule == null) {
            throw exception(ALERT_RULE_NOT_EXISTS);
        }
        return rule;
    }

}
