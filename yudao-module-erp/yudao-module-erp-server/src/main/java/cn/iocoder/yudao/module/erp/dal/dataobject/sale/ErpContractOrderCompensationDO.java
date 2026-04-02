package cn.iocoder.yudao.module.erp.dal.dataobject.sale;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 合同创建订单失败补偿 DO
 */
@TableName("erp_contract_order_compensation")
@KeySequence("erp_contract_order_compensation_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpContractOrderCompensationDO extends BaseDO {

    @TableId
    private Long id;
    private Long contractId;
    private String contractNo;
    private Integer retryCount;
    private Integer maxRetry;
    /**
     * 状态：0-待处理 1-处理中 2-成功 3-失败
     */
    private Integer status;
    private String errorMsg;
    private Long successOrderId;
    private LocalDateTime nextRetryTime;

}
