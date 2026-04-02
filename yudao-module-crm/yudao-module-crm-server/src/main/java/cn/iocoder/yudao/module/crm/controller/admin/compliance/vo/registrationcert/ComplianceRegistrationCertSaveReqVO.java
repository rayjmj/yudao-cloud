package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Schema(description = "管理后台 - CRM 注册证创建/修改 Request VO")
@Data
public class ComplianceRegistrationCertSaveReqVO {

    @Schema(description = "主键编号", example = "1")
    private Long id;

    @Schema(description = "产品编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "产品编号不能为空")
    private Long productId;

    @Schema(description = "注册证编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "国械注准20231234567")
    @NotBlank(message = "注册证编号不能为空")
    private String certNo;

    @Schema(description = "注册证名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "一次性使用无菌注射器")
    @NotBlank(message = "注册证名称不能为空")
    private String certName;

    @Schema(description = "医疗器械分类（1-一类 2-二类 3-三类）", example = "2")
    private Integer deviceClass;

    @Schema(description = "注册人/备案人", example = "某医疗器械有限公司")
    private String registrant;

    @Schema(description = "生产企业", example = "某制造有限公司")
    private String manufacturer;

    @Schema(description = "有效期开始日期", example = "2023-01-01")
    private LocalDate validFrom;

    @Schema(description = "有效期截止日期", example = "2028-01-01")
    private LocalDate validTo;

    @Schema(description = "产品适用范围", example = "适用于临床输液使用")
    private String scope;

    @Schema(description = "证书文件地址", example = "https://example.com/cert.pdf")
    private String fileUrl;

    @Schema(description = "状态（0-有效 1-即将过期 2-已过期）", example = "0")
    private Integer status;

}
