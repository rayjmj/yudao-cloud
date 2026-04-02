package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - CRM UDI追溯创建/修改 Request VO")
@Data
public class ComplianceUdiTraceSaveReqVO {

    @Schema(description = "主键编号", example = "1")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "UDI码", requiredMode = Schema.RequiredMode.REQUIRED, example = "(01)06901234567890(17)251231(10)L001(21)SN001")
    @NotBlank(message = "UDI码不能为空")
    private String udiCode;

    @Schema(description = "批次号", example = "L001")
    private String batchNo;

    @Schema(description = "序列号", example = "SN001")
    private String serialNo;

    @Schema(description = "生产日期", example = "2025-01-01")
    private LocalDate manufactureDate;

    @Schema(description = "有效期至", example = "2025-12-31")
    private LocalDate expiryDate;

    @Schema(description = "供应商编号", example = "200")
    private Long supplierId;

    @Schema(description = "经销商编号", example = "300")
    private Long dealerId;

    @Schema(description = "医院客户编号", example = "400")
    private Long customerId;

    @Schema(description = "销售订单编号", example = "500")
    private Long saleOrderId;

    @Schema(description = "出库单编号", example = "600")
    private Long stockOutId;

    @Schema(description = "追溯状态（1-在库 2-已出库 3-已到院 4-已召回）", example = "1")
    private Integer traceStatus;

}
