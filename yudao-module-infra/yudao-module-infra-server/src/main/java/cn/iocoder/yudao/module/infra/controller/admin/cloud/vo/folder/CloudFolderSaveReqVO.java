package cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.folder;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 云盘文件夹创建/修改 Request VO")
@Data
public class CloudFolderSaveReqVO {

    @Schema(description = "文件夹编号（修改时必填）", example = "1024")
    private Long id;

    @NotBlank(message = "文件夹名称不能为空")
    @Schema(description = "文件夹名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "项目文档")
    private String name;

    @Schema(description = "父文件夹ID，为空表示根目录", example = "100")
    private Long parentId;

    @Schema(description = "空间类型：1-个人 2-部门 3-企业", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer spaceType;

    @Schema(description = "所属部门ID（部门空间时使用）", example = "10")
    private Long deptId;

    @Schema(description = "默认权限级别：1-查看 2-上传 3-编辑 4-管理", example = "1")
    private Integer permission;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "可见范围：1-全部门可见 2-指定人员可见 3-仅创建者可见", example = "1")
    private Integer visibleScope;

    @Schema(description = "指定可见人员ID列表（当visibleScope=2时使用）", example = "[1, 2, 3]")
    private List<Long> visibleUserIds;

}
