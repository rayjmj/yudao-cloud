package cn.iocoder.yudao.module.system.controller.admin.im.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 拒绝通话请求 VO
 *
 * <p>支持 reason 区分忙线/拒绝，主叫端可展示对应文案。</p>
 *
 * @author yudao
 */
@Schema(description = "管理后台 - IM 拒绝通话 Request VO")
@Data
public class ImCallRejectReqVO {

    @Schema(description = "通话ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "callId 不能为空")
    private Long callId;

    @Schema(description = "拒绝原因：busy=忙线中，declined=已拒绝；默认 declined", example = "busy")
    private String reason;
}
