package cn.iocoder.yudao.module.system.api.sign.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "RPC 服务 - 电子签署记录 Response DTO")
@Data
public class ElectronicSignRecordRespDTO {

    @Schema(description = "签署记录编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "contract")
    private String bizType;

    @Schema(description = "业务ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long bizId;

    @Schema(description = "签章服务商", example = "esign")
    private String provider;

    @Schema(description = "第三方签署流程ID", example = "flow_xxx")
    private String flowId;

    @Schema(description = "待签文件URL", example = "https://xxx/doc.pdf")
    private String documentUrl;

    @Schema(description = "签署完成文件URL", example = "https://xxx/signed.pdf")
    private String signedUrl;

    @Schema(description = "状态：0-待签署 1-签署中 2-已完成 3-已拒签 4-已撤回", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

    @Schema(description = "签署完成时间")
    private LocalDateTime completeTime;

}
