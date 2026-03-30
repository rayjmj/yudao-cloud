package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * ERP 会计期间 DO
 */
@TableName("erp_fiscal_period")
@KeySequence("erp_fiscal_period_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpFiscalPeriodDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 关联会计年度
     */
    private Long fiscalYearId;
    /**
     * 期间名称，如"2026年3月"
     */
    private String name;
    /**
     * 期间序号（1-12）
     */
    private Integer periodNo;
    /**
     * 期间起始日期
     */
    private LocalDate startDate;
    /**
     * 期间结束日期
     */
    private LocalDate endDate;
    /**
     * 是否已关闭
     */
    private Boolean closed;

}
