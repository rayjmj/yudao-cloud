package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 医师/KOL Response VO")
@Data
public class CrmDoctorRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long customerId;

    @Schema(description = "客户名称", example = "北京协和医院")
    private String customerName;

    @Schema(description = "所属科室编号", example = "10")
    private Long departmentId;

    @Schema(description = "所属科室名称", example = "眼科")
    private String departmentName;

    @Schema(description = "医师姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "李医生")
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

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
