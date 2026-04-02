package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpCurrencyExchangeRateSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCurrencyExchangeRateDO;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * ERP 汇率 Service 接口
 */
public interface ErpCurrencyExchangeRateService {

    Long createExchangeRate(@Valid ErpCurrencyExchangeRateSaveReqVO createReqVO);

    void updateExchangeRate(@Valid ErpCurrencyExchangeRateSaveReqVO updateReqVO);

    void deleteExchangeRate(Long id);

    ErpCurrencyExchangeRateDO getExchangeRate(Long id);

    PageResult<ErpCurrencyExchangeRateDO> getExchangeRatePage(PageParam pageParam, String fromCurrency, String toCurrency);

    List<ErpCurrencyExchangeRateDO> getExchangeRateList(String fromCurrency);

    /**
     * 获取最新汇率
     *
     * @param fromCurrency 源币种
     * @param toCurrency   目标币种
     * @param date         生效日期（取该日期及之前最近的汇率）
     * @return 汇率值，如果不存在返回 null
     */
    BigDecimal getLatestRate(String fromCurrency, String toCurrency, LocalDate date);

}
