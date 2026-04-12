package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 简历标签新增/修改 Request VO")
@Data
public class HrTagSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "标签名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "标签名称不能为空")
    private String name;

    @Schema(description = "标签颜色")
    private String color;

    @Schema(description = "排序")
    private Integer sort;

}
