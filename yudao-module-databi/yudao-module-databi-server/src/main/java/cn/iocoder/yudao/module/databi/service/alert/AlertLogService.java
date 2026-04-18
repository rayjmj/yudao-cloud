package cn.iocoder.yudao.module.databi.service.alert;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertLogDO;

/**
 * DataBI 告警日志 Service 接口
 *
 * @author DataBI
 */
public interface AlertLogService {

    /**
     * 获得告警日志分页
     *
     * @param ruleId    规则编号（可选）
     * @param pageParam 分页参数
     * @return 告警日志分页
     */
    PageResult<AlertLogDO> getPage(Long ruleId, PageParam pageParam);

    /**
     * 创建告警日志（内部方法，供告警引擎调用）
     *
     * @param log 告警日志
     */
    void createLog(AlertLogDO log);

}
