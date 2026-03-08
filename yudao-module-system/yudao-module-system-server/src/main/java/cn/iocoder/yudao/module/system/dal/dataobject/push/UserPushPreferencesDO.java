package cn.iocoder.yudao.module.system.dal.dataobject.push;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 用户推送偏好 DO（App 设置页消息通知细分开关）
 */
@TableName("system_user_push_preferences")
@KeySequence("system_user_push_preferences_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPushPreferencesDO extends BaseDO {

    @TableId
    private Long id;
    /** 用户编号 */
    private Long userId;
    /** 用户类型 */
    private Integer userType;
    /** 推送总开关（0 关 1 开） */
    private Integer enabled;
    /** 声音（0 关 1 开） */
    private Integer sound;
    /** 震动（0 关 1 开） */
    private Integer vibration;
    /** 角标（0 关 1 开） */
    private Integer badge;
    /** IM 聊天推送（0 关 1 开） */
    private Integer im;
    /** 审批/站内信（0 关 1 开） */
    private Integer approval;
    /** 考勤打卡提醒（0 关 1 开） */
    private Integer attendance;
    /** 收到汇报（0 关 1 开） */
    private Integer reportReceived;
    /** 我的汇报被评论（0 关 1 开） */
    private Integer reportCommented;
    /** 会议开始前提醒（0 关 1 开） */
    private Integer meetingRemind;
    /** 会议提前提醒分钟数（5/10/15/30） */
    private Integer meetingRemindMinutes;
    /** 公告与新闻（0 关 1 开） */
    private Integer announcementNews;
}
