package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - CRM 医师/KOL 创建/更新 Request VO")
@Data
public class CrmDoctorSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "所属科室编号", example = "10")
    private Long departmentId;

    @Schema(description = "医师姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李医生")
    @NotBlank(message = "医师姓名不能为空")
    private String name;

    @Schema(description = "职称", example = "主任医师")
    private String title;

    @Schema(description = "专业方向", example = "白内障手术")
    private String specialty;

    @Schema(description = "KOL级别（1-国家级 2-省级 3-区域级 4-普通）", example = "2")
    private Integer kolLevel;

    @Schema(description = "学术信息")
    private String academicInfo;

    @Schema(description = "是否完成培训认证", example = "true")
    private Boolean trainingCertified;

    @Schema(description = "备注")
    private String remark;

}
