package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpPeriodClosingDO;

/**
 * ERP 期末结转记录 Service 接口
 */
public interface ErpPeriodClosingService {

    /**
     * 获得期末结转记录
     *
     * @param id 编号
     * @return 期末结转记录
     */
    ErpPeriodClosingDO getPeriodClosing(Long id);

    /**
     * 根据会计期间获得结转记录
     *
     * @param fiscalPeriodId 会计期间编号
     * @return 期末结转记录
     */
    ErpPeriodClosingDO getPeriodClosingByFiscalPeriodId(Long fiscalPeriodId);

    /**
     * 获得期末结转记录分页
     *
     * @param pageParam 分页参数
     * @param fiscalYearId 财年编号（可选）
     * @param status 状态（可选）
     * @return 期末结转记录分页
     */
    PageResult<ErpPeriodClosingDO> getPeriodClosingPage(PageParam pageParam, Long fiscalYearId, Integer status);

    /**
     * 删除期末结转记录（反结转）
     *
     * @param id 编号
     */
    void deletePeriodClosing(Long id);

}
