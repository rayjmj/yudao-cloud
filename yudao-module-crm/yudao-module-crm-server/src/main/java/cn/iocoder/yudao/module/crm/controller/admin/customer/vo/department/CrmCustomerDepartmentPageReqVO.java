package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 客户科室分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmCustomerDepartmentPageReqVO extends PageParam {

    @Schema(description = "客户编号", example = "100")
    private Long customerId;

    @Schema(description = "科室名称", example = "眼科")
    private String name;

}
