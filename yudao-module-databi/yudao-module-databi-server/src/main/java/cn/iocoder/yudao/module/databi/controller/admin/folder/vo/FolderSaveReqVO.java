package cn.iocoder.yudao.module.databi.controller.admin.folder.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 文件夹创建/修改 Request VO")
@Data
public class FolderSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "文件夹名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售报表")
    @NotBlank(message = "文件夹名称不能为空")
    private String name;

    @Schema(description = "父级编号", example = "0")
    private Long parentId;

    @Schema(description = "资源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资源类型不能为空")
    private Integer resourceType;

    @Schema(description = "排序", example = "0")
    private Integer sort;

}
