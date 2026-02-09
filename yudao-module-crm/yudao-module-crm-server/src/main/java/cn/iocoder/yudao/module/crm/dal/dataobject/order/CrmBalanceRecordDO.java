package cn.iocoder.yudao.module.crm.dal.dataobject.order;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 余额流水 DO
 *
 * @author qoder
 */
@TableName("crm_balance_record")
@KeySequence("crm_balance_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmBalanceRecordDO extends BaseDO {

    /**
     * 流水ID
     */
    @TableId
    private Long id;
    /**
     * 客户/渠道ID
     */
    private Long customerId;
    /**
     * 客户/渠道名称
     */
    private String customerName;
    /**
     * 本源单据编码
     */
    private String sourceNo;
    /**
     * 本源单据名称
     */
    private String sourceName;
    /**
     * 流水类型：1-定金收取 2-单据调整 3-其他
     */
    private Integer recordType;
    /**
     * 更新事项
     */
    private String updateEvent;
    /**
     * 变动金额
     */
    private BigDecimal amount;
    /**
     * 原始余额
     */
    private BigDecimal originalAmount;
    /**
     * 变动金额
     */
    private BigDecimal changeAmount;
    /**
     * 变动后余额
     */
    private BigDecimal balanceAmount;
    /**
     * 流水发生时间
     */
    private LocalDateTime flowTime;
    /**
     * 备注
     */
    private String remark;

}
