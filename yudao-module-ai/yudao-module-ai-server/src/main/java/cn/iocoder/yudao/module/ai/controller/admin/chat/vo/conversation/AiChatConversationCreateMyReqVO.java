package cn.iocoder.yudao.module.ai.controller.admin.chat.vo.conversation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - AI 聊天对话创建【我的】 Request VO")
@Data
public class AiChatConversationCreateMyReqVO {

    @Schema(description = "聊天角色编号", example = "666")
    private Long roleId;

    @Schema(description = "关联的知识库编号列表", example = "[1, 2]")
    private List<Long> knowledgeIds;

    @Schema(description = "角色设定", example = "你是一个知识库问答助手")
    private String systemMessage;

}
