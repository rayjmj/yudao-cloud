package cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("aq_chat_log")
@KeySequence("aq_chat_log_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqChatLogDO extends BaseDO {

    @TableId
    private Long id;
    private Long recordId;
    private Long chatId;
    private Integer operation;
    private String messages;
    private String reasoningContent;
    private Integer inputTokens;
    private Integer outputTokens;
    private Long durationMs;
    private Boolean isLocal;
    private Boolean hasError;
    private String errorMsg;

}
