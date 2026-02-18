package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Rocket.Chat 撤回消息记录 DO（持久化占位，供消息列表 lastMessage 及历史合并）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_recall_record")
@KeySequence("system_rocket_chat_recall_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatRecallRecordDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** RC 房间 ID */
    private String roomId;
    /** 被撤回的 RC 消息 ID */
    private String msgId;
    /** 原消息文本（用于 3 分钟内重新编辑） */
    private String originalMsg;
    /** 原消息时间戳 */
    private String msgTs;
    /** 撤回时间 */
    private LocalDateTime recalledAt;
    /** 撤回者芋道用户 ID */
    private Long userId;
}
