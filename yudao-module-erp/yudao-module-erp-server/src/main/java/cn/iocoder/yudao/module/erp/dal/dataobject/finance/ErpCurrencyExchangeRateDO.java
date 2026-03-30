package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ERP 汇率 DO
 */
@TableName("erp_currency_exchange_rate")
@KeySequence("erp_currency_exchange_rate_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpCurrencyExchangeRateDO extends BaseDO {

    @TableId
    private Long id;
    /** 源币种（如 USD） */
    private String fromCurrency;
    /** 目标币种（如 CNY） */
    private String toCurrency;
    /** 汇率 */
    private BigDecimal exchangeRate;
    /** 生效日期 */
    private LocalDate effectiveDate;

}
