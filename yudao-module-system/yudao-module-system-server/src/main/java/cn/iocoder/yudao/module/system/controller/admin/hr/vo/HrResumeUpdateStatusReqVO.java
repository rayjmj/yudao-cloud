package cn.iocoder.yudao.module.system.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 简历状态更新 Request VO")
@Data
public class HrResumeUpdateStatusReqVO {

    @Schema(description = "简历编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "简历编号不能为空")
    private Long id;

    @Schema(description = "新状态", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "淘汰原因（状态为已淘汰时必填）")
    private String eliminateReason;

    @Schema(description = "人才库分组ID（状态为人才库时可选）")
    private Long talentPoolId;

}
