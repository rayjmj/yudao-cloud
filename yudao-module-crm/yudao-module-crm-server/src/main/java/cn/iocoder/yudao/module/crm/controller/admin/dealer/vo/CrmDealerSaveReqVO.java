package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Schema(description = "经销商保存 Request VO")
@Data
public class CrmDealerSaveReqVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "经销商名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "经销商名称不能为空")
    private String name;

    @Schema(description = "级别")
    private Integer level;

    @Schema(description = "上级经销商ID")
    private Long parentId;

    @Schema(description = "授权区域")
    private String regionIds;

    @Schema(description = "联系人")
    private String contactPerson;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "许可证号")
    private String licenseNo;

    @Schema(description = "许可证到期日")
    private LocalDate licenseExpireDate;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
