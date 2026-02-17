package cn.iocoder.yudao.module.system.controller.admin.agreement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "管理后台 - 系统协议创建/修改 Request VO")
@Data
public class AgreementSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "协议类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "software_agreement")
    @NotBlank(message = "协议类型不能为空")
    @Size(max = 32)
    private String type;

    @Schema(description = "协议标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "软件许可及服务协议")
    @NotBlank(message = "协议标题不能为空")
    @Size(max = 100)
    private String title;

    @Schema(description = "协议内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "协议内容不能为空")
    private String content;

    @Schema(description = "版本号", example = "1.0")
    @Size(max = 32)
    private String version;
}
