package cn.iocoder.yudao.module.crm.dal.dataobject.incentive;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 提成明细 DO
 */
@TableName(value = "incentive_commission_record")
@KeySequence("incentive_commission_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncentiveCommissionRecordDO extends BaseDO {

    @TableId
    private Long id;
    /** 销售员 → AdminUser */
    private Long userId;
    /** 期间（如 "2026-03"） */
    private String periodValue;
    /** 适用规则 */
    private Long ruleId;
    /** 计提基数（回款额或出货额） */
    private BigDecimal baseAmount;
    /** 提成金额 */
    private BigDecimal commissionAmount;
    /** BPM审批 */
    private String processInstanceId;
    /** 审批状态 */
    private Integer auditStatus;
    /** ERP付款单ID */
    private Long paymentId;
    /** 付款状态 */
    private Integer paymentStatus;

}
