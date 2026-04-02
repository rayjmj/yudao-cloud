package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 经销商资质分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ComplianceDealerQualificationPageReqVO extends PageParam {

    @Schema(description = "经销商编号", example = "300")
    private Long dealerId;

    @Schema(description = "资质类型（1-营业执照 2-经营许可证 3-GSP证书）", example = "1")
    private Integer qualType;

    @Schema(description = "状态（0-有效 1-即将过期 2-已过期）", example = "0")
    private Integer status;

}
