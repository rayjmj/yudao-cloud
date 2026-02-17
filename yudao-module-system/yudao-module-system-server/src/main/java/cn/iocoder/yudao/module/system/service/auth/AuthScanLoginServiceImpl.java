package cn.iocoder.yudao.module.system.service.auth;

import cn.hutool.core.util.IdUtil;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.util.monitor.TracerUtils;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.system.api.logger.dto.LoginLogCreateReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.oauth2.OAuth2AccessTokenDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.redis.auth.AuthScanLoginRedisDAO;
import cn.iocoder.yudao.module.system.dal.redis.auth.AuthScanLoginRedisDAO.AuthScanLoginTicket;
import cn.iocoder.yudao.module.system.enums.logger.LoginLogTypeEnum;
import cn.iocoder.yudao.module.system.enums.logger.LoginResultEnum;
import cn.iocoder.yudao.module.system.enums.oauth2.OAuth2ClientConstants;
import cn.iocoder.yudao.module.system.service.logger.LoginLogService;
import cn.iocoder.yudao.module.system.service.oauth2.OAuth2TokenService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.AUTH_LOGIN_BAD_CREDENTIALS;

/**
 * App 扫码登录 Service 实现
 */
@Service
@Slf4j
public class AuthScanLoginServiceImpl implements AuthScanLoginService {

    @Resource
    private AuthScanLoginRedisDAO scanLoginRedisDAO;
    @Resource
    private OAuth2TokenService oauth2TokenService;
    @Resource
    private AdminUserService userService;
    @Resource
    private LoginLogService loginLogService;

    @Override
    public String createTicket() {
        String ticketId = IdUtil.fastSimpleUUID();
        AuthScanLoginTicket ticket = new AuthScanLoginTicket();
        ticket.setStatus("waiting");
        scanLoginRedisDAO.set(ticketId, ticket);
        return ticketId;
    }

    @Override
    public AuthScanLoginPollVO poll(String ticketId) {
        AuthScanLoginTicket ticket = scanLoginRedisDAO.get(ticketId);
        if (ticket == null) {
            AuthScanLoginPollVO vo = new AuthScanLoginPollVO();
            vo.setStatus("expired");
            return vo;
        }
        return AuthScanLoginPollVO.fromTicket(ticket);
    }

    @Override
    public void confirm(String ticketId, String appToken) {
        AuthScanLoginTicket ticket = scanLoginRedisDAO.get(ticketId);
        if (ticket == null) {
            throw exception(AUTH_LOGIN_BAD_CREDENTIALS);
        }
        if ("confirmed".equals(ticket.getStatus())) {
            return; // 已确认过，幂等
        }
        // 校验 App 端 token，获取 userId
        OAuth2AccessTokenDO appAccessToken = oauth2TokenService.getAccessToken(appToken);
        if (appAccessToken == null) {
            throw exception(AUTH_LOGIN_BAD_CREDENTIALS);
        }
        Long userId = appAccessToken.getUserId();
        AdminUserDO user = userService.getUser(userId);
        if (user == null) {
            throw exception(AUTH_LOGIN_BAD_CREDENTIALS);
        }
        // 为 Web 端创建新 token（同一用户，新会话）
        OAuth2AccessTokenDO webToken = oauth2TokenService.createAccessToken(
                userId, UserTypeEnum.ADMIN.getValue(), OAuth2ClientConstants.CLIENT_ID_DEFAULT, null);
        ticket.setStatus("confirmed");
        ticket.setAccessToken(webToken.getAccessToken());
        ticket.setRefreshToken(webToken.getRefreshToken());
        ticket.setUserId(webToken.getUserId());
        ticket.setExpiresTime(webToken.getExpiresTime() != null ? webToken.getExpiresTime().toString() : null);
        scanLoginRedisDAO.set(ticketId, ticket);
        // 记录登录日志
        LoginLogCreateReqDTO reqDTO = new LoginLogCreateReqDTO();
        reqDTO.setLogType(LoginLogTypeEnum.LOGIN_SCAN.getType());
        reqDTO.setTraceId(TracerUtils.getTraceId());
        reqDTO.setUserId(userId);
        reqDTO.setUserType(UserTypeEnum.ADMIN.getValue());
        reqDTO.setUsername(user.getUsername());
        reqDTO.setUserAgent(ServletUtils.getUserAgent());
        reqDTO.setUserIp(ServletUtils.getClientIP());
        reqDTO.setResult(LoginResultEnum.SUCCESS.getResult());
        loginLogService.createLoginLog(reqDTO);
        // 更新最后登录时间
        userService.updateUserLogin(userId, ServletUtils.getClientIP());
    }
}
