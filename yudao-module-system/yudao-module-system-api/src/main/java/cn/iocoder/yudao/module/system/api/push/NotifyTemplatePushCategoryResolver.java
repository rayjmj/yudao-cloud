package cn.iocoder.yudao.module.system.api.push;

import cn.hutool.core.util.StrUtil;

/**
 * 站内信模版编码 → App 推送分类（与用户推送偏好一致）
 * <p>
 * 发送 App 推送时根据 templateCode 或模版 type 解析出 category，
 * 供 {@link UserPushPreferencesService#isCategoryEnabled} 过滤用户已关闭的推送类型。
 * </p>
 *
 * @author Itabashi
 */
public final class NotifyTemplatePushCategoryResolver {

    private NotifyTemplatePushCategoryResolver() {
    }

    /**
     * 根据站内信模版编码解析推送分类
     *
     * @param templateCode 模版编码，如 bpm_task_assigned、report_received
     * @return 推送分类，与 {@link PushCategoryConstants} 一致；无法解析时返回 null（调用方按默认发送或 approval）
     */
    public static String getCategoryByTemplateCode(String templateCode) {
        if (StrUtil.isBlank(templateCode)) {
            return null;
        }
        String code = templateCode.trim();
        if (code.startsWith("bpm_")) {
            return PushCategoryConstants.APPROVAL;
        }
        if (code.startsWith("attendance_")) {
            return PushCategoryConstants.ATTENDANCE;
        }
        if ("report_received".equals(code)) {
            return PushCategoryConstants.REPORT_RECEIVED;
        }
        if ("report_commented".equals(code)) {
            return PushCategoryConstants.REPORT_COMMENTED;
        }
        if (code.startsWith("meeting_")) {
            return PushCategoryConstants.MEETING_REMIND;
        }
        if (code.startsWith("announcement_") || code.startsWith("news_")) {
            return PushCategoryConstants.ANNOUNCEMENT_NEWS;
        }
        return null;
    }

    /**
     * 根据站内信模版类型（字典值）解析推送分类
     *
     * @param templateType 模版 type，对应 system_notify_template_type 字典 value
     * @return 推送分类；无法解析时返回 null
     */
    public static String getCategoryByTemplateType(Integer templateType) {
        if (templateType == null) {
            return null;
        }
        return switch (templateType) {
            case 30 -> PushCategoryConstants.APPROVAL;
            case 40 -> PushCategoryConstants.ATTENDANCE;
            case 50 -> PushCategoryConstants.REPORT_RECEIVED;
            case 60 -> PushCategoryConstants.REPORT_COMMENTED;
            case 70 -> PushCategoryConstants.MEETING_REMIND;
            case 1 -> PushCategoryConstants.ANNOUNCEMENT_NEWS;
            default -> null;
        };
    }
}
