package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - CRM 注册证分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ComplianceRegistrationCertPageReqVO extends PageParam {

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "注册证编号", example = "国械注准")
    private String certNo;

    @Schema(description = "状态（0-有效 1-即将过期 2-已过期）", example = "0")
    private Integer status;

    @Schema(description = "医疗器械分类（1-一类 2-二类 3-三类）", example = "2")
    private Integer deviceClass;

}
