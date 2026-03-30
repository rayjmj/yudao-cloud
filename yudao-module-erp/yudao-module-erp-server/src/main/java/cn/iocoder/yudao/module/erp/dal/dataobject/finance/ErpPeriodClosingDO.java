package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * ERP 期末结转 DO
 */
@TableName("erp_period_closing")
@KeySequence("erp_period_closing_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpPeriodClosingDO extends BaseDO {

    @TableId
    private Long id;
    private Long fiscalYearId;
    private Long fiscalPeriodId;
    private LocalDate closingDate;
    /** 状态：10-待结转 20-已结转 */
    private Integer status;
    /** 结转生成的记账凭证 ID */
    private Long closingEntryId;
    private String remark;

}
