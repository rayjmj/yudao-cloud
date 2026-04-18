package cn.iocoder.yudao.module.databi.dal.dataobject.alert;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DataBI 预警规则 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_alert_rule", autoResultMap = true)
@KeySequence("databi_alert_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRuleDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 规则名称
     */
    private String name;
    /**
     * 数据集编号
     */
    private Long datasetId;
    /**
     * 指标字段编号
     */
    private Long metricFieldId;
    /**
     * 聚合方式
     */
    private String aggregation;
    /**
     * 条件运算符
     */
    private String conditionOp;
    /**
     * 阈值
     */
    private BigDecimal threshold;
    /**
     * 检查 Cron 表达式
     */
    private String checkCron;
    /**
     * 通知渠道
     */
    private String notifyChannel;
    /**
     * 通知配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> notifyConfig;
    /**
     * 冷却时间（分钟）
     */
    private Integer cooldownMinutes;
    /**
     * 是否启用
     */
    private Boolean enabled;
    /**
     * 最后触发时间
     */
    private LocalDateTime lastTriggerTime;

}
