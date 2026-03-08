package cn.iocoder.yudao.module.system.service.push;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.push.UserPushPreferencesRespVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.push.UserPushPreferencesSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.push.UserPushPreferencesDO;
import cn.iocoder.yudao.module.system.dal.mysql.push.UserPushPreferencesMapper;
import cn.iocoder.yudao.module.system.service.rocketchat.RocketChatService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 用户推送偏好 Service 实现类
 */
@Service
public class UserPushPreferencesServiceImpl implements UserPushPreferencesService {

    private static final int DEFAULT_ENABLED = 1;
    private static final int DEFAULT_SOUND = 1;
    private static final int DEFAULT_VIBRATION = 1;
    private static final int DEFAULT_BADGE = 1;
    private static final int DEFAULT_IM = 1;
    private static final int DEFAULT_APPROVAL = 1;
    private static final int DEFAULT_ATTENDANCE = 1;
    private static final int DEFAULT_REPORT_RECEIVED = 1;
    private static final int DEFAULT_REPORT_COMMENTED = 1;
    private static final int DEFAULT_MEETING_REMIND = 1;
    private static final int DEFAULT_MEETING_REMIND_MINUTES = 10;
    private static final int DEFAULT_ANNOUNCEMENT_NEWS = 1;

    @Resource
    private UserPushPreferencesMapper userPushPreferencesMapper;
    @Resource
    private RocketChatService rocketChatService;

    @Override
    public UserPushPreferencesRespVO getPreferences(Long userId, Integer userType) {
        UserPushPreferencesDO row = userPushPreferencesMapper.selectByUserIdAndUserType(userId, userType);
        if (row == null) {
            return defaultRespVO();
        }
        return BeanUtils.toBean(row, UserPushPreferencesRespVO.class);
    }

    @Override
    public void savePreferences(Long userId, Integer userType, UserPushPreferencesSaveReqVO reqVO) {
        UserPushPreferencesDO existing = userPushPreferencesMapper.selectByUserIdAndUserType(userId, userType);
        UserPushPreferencesDO toSave = BeanUtils.toBean(reqVO, UserPushPreferencesDO.class);
        toSave.setUserId(userId);
        toSave.setUserType(userType);
        if (existing == null) {
            userPushPreferencesMapper.insert(toSave);
        } else {
            toSave.setId(existing.getId());
            userPushPreferencesMapper.updateById(toSave);
        }
        // 同步 IM 推送偏好到 Rocket.Chat（im=0 → pushNotifications:nothing，im=1 → all）
        if (reqVO.getIm() != null) {
            try {
                rocketChatService.setPushNotificationsPreference(userId, userType, reqVO.getIm() == 1);
            } catch (Exception e) {
                // RC 未启用或调用失败时静默忽略，不影响 yudao 偏好保存
            }
        }
    }

    @Override
    public boolean isCategoryEnabled(Long userId, Integer userType, String category) {
        UserPushPreferencesDO row = userPushPreferencesMapper.selectByUserIdAndUserType(userId, userType);
        if (row == null) {
            return true; // 无偏好则默认发送
        }
        if (row.getEnabled() != null && row.getEnabled() == 0) {
            return false; // 总开关关闭
        }
        return switch (category) {
            case "approval" -> row.getApproval() == null || row.getApproval() == 1;
            case "attendance" -> row.getAttendance() == null || row.getAttendance() == 1;
            case "report_received" -> row.getReportReceived() == null || row.getReportReceived() == 1;
            case "report_commented" -> row.getReportCommented() == null || row.getReportCommented() == 1;
            case "meeting_remind" -> row.getMeetingRemind() == null || row.getMeetingRemind() == 1;
            case "announcement_news" -> row.getAnnouncementNews() == null || row.getAnnouncementNews() == 1;
            case "im" -> row.getIm() == null || row.getIm() == 1;
            default -> true;
        };
    }

    private UserPushPreferencesRespVO defaultRespVO() {
        UserPushPreferencesRespVO vo = new UserPushPreferencesRespVO();
        vo.setEnabled(DEFAULT_ENABLED);
        vo.setSound(DEFAULT_SOUND);
        vo.setVibration(DEFAULT_VIBRATION);
        vo.setBadge(DEFAULT_BADGE);
        vo.setIm(DEFAULT_IM);
        vo.setApproval(DEFAULT_APPROVAL);
        vo.setAttendance(DEFAULT_ATTENDANCE);
        vo.setReportReceived(DEFAULT_REPORT_RECEIVED);
        vo.setReportCommented(DEFAULT_REPORT_COMMENTED);
        vo.setMeetingRemind(DEFAULT_MEETING_REMIND);
        vo.setMeetingRemindMinutes(DEFAULT_MEETING_REMIND_MINUTES);
        vo.setAnnouncementNews(DEFAULT_ANNOUNCEMENT_NEWS);
        return vo;
    }
}
