package cn.iocoder.yudao.module.databi.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 报表调度 Response VO")
@Data
public class ReportScheduleRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "报表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "每日销售报表")
    private String name;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer resourceType;

    @Schema(description = "资源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private Long resourceId;

    @Schema(description = "Cron表达式", requiredMode = Schema.RequiredMode.REQUIRED, example = "0 8 * * *")
    private String cronExpr;

    @Schema(description = "发送渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "email")
    private String channel;

    @Schema(description = "渠道配置")
    private Map<String, Object> channelConfig;

    @Schema(description = "导出格式", example = "pdf")
    private String format;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

    @Schema(description = "最后发送时间")
    private LocalDateTime lastSendTime;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
