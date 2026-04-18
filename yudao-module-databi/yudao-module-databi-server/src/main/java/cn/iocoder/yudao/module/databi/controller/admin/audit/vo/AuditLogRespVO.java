package cn.iocoder.yudao.module.databi.controller.admin.audit.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 审计日志 Response VO")
@Data
public class AuditLogRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long userId;

    @Schema(description = "用户昵称", example = "张三")
    private String userNickname;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "dashboard")
    private String resourceType;

    @Schema(description = "资源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    private Long resourceId;

    @Schema(description = "资源名称", example = "销售仪表盘")
    private String resourceName;

    @Schema(description = "操作类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "CREATE")
    private String action;

    @Schema(description = "操作详情")
    private Map<String, Object> detail;

    @Schema(description = "IP地址", example = "192.168.1.1")
    private String ip;

    @Schema(description = "User-Agent", example = "Mozilla/5.0...")
    private String userAgent;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
