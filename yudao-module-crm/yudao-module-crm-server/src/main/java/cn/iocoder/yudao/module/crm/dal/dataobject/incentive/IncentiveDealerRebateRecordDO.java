package cn.iocoder.yudao.module.crm.dal.dataobject.incentive;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 返利核算记录 DO
 */
@TableName(value = "incentive_dealer_rebate_record")
@KeySequence("incentive_dealer_rebate_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncentiveDealerRebateRecordDO extends BaseDO {

    @TableId
    private Long id;
    /** 经销商 */
    private Long dealerId;
    /** 适用政策 */
    private Long policyId;
    /** 核算期间 */
    private String periodValue;
    /** 累计进货额 */
    private BigDecimal purchaseAmount;
    /** 应返金额 */
    private BigDecimal rebateAmount;
    /** BPM审批 */
    private String processInstanceId;
    /** 审批状态 */
    private Integer auditStatus;
    /** 兑付方式：1-现金 2-抵扣货款 */
    private Integer settleType;
    /** ERP应付单ID */
    private Long paymentId;

}
