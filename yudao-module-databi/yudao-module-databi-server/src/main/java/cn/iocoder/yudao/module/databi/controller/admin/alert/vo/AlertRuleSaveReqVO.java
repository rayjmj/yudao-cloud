package cn.iocoder.yudao.module.databi.controller.admin.alert.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;

@Schema(description = "管理后台 - 告警规则创建/修改 Request VO")
@Data
public class AlertRuleSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "库存不足告警")
    @NotBlank(message = "规则名称不能为空")
    private String name;

    @Schema(description = "数据集编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "数据集编号不能为空")
    private Long datasetId;

    @Schema(description = "度量字段编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "度量字段编号不能为空")
    private Long metricFieldId;

    @Schema(description = "聚合方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "SUM")
    @NotBlank(message = "聚合方式不能为空")
    private String aggregation;

    @Schema(description = "条件操作符", requiredMode = Schema.RequiredMode.REQUIRED, example = "LT")
    @NotBlank(message = "条件操作符不能为空")
    private String conditionOp;

    @Schema(description = "阈值", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "阈值不能为空")
    private BigDecimal threshold;

    @Schema(description = "检查Cron表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0 */5 * * *")
    @NotBlank(message = "检查Cron表达式不能为空")
    private String checkCron;

    @Schema(description = "通知渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "email")
    @NotBlank(message = "通知渠道不能为空")
    private String notifyChannel;

    @Schema(description = "通知配置")
    private Map<String, Object> notifyConfig;

    @Schema(description = "冷却时间(分钟)", example = "60")
    private Integer cooldownMinutes;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

}
