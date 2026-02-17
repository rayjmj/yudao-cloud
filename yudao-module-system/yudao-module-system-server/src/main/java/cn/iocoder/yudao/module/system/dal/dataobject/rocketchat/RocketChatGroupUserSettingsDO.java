package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 群组用户设置 DO（免打扰、置顶、保存到通讯录、备注、本群昵称）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_group_user_settings")
@KeySequence("system_rocket_chat_group_user_settings_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatGroupUserSettingsDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 芋道用户编号 */
    private Long userId;
    /** RC 群房间 ID */
    private String roomId;
    /** 消息免打扰（0 否 1 是） */
    private Integer mute;
    /** 置顶聊天（0 否 1 是） */
    private Integer pin;
    /** 保存到通讯录（0 否 1 是） */
    private Integer saveToContacts;
    /** 提醒（0 否 1 是） */
    private Integer remind;
    /** 备注 */
    private String remark;
    /** 我在本群的昵称 */
    private String myNickname;
}
