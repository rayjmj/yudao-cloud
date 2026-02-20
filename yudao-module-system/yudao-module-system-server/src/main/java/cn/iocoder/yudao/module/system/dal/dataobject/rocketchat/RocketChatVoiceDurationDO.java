package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 语音消息时长（按消息 ID 存储，拉历史时回填 attachment.description）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_voice_duration")
@KeySequence("system_rocket_chat_voice_duration_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatVoiceDurationDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** RC 消息 _id */
    private String messageId;
    /** 语音时长（秒），0-60 */
    private Integer durationSeconds;
}
