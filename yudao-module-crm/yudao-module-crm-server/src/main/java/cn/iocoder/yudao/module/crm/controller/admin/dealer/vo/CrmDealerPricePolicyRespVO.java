package cn.iocoder.yudao.module.crm.controller.admin.dealer.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 经销商价格政策 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CrmDealerPricePolicyRespVO {

    @Schema(description = "价格政策编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "经销商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "200")
    @ExcelProperty("经销商编号")
    private Long dealerId;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "300")
    @ExcelProperty("产品编号")
    private Long productId;

    @Schema(description = "产品名称", example = "腹腔镜手术系统")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "经销商价格（元）", requiredMode = Schema.RequiredMode.REQUIRED, example = "9999.00")
    @ExcelProperty("经销商价格")
    private BigDecimal dealerPrice;

    @Schema(description = "返点比例（%）", example = "5.00")
    @ExcelProperty("返点比例")
    private BigDecimal rebatePercent;

    @Schema(description = "生效日期", example = "2024-01-01")
    @ExcelProperty("生效日期")
    private LocalDate effectiveDate;

    @Schema(description = "到期日期", example = "2024-12-31")
    @ExcelProperty("到期日期")
    private LocalDate expiryDate;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
