package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘文件夹权限更新 Request VO")
@Data
public class CloudFolderPermissionUpdateReqVO {

    @NotNull(message = "文件夹编号不能为空")
    @Schema(description = "文件夹编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @NotNull(message = "可见范围不能为空")
    @Schema(description = "可见范围：1-全部门可见 2-指定人员可见 3-仅创建者可见", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer visibleScope;

    @Schema(description = "指定可见人员ID列表（当visibleScope=2时使用）", example = "[1, 2, 3]")
    private List<Long> visibleUserIds;

}
