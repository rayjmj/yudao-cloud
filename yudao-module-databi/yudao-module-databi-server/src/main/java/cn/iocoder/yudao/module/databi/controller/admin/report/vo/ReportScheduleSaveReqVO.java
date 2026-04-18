package cn.iocoder.yudao.module.databi.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "管理后台 - 报表调度创建/修改 Request VO")
@Data
public class ReportScheduleSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "报表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "每日销售报表")
    @NotBlank(message = "报表名称不能为空")
    private String name;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资源类型不能为空")
    private Integer resourceType;

    @Schema(description = "资源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "资源编号不能为空")
    private Long resourceId;

    @Schema(description = "Cron表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0 8 * * *")
    @NotBlank(message = "Cron表达式不能为空")
    private String cronExpr;

    @Schema(description = "发送渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "email")
    @NotBlank(message = "发送渠道不能为空")
    private String channel;

    @Schema(description = "渠道配置")
    private Map<String, Object> channelConfig;

    @Schema(description = "导出格式", example = "pdf")
    private String format;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

}
