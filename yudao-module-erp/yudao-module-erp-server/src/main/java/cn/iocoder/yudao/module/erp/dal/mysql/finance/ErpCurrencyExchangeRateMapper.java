package cn.iocoder.yudao.module.erp.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCurrencyExchangeRateDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ErpCurrencyExchangeRateMapper extends BaseMapperX<ErpCurrencyExchangeRateDO> {

    default PageResult<ErpCurrencyExchangeRateDO> selectPage(PageParam pageParam,
                                                              String fromCurrency, String toCurrency) {
        return selectPage(pageParam, new LambdaQueryWrapperX<ErpCurrencyExchangeRateDO>()
                .eqIfPresent(ErpCurrencyExchangeRateDO::getFromCurrency, fromCurrency)
                .eqIfPresent(ErpCurrencyExchangeRateDO::getToCurrency, toCurrency)
                .orderByDesc(ErpCurrencyExchangeRateDO::getEffectiveDate));
    }

    default List<ErpCurrencyExchangeRateDO> selectListByFromCurrency(String fromCurrency) {
        return selectList(new LambdaQueryWrapperX<ErpCurrencyExchangeRateDO>()
                .eq(ErpCurrencyExchangeRateDO::getFromCurrency, fromCurrency)
                .orderByDesc(ErpCurrencyExchangeRateDO::getEffectiveDate));
    }

    default ErpCurrencyExchangeRateDO selectLatestRate(String fromCurrency, String toCurrency, LocalDate date) {
        return selectOne(new LambdaQueryWrapperX<ErpCurrencyExchangeRateDO>()
                .eq(ErpCurrencyExchangeRateDO::getFromCurrency, fromCurrency)
                .eq(ErpCurrencyExchangeRateDO::getToCurrency, toCurrency)
                .le(ErpCurrencyExchangeRateDO::getEffectiveDate, date)
                .orderByDesc(ErpCurrencyExchangeRateDO::getEffectiveDate)
                .last("LIMIT 1"));
    }

}
