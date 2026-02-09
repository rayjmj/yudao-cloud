package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 云盘文件夹权限 Response VO")
@Data
public class CloudFolderPermissionRespVO {

    @Schema(description = "权限编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "文件夹ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long folderId;

    @Schema(description = "文件夹名称", example = "项目文档")
    private String folderName;

    @Schema(description = "授权对象类型：1-用户 2-角色 3-部门", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer targetType;

    @Schema(description = "授权对象ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long targetId;

    @Schema(description = "授权对象名称", example = "张三")
    private String targetName;

    @Schema(description = "权限级别：1-查看 2-上传 3-编辑 4-管理", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer permission;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

}
