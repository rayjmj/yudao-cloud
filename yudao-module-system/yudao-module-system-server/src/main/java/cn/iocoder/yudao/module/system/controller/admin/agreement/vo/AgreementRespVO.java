package cn.iocoder.yudao.module.system.controller.admin.agreement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 系统协议 Response VO")
@Data
public class AgreementRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "协议类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "software_agreement")
    private String type;

    @Schema(description = "协议标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "软件许可及服务协议")
    private String title;

    @Schema(description = "协议内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "版本号", example = "1.0")
    private String version;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;
}
