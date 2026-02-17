package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 群公告 DO
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_group_announcement")
@KeySequence("system_rocket_chat_group_announcement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatGroupAnnouncementDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** RC 群房间 ID */
    private String roomId;
    /** 群公告内容 */
    private String announcement;
}
