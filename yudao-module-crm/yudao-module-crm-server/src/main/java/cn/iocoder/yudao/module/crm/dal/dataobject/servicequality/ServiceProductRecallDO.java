package cn.iocoder.yudao.module.crm.dal.dataobject.servicequality;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * CRM 产品召回 DO
 *
 * @author yudao
 */
@TableName(value = "service_product_recall")
@KeySequence("service_product_recall_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProductRecallDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 召回编号
     */
    private String recallNo;
    /**
     * 产品编号 → erp_product.id
     */
    private Long productId;
    /**
     * 召回批次
     */
    private String batchNo;
    /**
     * 召回原因
     */
    private String reason;
    /**
     * 关联不良事件
     */
    private Long adverseEventId;
    /**
     * 涉及经销商（JSON）
     */
    private String affectedDealerIds;
    /**
     * 涉及医院（JSON）
     */
    private String affectedCustomerIds;
    /**
     * 通知状态：0-未通知 1-已通知
     */
    private Integer notifyStatus;
    /**
     * 应回收数量
     */
    private Integer recallCount;
    /**
     * 已回收数量
     */
    private Integer returnedCount;
    /**
     * 回收率（计算字段）
     */
    private BigDecimal returnRate;
    /**
     * 状态：0-进行中 1-已完成
     */
    private Integer status;

}
