package cn.iocoder.yudao.module.system.api.push;

/**
 * 推送分类常量，用于 appPushApi.sendPushToAdmin() 的 category 参数
 * <p>
 * 与用户推送偏好（UserPushPreferences）对应，后端按 category 过滤用户已关闭的推送类型。
 * 考勤、汇报、会议、公告等业务接入 App 推送时，需传入对应 category。
 * </p>
 *
 * @author Itabashi
 */
public interface PushCategoryConstants {

    /** 审批/站内信 */
    String APPROVAL = "approval";
    /** 考勤打卡提醒 */
    String ATTENDANCE = "attendance";
    /** 收到汇报 */
    String REPORT_RECEIVED = "report_received";
    /** 我的汇报被评论 */
    String REPORT_COMMENTED = "report_commented";
    /** 会议开始前提醒 */
    String MEETING_REMIND = "meeting_remind";
    /** 新公告和新闻 */
    String ANNOUNCEMENT_NEWS = "announcement_news";
}
