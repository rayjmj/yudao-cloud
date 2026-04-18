package cn.iocoder.yudao.module.databi.controller.admin.audit.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 审计日志分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AuditLogPageReqVO extends PageParam {

    @Schema(description = "用户编号", example = "100")
    private Long userId;

    @Schema(description = "资源类型", example = "dashboard")
    private String resourceType;

    @Schema(description = "操作类型", example = "CREATE")
    private String action;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
