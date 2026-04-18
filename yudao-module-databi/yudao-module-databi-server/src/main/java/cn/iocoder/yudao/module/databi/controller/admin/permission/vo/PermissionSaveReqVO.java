package cn.iocoder.yudao.module.databi.controller.admin.permission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 数据权限保存 Request VO")
@Data
public class PermissionSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资源类型不能为空")
    private Integer resourceType;

    @Schema(description = "资源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "资源编号不能为空")
    private Long resourceId;

    @Schema(description = "授权对象类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "user")
    private String grantType;

    @Schema(description = "授权对象编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "授权对象编号不能为空")
    private Long grantId;

    @Schema(description = "权限级别", requiredMode = Schema.RequiredMode.REQUIRED, example = "edit")
    private String permissionLevel;

}
