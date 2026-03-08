package cn.iocoder.yudao.module.system.enums.notify;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知模板类型枚举（与 system_notify_template_type 字典及 App 推送偏好对应）
 *
 * @author HUIHUI
 */
@Getter
@AllArgsConstructor
public enum NotifyTemplateTypeEnum {

    /**
     * 通知公告（公告、资讯等）
     */
    NOTIFICATION_MESSAGE(1),
    /**
     * 系统消息（通用）
     */
    SYSTEM_MESSAGE(2),
    /**
     * 审批/站内信
     */
    APPROVAL(30),
    /**
     * 考勤打卡
     */
    ATTENDANCE(40),
    /**
     * 收到汇报
     */
    REPORT_RECEIVED(50),
    /**
     * 汇报被评论
     */
    REPORT_COMMENTED(60),
    /**
     * 会议提醒
     */
    MEETING_REMIND(70);

    private final Integer type;

}
