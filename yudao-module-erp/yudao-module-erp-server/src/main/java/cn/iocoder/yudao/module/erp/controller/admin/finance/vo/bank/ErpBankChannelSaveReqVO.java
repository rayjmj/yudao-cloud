package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - ERP 银行渠道新增/修改 Request VO")
@Data
public class ErpBankChannelSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "渠道名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "招商银行银企直连")
    @NotBlank(message = "渠道名称不能为空")
    private String name;

    @Schema(description = "银行编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "CMB")
    @NotBlank(message = "银行编码不能为空")
    private String bankCode;

    @Schema(description = "渠道类型：1-银企直连 2-银联 3-第三方", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "渠道类型不能为空")
    private Integer channelType;

    @Schema(description = "API 基础地址", example = "https://api.cmbchina.com")
    private String apiBaseUrl;

    @Schema(description = "商户号/企业客户号", example = "123456")
    private String merchantId;

    @Schema(description = "应用 ID")
    private String appId;

    @Schema(description = "加密方式", example = "RSA")
    private String encryptType;

    @Schema(description = "签名方式", example = "RSA2")
    private String signType;

    @Schema(description = "银行公钥")
    private String publicKey;

    @Schema(description = "企业私钥")
    private String privateKey;

    @Schema(description = "证书路径")
    private String certPath;

    @Schema(description = "扩展配置（JSON）")
    private String extraConfig;

    @Schema(description = "状态：0-启用 1-停用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

}
