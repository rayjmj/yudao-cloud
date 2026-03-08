package cn.iocoder.yudao.module.system.api.notify.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

@Schema(description = "RPC 服务 - 站内信全员通知 Admin 用户 Request DTO")
@Data
public class NotifySendToAllAdminsReqDTO {

    @Schema(description = "站内信模板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "announcement_published")
    @NotEmpty(message = "站内信模板编号不能为空")
    private String templateCode;

    @Schema(description = "模板参数")
    private Map<String, Object> templateParams;
}
