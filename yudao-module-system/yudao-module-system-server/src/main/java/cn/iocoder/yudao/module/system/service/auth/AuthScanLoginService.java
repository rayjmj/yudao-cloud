package cn.iocoder.yudao.module.system.service.auth;

import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.iocoder.yudao.module.system.dal.redis.auth.AuthScanLoginRedisDAO.AuthScanLoginTicket;

/**
 * App 扫码登录 Service 接口
 */
public interface AuthScanLoginService {

    /**
     * 创建扫码登录 ticket（Web 端调用）
     *
     * @return ticketId
     */
    String createTicket();

    /**
     * 轮询获取登录结果（Web 端调用）
     *
     * @param ticketId ticket
     * @return 状态与登录结果，confirmed 时含 accessToken 等
     */
    AuthScanLoginPollVO poll(String ticketId);

    /**
     * App 确认扫码登录（App 已登录用户扫码后调用，需携带 Bearer Token）
     *
     * @param ticketId   ticket
     * @param appToken   App 端的 accessToken（从 Authorization 获取）
     */
    void confirm(String ticketId, String appToken);

    /**
     * 轮询响应 VO
     */
    class AuthScanLoginPollVO {
        /** waiting | scanned | confirmed */
        private String status;
        private String accessToken;
        private String refreshToken;
        private Long userId;
        private String expiresTime;

        public static AuthScanLoginPollVO fromTicket(AuthScanLoginTicket t) {
            if (t == null) return null;
            AuthScanLoginPollVO vo = new AuthScanLoginPollVO();
            vo.setStatus(t.getStatus());
            vo.setAccessToken(t.getAccessToken());
            vo.setRefreshToken(t.getRefreshToken());
            vo.setUserId(t.getUserId());
            vo.setExpiresTime(t.getExpiresTime());
            return vo;
        }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getExpiresTime() { return expiresTime; }
        public void setExpiresTime(String expiresTime) { this.expiresTime = expiresTime; }
    }
}
