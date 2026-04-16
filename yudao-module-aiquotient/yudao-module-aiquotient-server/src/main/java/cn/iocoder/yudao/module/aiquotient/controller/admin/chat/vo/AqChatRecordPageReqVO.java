package cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数问答记录分页 Request VO")
@Data
public class AqChatRecordPageReqVO extends PageParam {

    @Schema(description = "会话编号", example = "1")
    private Long chatId;

    @Schema(description = "用户编号", example = "1")
    private Long userId;

}
