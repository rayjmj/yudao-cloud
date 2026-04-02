package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - CRM 经销商价格政策新增/修改 Request VO")
@Data
public class CrmDealerPricePolicySaveReqVO {

    @Schema(description = "价格政策编号", example = "1024")
    private Long id;

    @Schema(description = "经销商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "200")
    @NotNull(message = "经销商编号不能为空")
    private Long dealerId;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "300")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "经销商价格（元）", requiredMode = Schema.RequiredMode.REQUIRED, example = "9999.00")
    @NotNull(message = "经销商价格不能为空")
    private BigDecimal dealerPrice;

    @Schema(description = "返点比例（%）", example = "5.00")
    private BigDecimal rebatePercent;

    @Schema(description = "生效日期", example = "2024-01-01")
    private LocalDate effectiveDate;

    @Schema(description = "到期日期", example = "2024-12-31")
    private LocalDate expiryDate;

}
