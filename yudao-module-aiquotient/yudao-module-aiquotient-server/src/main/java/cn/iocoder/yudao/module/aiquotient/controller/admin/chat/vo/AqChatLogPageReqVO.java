package cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数审计日志分页 Request VO")
@Data
public class AqChatLogPageReqVO extends PageParam {

    @Schema(description = "记录编号", example = "1")
    private Long recordId;

    @Schema(description = "会话编号", example = "1")
    private Long chatId;

    @Schema(description = "操作类型", example = "6")
    private Integer operation;

    @Schema(description = "是否有错误")
    private Boolean hasError;

}
