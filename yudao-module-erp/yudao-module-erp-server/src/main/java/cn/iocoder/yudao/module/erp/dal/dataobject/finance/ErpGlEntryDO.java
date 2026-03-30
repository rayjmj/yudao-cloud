package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ERP 总账分录 DO
 *
 * 总账分录一旦写入不可修改或删除，错误只能通过红冲（反向分录）纠正。
 */
@TableName("erp_gl_entry")
@KeySequence("erp_gl_entry_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpGlEntryDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 过账日期
     */
    private LocalDate postingDate;
    /**
     * 会计科目编号
     */
    private Long accountId;
    /**
     * 借方金额
     */
    private BigDecimal debitAmount;
    /**
     * 贷方金额
     */
    private BigDecimal creditAmount;
    /**
     * 凭证来源类型（journal_entry / payment / receipt 等）
     */
    private String voucherType;
    /**
     * 凭证来源 ID
     */
    private Long voucherId;
    /**
     * 凭证来源单号（冗余）
     */
    private String voucherNo;
    /**
     * 会计年度编号
     */
    private Long fiscalYearId;
    /**
     * 会计期间编号
     */
    private Long fiscalPeriodId;
    /**
     * 成本中心编号
     */
    private Long costCenterId;
    /**
     * 摘要
     */
    private String remark;
    /**
     * 是否为红冲分录
     */
    private Boolean isReversed;
    /**
     * 被红冲的原分录 ID
     */
    private Long reversedEntryId;

}
