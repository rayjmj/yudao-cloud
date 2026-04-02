package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpPeriodClosingDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpPeriodClosingMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.PERIOD_CLOSING_NOT_EXISTS;

/**
 * ERP 期末结转记录 Service 实现类
 */
@Service
@Validated
public class ErpPeriodClosingServiceImpl implements ErpPeriodClosingService {

    @Resource
    private ErpPeriodClosingMapper periodClosingMapper;

    @Override
    public ErpPeriodClosingDO getPeriodClosing(Long id) {
        return periodClosingMapper.selectById(id);
    }

    @Override
    public ErpPeriodClosingDO getPeriodClosingByFiscalPeriodId(Long fiscalPeriodId) {
        return periodClosingMapper.selectByFiscalPeriodId(fiscalPeriodId);
    }

    @Override
    public PageResult<ErpPeriodClosingDO> getPeriodClosingPage(PageParam pageParam, Long fiscalYearId, Integer status) {
        return periodClosingMapper.selectPage(pageParam, new LambdaQueryWrapperX<ErpPeriodClosingDO>()
                .eqIfPresent(ErpPeriodClosingDO::getFiscalYearId, fiscalYearId)
                .eqIfPresent(ErpPeriodClosingDO::getStatus, status)
                .orderByDesc(ErpPeriodClosingDO::getId));
    }

    @Override
    public void deletePeriodClosing(Long id) {
        // 校验存在
        ErpPeriodClosingDO closing = periodClosingMapper.selectById(id);
        if (closing == null) {
            throw exception(PERIOD_CLOSING_NOT_EXISTS);
        }
        periodClosingMapper.deleteById(id);
    }

}
