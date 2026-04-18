package cn.iocoder.yudao.module.databi.dal.dataobject.report;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DataBI 报表调度 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_report_schedule", autoResultMap = true)
@KeySequence("databi_report_schedule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportScheduleDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 调度名称
     */
    private String name;
    /**
     * 资源类型
     */
    private Integer resourceType;
    /**
     * 资源编号
     */
    private Long resourceId;
    /**
     * CRON 表达式
     */
    private String cronExpr;
    /**
     * 发送渠道
     */
    private String channel;
    /**
     * 渠道配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> channelConfig;
    /**
     * 导出格式
     */
    private String format;
    /**
     * 是否启用
     */
    private Boolean enabled;
    /**
     * 最后发送时间
     */
    private LocalDateTime lastSendTime;

}
