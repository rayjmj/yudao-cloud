package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - CRM 客户科室创建/更新 Request VO")
@Data
public class CrmCustomerDepartmentSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "客户编号不能为空")
    private Long customerId;

    @Schema(description = "科室名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "眼科")
    @NotBlank(message = "科室名称不能为空")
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

}
