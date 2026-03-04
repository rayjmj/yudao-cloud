package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - DataEase 同步响应 VO")
@Data
public class DataEaseSyncRespVO {

    @Schema(description = "同步类型", example = "full")
    private String syncType;

    @Schema(description = "是否成功", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean success;

    @Schema(description = "同步用户数", example = "10")
    private Integer syncedUsers;

    @Schema(description = "同步角色数", example = "3")
    private Integer syncedRoles;

    @Schema(description = "同步部门数", example = "5")
    private Integer syncedDepts;

    @Schema(description = "提示信息", example = "DataEase sync skeleton executed.")
    private String message;

    @Schema(description = "执行时间")
    private LocalDateTime executeTime;
}
