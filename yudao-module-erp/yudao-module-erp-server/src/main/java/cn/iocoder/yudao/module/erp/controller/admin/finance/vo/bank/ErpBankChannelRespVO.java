package cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 银行渠道 Response VO")
@Data
public class ErpBankChannelRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "渠道名称")
    private String name;

    @Schema(description = "银行编码")
    private String bankCode;

    @Schema(description = "渠道类型")
    private Integer channelType;

    @Schema(description = "API 基础地址")
    private String apiBaseUrl;

    @Schema(description = "商户号")
    private String merchantId;

    @Schema(description = "应用 ID")
    private String appId;

    @Schema(description = "加密方式")
    private String encryptType;

    @Schema(description = "签名方式")
    private String signType;

    @Schema(description = "证书路径")
    private String certPath;

    @Schema(description = "扩展配置")
    private String extraConfig;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
