package cn.iocoder.yudao.module.crm.dal.dataobject.receivable;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * CRM 回款→收款单补偿 DO
 */
@TableName("crm_receivable_receipt_compensation")
@KeySequence("crm_receivable_receipt_compensation_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrmReceivableReceiptCompensationDO extends BaseDO {

    @TableId
    private Long id;
    /**
     * CRM 回款编号
     */
    private Long receivableId;
    /**
     * 重试次数
     */
    private Integer retryCount;
    /**
     * 最大重试次数
     */
    private Integer maxRetry;
    /**
     * 状态：0-待处理 1-处理中 2-成功 3-失败
     */
    private Integer status;
    /**
     * 错误信息
     */
    private String errorMsg;
    /**
     * 成功创建的收款单编号
     */
    private Long successReceiptId;
    /**
     * 下次重试时间
     */
    private LocalDateTime nextRetryTime;

}
