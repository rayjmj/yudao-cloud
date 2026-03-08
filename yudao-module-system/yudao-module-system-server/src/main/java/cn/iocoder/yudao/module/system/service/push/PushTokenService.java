package cn.iocoder.yudao.module.system.service.push;

import cn.iocoder.yudao.module.system.dal.dataobject.push.PushTokenDO;

import java.util.List;

/**
 * App 推送 Token Service
 *
 * @author Itabashi
 */
public interface PushTokenService {

    /**
     * 保存或更新用户的推送 Token（按平台：ios / android）
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @param platform 平台：ios（Expo）、android（阿里云）
     * @param token    推送 Token
     */
    void saveOrUpdate(Long userId, Integer userType, String platform, String token);

    /**
     * 根据用户与平台获取推送 Token
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @param platform 平台
     * @return Token，未绑定则 null
     */
    String getToken(Long userId, Integer userType, String platform);

    /**
     * 根据用户获取该用户所有平台的推送 Token 列表（用于发送时按平台分发）
     *
     * @param userId   用户编号
     * @param userType 用户类型
     * @return 该用户已绑定的 Token 列表（含 platform）
     */
    List<PushTokenDO> getTokensByUser(Long userId, Integer userType);

    /**
     * 获取指定用户类型下所有已绑定 Token 的用户 ID 列表（去重）
     *
     * @param userType 用户类型
     * @return 用户 ID 列表
     */
    java.util.List<Long> getDistinctUserIdsByUserType(Integer userType);

}
