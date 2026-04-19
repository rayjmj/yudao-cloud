package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "报表可见性修改 ReqVO")
@Data
public class LreportVisibilityReqVO {

    @Schema(description = "可见性：public/private", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "可见性不能为空")
    @Pattern(regexp = "public|private", message = "可见性只能是 public 或 private")
    private String visibility;
}
