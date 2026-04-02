package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "薪资结构保存 Request VO")
@Data
public class HrSalaryStructureSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "结构名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "标准薪资结构")
    @NotBlank(message = "结构名称不能为空")
    private String name;
    @Schema(description = "适用岗位JSON", example = "[1,2,3]")
    private String applyPostIds;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
}
