package cn.iocoder.yudao.module.system.dal.dataobject.im;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * IM 私聊/群聊通话记录 DO
 *
 * 对应表：system_im_call
 *
 * @author yudao
 */
@TableName("system_im_call")
@KeySequence("system_im_call_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemImCallDO extends TenantBaseDO {

    @TableId
    private Long id;

    /**
     * IM 会话ID（如 Rocket.Chat rid）
     */
    private String conversationId;

    /**
     * 主叫用户ID
     */
    private Long callerId;

    /**
     * 被叫用户ID
     */
    private Long calleeId;

    /**
     * 通话模式：audio/video
     */
    private String mode;

    /**
     * LiveKit 房间名
     */
    private String roomName;

    /**
     * 通话状态：RINGING/IN_PROGRESS/ENDED/MISSED/REJECTED
     */
    private String status;

    /**
     * 通话开始时间（接听时写入）
     */
    private LocalDateTime startTime;

    /**
     * 通话结束时间
     */
    private LocalDateTime endTime;

    /**
     * 通话时长（秒）
     */
    private Integer durationSeconds;

    /**
     * 拒绝原因：busy/declined/timeout（被叫拒绝或超时时）
     */
    private String rejectReason;

    /**
     * 扩展字段（JSON）
     */
    private String extra;
}

