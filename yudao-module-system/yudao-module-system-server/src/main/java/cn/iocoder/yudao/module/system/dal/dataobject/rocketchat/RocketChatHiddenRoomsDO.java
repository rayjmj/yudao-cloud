package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 用户「不显示」的会话列表（按用户同步，保证 iOS/Android 一致）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_hidden_rooms")
@KeySequence("system_rocket_chat_hidden_rooms_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatHiddenRoomsDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 芋道用户编号 */
    private Long userId;
    /** 不显示的 RC 房间 ID 列表，JSON 数组字符串，如 ["rid1","rid2"] */
    private String rids;
}
