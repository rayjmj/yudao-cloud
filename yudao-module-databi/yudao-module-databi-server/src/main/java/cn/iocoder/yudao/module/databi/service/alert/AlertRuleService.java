package cn.iocoder.yudao.module.databi.service.alert;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.databi.engine.alert.AlertCheckEngine;

import jakarta.validation.Valid;

/**
 * DataBI 告警规则 Service 接口
 *
 * @author DataBI
 */
public interface AlertRuleService {

    /**
     * 创建告警规则
     *
     * @param rule 告警规则信息
     * @return 编号
     */
    Long createAlertRule(@Valid AlertRuleDO rule);

    /**
     * 更新告警规则
     *
     * @param rule 更新信息
     */
    void updateAlertRule(@Valid AlertRuleDO rule);

    /**
     * 删除告警规则
     *
     * @param id 编号
     */
    void deleteAlertRule(Long id);

    /**
     * 获得告警规则分页
     *
     * @param pageParam 分页参数
     * @return 告警规则分页
     */
    PageResult<AlertRuleDO> getAlertRulePage(PageParam pageParam);

    /**
     * 手动测试告警规则
     *
     * @param id 告警规则编号
     * @return 检查结果
     */
    AlertCheckEngine.AlertCheckResult testAlert(Long id);

}
