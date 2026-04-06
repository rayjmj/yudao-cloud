package cn.iocoder.yudao.module.bpm.dal.dataobject.oa;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import java.math.BigDecimal;

/**
 * OA 费用报销 DO
 */
@TableName("bpm_oa_expense")
@KeySequence("bpm_oa_expense_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmOaExpenseDO extends TenantBaseDO {
    @TableId
    private Long id;
    /** 申请人 */
    private Long userId;
    /** 报销单号 */
    private String expenseNo;
    /** 报销类型：1-差旅 2-交通 3-餐饮 4-办公用品 5-业务招待 6-通讯 7-其他 */
    private Integer expenseType;
    /** 报销总金额 */
    private BigDecimal totalAmount;
    /** 费用归属部门 */
    private Long deptId;
    /** 成本中心 */
    private Long costCenterId;
    /** 费用科目 */
    private Long accountId;
    /** 关联业务类型 */
    private String bizType;
    /** 关联业务ID */
    private Long bizId;
    /** 事由说明 */
    private String description;
    /** 附件（JSON） */
    private String attachmentUrls;
    /** BPM审批流程实例ID */
    private String processInstanceId;
    /** 状态：0-草稿 1-审批中 2-已通过 3-已驳回 4-已付款 */
    private Integer status;
    /** 预算冻结记录ID */
    private Long budgetFreezeId;
    /** ERP付款单ID */
    private Long paymentId;
    /** ERP 记账凭证编号（报销入账） */
    private Long journalEntryId;
}
