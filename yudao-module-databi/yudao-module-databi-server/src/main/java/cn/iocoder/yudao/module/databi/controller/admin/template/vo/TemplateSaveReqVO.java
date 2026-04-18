package cn.iocoder.yudao.module.databi.controller.admin.template.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Schema(description = "管理后台 - 模板创建/修改 Request VO")
@Data
public class TemplateSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售报表模板")
    @NotBlank(message = "模板名称不能为空")
    private String name;

    @Schema(description = "模板分类", example = "dashboard")
    private String category;

    @Schema(description = "缩略图URL", example = "https://example.com/thumb.png")
    private String thumbnailUrl;

    @Schema(description = "快照数据（JSON）")
    private String snapshotData;

    @Schema(description = "描述", example = "适用于销售数据展示")
    private String description;

    @Schema(description = "标签", example = "销售,报表")
    private String tags;

    @Schema(description = "是否内置", example = "false")
    private Boolean isBuiltin;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
