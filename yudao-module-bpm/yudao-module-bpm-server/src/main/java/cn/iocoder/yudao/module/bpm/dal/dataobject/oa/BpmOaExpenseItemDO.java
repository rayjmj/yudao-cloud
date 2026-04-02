package cn.iocoder.yudao.module.bpm.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * OA 费用报销明细 DO
 */
@TableName("bpm_oa_expense_item")
@KeySequence("bpm_oa_expense_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmOaExpenseItemDO extends TenantBaseDO {
    @TableId
    private Long id;
    /** 报销单ID */
    private Long expenseId;
    /** 费用发生日期 */
    private LocalDate expenseDate;
    /** 费用类别 */
    private String category;
    /** 金额 */
    private BigDecimal amount;
    /** 发票号码 */
    private String invoiceNo;
    /** 发票类型：1-增值税专用 2-增值税普通 3-电子发票 4-其他 */
    private Integer invoiceType;
    /** 税额 */
    private BigDecimal taxAmount;
    /** 备注 */
    private String remark;
}
