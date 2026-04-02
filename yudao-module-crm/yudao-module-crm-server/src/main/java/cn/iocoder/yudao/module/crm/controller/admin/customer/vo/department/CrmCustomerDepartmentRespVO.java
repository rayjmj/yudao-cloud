package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 客户科室 Response VO")
@Data
public class CrmCustomerDepartmentRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    private Long customerId;

    @Schema(description = "客户名称", example = "北京协和医院")
    private String customerName;

    @Schema(description = "科室名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "眼科")
    private String name;

    @Schema(description = "联系人", example = "张三")
    private String contactPerson;

    @Schema(description = "联系电话", example = "13800138000")
    private String contactMobile;

    @Schema(description = "已安装设备信息（JSON格式）")
    private String installedDevices;

    @Schema(description = "竞品信息（JSON格式）")
    private String competitorInfo;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
