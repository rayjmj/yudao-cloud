package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 用户草稿（按用户同步，换设备可见）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_user_drafts")
@KeySequence("system_rocket_chat_user_drafts_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatUserDraftsDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 芋道用户编号 */
    private Long userId;
    /** 草稿 JSON：key 为 roomId 或 new:userId，value 为文案 */
    private String drafts;
}
