package cn.iocoder.yudao.module.system.dal.dataobject.rocketchat;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * Rocket.Chat 用户映射 DO
 *
 * @author yudao
 */
@TableName(value = "system_rocket_chat_user")
@KeySequence("system_rocket_chat_user_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RocketChatUserDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 芋道用户编号 */
    private Long userId;
    /** 用户类型（1 Admin 2 Member） */
    private Integer userType;
    /** Rocket.Chat 用户 ID */
    private String rcUserId;
    /** Rocket.Chat 用户名 */
    private String rcUsername;
}
