package cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("aq_chat")
@KeySequence("aq_chat_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqChatDO extends BaseDO {

    @TableId
    private Long id;
    private Long userId;
    private Long datasourceId;
    private Long modelId;
    private String title;
    private Boolean titleGenerated;
    private Integer origin;
    private Boolean pinned;

}
