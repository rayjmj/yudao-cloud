package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - CRM 经销商资质创建/修改 Request VO")
@Data
public class ComplianceDealerQualificationSaveReqVO {

    @Schema(description = "主键编号", example = "1")
    private Long id;

    @Schema(description = "经销商编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "300")
    @NotNull(message = "经销商编号不能为空")
    private Long dealerId;

    @Schema(description = "资质类型（1-营业执照 2-经营许可证 3-GSP证书）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "资质类型不能为空")
    private Integer qualType;

    @Schema(description = "资质编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "91110000123456789X")
    @NotBlank(message = "资质编号不能为空")
    private String qualNo;

    @Schema(description = "有效期开始日期", example = "2023-01-01")
    private LocalDate validFrom;

    @Schema(description = "有效期截止日期", example = "2028-01-01")
    private LocalDate validTo;

    @Schema(description = "资质文件地址", example = "https://example.com/license.pdf")
    private String fileUrl;

    @Schema(description = "状态（0-有效 1-即将过期 2-已过期）", example = "0")
    private Integer status;

}
