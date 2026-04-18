package cn.iocoder.yudao.module.databi.dal.dataobject.alert;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DataBI 预警日志 DO
 *
 * @author DataBI
 */
@TableName("databi_alert_log")
@KeySequence("databi_alert_log_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertLogDO implements Serializable {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 规则编号
     *
     * 关联 {@link AlertRuleDO#getId()}
     */
    private Long ruleId;
    /**
     * 触发值
     */
    private BigDecimal triggerValue;
    /**
     * 阈值
     */
    private BigDecimal threshold;
    /**
     * 通知结果
     */
    private Integer notifyResult;
    /**
     * 通知消息
     */
    private String notifyMessage;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 租户编号
     */
    private Long tenantId;

}
