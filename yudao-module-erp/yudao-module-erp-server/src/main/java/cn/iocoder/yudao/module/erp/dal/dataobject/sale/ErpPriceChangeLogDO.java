package cn.iocoder.yudao.module.erp.dal.dataobject.sale;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ERP 调价记录 DO
 *
 * @author yudao
 */
@TableName("erp_price_change_log")
@KeySequence("erp_price_change_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpPriceChangeLogDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 产品价目编号
     */
    private Long productPriceId;

    /**
     * 产品编号
     */
    private Long productId;

    /**
     * 价格类型
     */
    private Integer priceType;

    /**
     * 调价前价格
     */
    private BigDecimal oldPrice;

    /**
     * 调价后价格
     */
    private BigDecimal newPrice;

    /**
     * 操作人
     */
    private Long operatorId;

    /**
     * 调价时间
     */
    private LocalDateTime changeTime;

    /**
     * 审批流程实例编号（特价审批）
     */
    private String processInstanceId;

    /**
     * 备注
     */
    private String remark;

}
