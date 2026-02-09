package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 云盘文件夹权限创建/修改 Request VO")
@Data
public class CloudFolderPermissionSaveReqVO {

    @Schema(description = "权限编号（修改时必填）", example = "1024")
    private Long id;

    @NotNull(message = "文件夹ID不能为空")
    @Schema(description = "文件夹ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long folderId;

    @NotNull(message = "授权对象类型不能为空")
    @Schema(description = "授权对象类型：1-用户 2-角色 3-部门", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer targetType;

    @NotNull(message = "授权对象ID不能为空")
    @Schema(description = "授权对象ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long targetId;

    @NotNull(message = "权限级别不能为空")
    @Schema(description = "权限级别：1-查看 2-上传 3-编辑 4-管理", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer permission;

}
