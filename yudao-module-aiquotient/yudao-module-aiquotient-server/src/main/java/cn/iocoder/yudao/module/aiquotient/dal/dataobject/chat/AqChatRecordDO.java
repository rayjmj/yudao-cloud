package cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("aq_chat_record")
@KeySequence("aq_chat_record_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqChatRecordDO extends BaseDO {

    @TableId
    private Long id;
    private Long chatId;
    private Long userId;
    private String question;
    private String sqlAnswer;
    private String sqlText;
    private String sqlData;
    private String chartAnswer;
    private String chartConfig;
    private String analysis;
    private String predict;
    private String predictData;
    private String recommendedQuestions;
    private String reasoningContent;
    private String errorMsg;
    private Boolean finished;
    private Long regenerateFromId;
    private Long datasourceId;
    /** 用户反馈: null=未评价, 1=点赞, -1=点踩 */
    private Integer feedback;

}
