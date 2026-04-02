package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "候选人保存 Request VO")
@Data
public class HrCandidateSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "招聘需求ID")
    private Long demandId;
    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "姓名不能为空")
    private String name;
    @Schema(description = "手机号")
    private String mobile;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "简历URL")
    private String resumeUrl;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
}
