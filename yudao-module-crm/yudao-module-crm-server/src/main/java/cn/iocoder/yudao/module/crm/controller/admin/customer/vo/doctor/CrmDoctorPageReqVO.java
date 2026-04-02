package cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 医师/KOL 分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CrmDoctorPageReqVO extends PageParam {

    @Schema(description = "客户编号", example = "100")
    private Long customerId;

    @Schema(description = "所属科室编号", example = "10")
    private Long departmentId;

    @Schema(description = "医师姓名", example = "李")
    private String name;

    @Schema(description = "KOL级别（1-国家级 2-省级 3-区域级 4-普通）", example = "2")
    private Integer kolLevel;

}
