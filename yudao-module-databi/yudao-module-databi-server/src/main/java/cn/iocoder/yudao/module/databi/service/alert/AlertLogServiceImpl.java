package cn.iocoder.yudao.module.databi.service.alert;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertLogDO;
import cn.iocoder.yudao.module.databi.dal.mysql.alert.AlertLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * DataBI 告警日志 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class AlertLogServiceImpl implements AlertLogService {

    private final AlertLogMapper alertLogMapper;

    @Override
    public PageResult<AlertLogDO> getPage(Long ruleId, PageParam pageParam) {
        return alertLogMapper.selectPage(pageParam, new LambdaQueryWrapper<AlertLogDO>()
                .eq(ruleId != null, AlertLogDO::getRuleId, ruleId)
                .orderByDesc(AlertLogDO::getId));
    }

    @Override
    public void createLog(AlertLogDO alertLog) {
        alertLogMapper.insert(alertLog);
    }

}
