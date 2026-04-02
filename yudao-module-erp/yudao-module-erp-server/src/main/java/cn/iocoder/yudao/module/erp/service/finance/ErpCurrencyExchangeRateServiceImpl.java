package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpCurrencyExchangeRateSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCurrencyExchangeRateDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpCurrencyExchangeRateMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

/**
 * ERP 汇率 Service 实现
 */
@Service
@Validated
public class ErpCurrencyExchangeRateServiceImpl implements ErpCurrencyExchangeRateService {

    @Resource
    private ErpCurrencyExchangeRateMapper currencyExchangeRateMapper;

    @Override
    public Long createExchangeRate(ErpCurrencyExchangeRateSaveReqVO createReqVO) {
        ErpCurrencyExchangeRateDO exchangeRate = BeanUtils.toBean(createReqVO, ErpCurrencyExchangeRateDO.class);
        currencyExchangeRateMapper.insert(exchangeRate);
        return exchangeRate.getId();
    }

    @Override
    public void updateExchangeRate(ErpCurrencyExchangeRateSaveReqVO updateReqVO) {
        validateExchangeRateExists(updateReqVO.getId());
        ErpCurrencyExchangeRateDO updateObj = BeanUtils.toBean(updateReqVO, ErpCurrencyExchangeRateDO.class);
        currencyExchangeRateMapper.updateById(updateObj);
    }

    @Override
    public void deleteExchangeRate(Long id) {
        validateExchangeRateExists(id);
        currencyExchangeRateMapper.deleteById(id);
    }

    private void validateExchangeRateExists(Long id) {
        if (id == null || currencyExchangeRateMapper.selectById(id) == null) {
            throw exception(CURRENCY_EXCHANGE_RATE_NOT_EXISTS);
        }
    }

    @Override
    public ErpCurrencyExchangeRateDO getExchangeRate(Long id) {
        return currencyExchangeRateMapper.selectById(id);
    }

    @Override
    public PageResult<ErpCurrencyExchangeRateDO> getExchangeRatePage(PageParam pageParam,
                                                                      String fromCurrency, String toCurrency) {
        return currencyExchangeRateMapper.selectPage(pageParam, fromCurrency, toCurrency);
    }

    @Override
    public List<ErpCurrencyExchangeRateDO> getExchangeRateList(String fromCurrency) {
        return currencyExchangeRateMapper.selectListByFromCurrency(fromCurrency);
    }

    @Override
    public BigDecimal getLatestRate(String fromCurrency, String toCurrency, LocalDate date) {
        ErpCurrencyExchangeRateDO rateDO = currencyExchangeRateMapper.selectLatestRate(fromCurrency, toCurrency, date);
        return rateDO != null ? rateDO.getExchangeRate() : null;
    }

}
