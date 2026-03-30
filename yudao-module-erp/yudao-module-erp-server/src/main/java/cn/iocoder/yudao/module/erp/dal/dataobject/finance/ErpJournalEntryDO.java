package cn.iocoder.yudao.module.erp.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ERP 记账凭证 DO
 */
@TableName("erp_journal_entry")
@KeySequence("erp_journal_entry_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpJournalEntryDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 凭证编号
     */
    private String no;
    /**
     * 凭证类型：1-记账 2-收款 3-付款 4-转账
     */
    private Integer voucherType;
    /**
     * 记账日期
     */
    private LocalDate postingDate;
    /**
     * 会计年度编号
     */
    private Long fiscalYearId;
    /**
     * 会计期间编号
     */
    private Long fiscalPeriodId;
    /**
     * 合计借方
     */
    private BigDecimal totalDebit;
    /**
     * 合计贷方
     */
    private BigDecimal totalCredit;
    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.module.erp.enums.ErpAuditStatus}
     */
    private Integer status;
    /**
     * 附件 URL
     */
    private String attachmentUrl;
    /**
     * 备注
     */
    private String remark;
    /**
     * 制单人
     */
    private Long financeUserId;
    /**
     * 审核人
     */
    private Long auditorId;
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

}
