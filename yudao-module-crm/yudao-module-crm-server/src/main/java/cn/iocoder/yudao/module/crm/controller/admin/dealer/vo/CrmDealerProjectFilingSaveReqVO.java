package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "项目报备保存 Request VO")
@Data
public class CrmDealerProjectFilingSaveReqVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "经销商ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "经销商ID不能为空")
    private Long dealerId;

    @Schema(description = "客户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @Schema(description = "产品ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    @Schema(description = "保护期截止日")
    private LocalDate protectEndDate;

    @Schema(description = "备注")
    private String remark;
}
