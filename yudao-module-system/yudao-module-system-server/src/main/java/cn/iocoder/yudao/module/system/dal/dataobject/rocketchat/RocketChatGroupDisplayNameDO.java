package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 群组展示名 DO（用户修改的群名，持久化避免重启后显示为 RC slug）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_group_display_name")
@KeySequence("system_rocket_chat_group_display_name_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatGroupDisplayNameDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** RC 群房间 ID */
    private String roomId;
    /** 展示名（用户输入的群名） */
    private String displayName;
}
