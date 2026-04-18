package cn.iocoder.yudao.module.databi.controller.admin.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 告警规则 Response VO")
@Data
public class AlertRuleRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "库存不足告警")
    private String name;

    @Schema(description = "数据集编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long datasetId;

    @Schema(description = "度量字段编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private Long metricFieldId;

    @Schema(description = "聚合方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "SUM")
    private String aggregation;

    @Schema(description = "条件操作符", requiredMode = Schema.RequiredMode.REQUIRED, example = "LT")
    private String conditionOp;

    @Schema(description = "阈值", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private BigDecimal threshold;

    @Schema(description = "检查Cron表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0 */5 * * *")
    private String checkCron;

    @Schema(description = "通知渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "email")
    private String notifyChannel;

    @Schema(description = "通知配置")
    private Map<String, Object> notifyConfig;

    @Schema(description = "冷却时间(分钟)", example = "60")
    private Integer cooldownMinutes;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

    @Schema(description = "最后触发时间")
    private LocalDateTime lastTriggerTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
