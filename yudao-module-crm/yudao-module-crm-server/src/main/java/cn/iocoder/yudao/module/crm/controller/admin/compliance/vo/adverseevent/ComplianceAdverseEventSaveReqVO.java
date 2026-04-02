package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - CRM 不良事件创建/修改 Request VO")
@Data
public class ComplianceAdverseEventSaveReqVO {

    @Schema(description = "主键编号", example = "1")
    private Long id;

    @Schema(description = "事件编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "AE-2025-001")
    @NotBlank(message = "事件编号不能为空")
    private String eventNo;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "批次号", example = "L001")
    private String batchNo;

    @Schema(description = "来源类型（1-经销商 2-医院）", example = "2")
    private Integer sourceType;

    @Schema(description = "来源编号", example = "400")
    private Long sourceId;

    @Schema(description = "事件描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "患者使用后出现不良反应")
    @NotBlank(message = "事件描述不能为空")
    private String description;

    @Schema(description = "严重程度（1-一般 2-严重 3-危急）", example = "2")
    private Integer severity;

    @Schema(description = "审批流程实例编号", example = "proc-001")
    private String processInstanceId;

    @Schema(description = "是否触发召回", example = "false")
    private Boolean triggerRecall;

    @Schema(description = "国家药监局上报状态（0-未上报 1-已上报 2-反馈已收）", example = "0")
    private Integer nmpaReportStatus;

    @Schema(description = "备注", example = "已联系相关医院跟进处理")
    private String remark;

}
