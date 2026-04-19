package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "报表权限添加 ReqVO")
@Data
public class LreportPermAddReqVO {

    @Schema(description = "授权对象类型：user/role/dept", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "对象类型不能为空")
    @Pattern(regexp = "user|role|dept", message = "对象类型只能是 user/role/dept")
    private String subjectType;

    @Schema(description = "授权对象ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "对象ID不能为空")
    private Long subjectId;

    @Schema(description = "权限：view/edit/manage", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "权限级别不能为空")
    @Pattern(regexp = "view|edit|manage", message = "权限只能是 view/edit/manage")
    private String permission;
}
