package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 用户撤回占位（按用户同步，换设备显示一致）
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_recall_placeholders")
@KeySequence("system_rocket_chat_recall_placeholders_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatRecallPlaceholdersDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 芋道用户编号 */
    private Long userId;
    /** 撤回占位 JSON：key 为 roomId，value 为 RecallPlaceholder[] */
    private String placeholders;
}
