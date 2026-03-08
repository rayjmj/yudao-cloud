package cn.iocoder.yudao.module.system.service.push;

import cn.iocoder.yudao.module.system.controller.admin.user.vo.push.UserPushPreferencesRespVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.push.UserPushPreferencesSaveReqVO;

/**
 * 用户推送偏好 Service
 */
public interface UserPushPreferencesService {

    /**
     * 获取用户的推送偏好（无则返回默认值）
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @return 推送偏好
     */
    UserPushPreferencesRespVO getPreferences(Long userId, Integer userType);

    /**
     * 保存用户的推送偏好
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @param reqVO    偏好数据
     */
    void savePreferences(Long userId, Integer userType, UserPushPreferencesSaveReqVO reqVO);

    /**
     * 检查指定类别的推送是否对用户开启
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @param category 类别：approval, attendance, report_received, report_commented, meeting_remind, announcement_news, im
     * @return true 表示可发送
     */
    boolean isCategoryEnabled(Long userId, Integer userType, String category);
}
