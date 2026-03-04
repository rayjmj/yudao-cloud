package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.system.dal.redis.dataease.DataEaseOidcStateRedisDAO;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseOidcService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseAuthorizeContextDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

/**
 * DataEase OIDC 跳转编排 Service 实现
 */
@Service
public class DataEaseOidcServiceImpl implements DataEaseOidcService {

    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private DataEaseOidcStateRedisDAO dataEaseOidcStateRedisDAO;

    @Override
    public DataEaseAuthorizeContextDTO buildAuthorizeContext(String redirectUri, String target) {
        String entryUrl = StrUtil.isNotBlank(dataEaseProperties.getSsoAuthorizeUrl())
                ? dataEaseProperties.getSsoAuthorizeUrl()
                : dataEaseProperties.getBaseUrl();
        String callback = StrUtil.isNotBlank(redirectUri)
                ? redirectUri
                : dataEaseProperties.getSsoDefaultRedirectUri();
        if (!isRedirectUriAllowed(callback)) {
            throw new IllegalArgumentException("redirectUri 不在白名单中");
        }
        String targetUrl = StrUtil.blankToDefault(target, "/");
        String state = UUID.randomUUID().toString().replace("-", "");
        String nonce = UUID.randomUUID().toString().replace("-", "");

        DataEaseOidcStateRedisDAO.OidcStateTicket ticket = new DataEaseOidcStateRedisDAO.OidcStateTicket();
        ticket.setState(state);
        ticket.setNonce(nonce);
        ticket.setRedirectUri(callback);
        ticket.setTarget(targetUrl);
        dataEaseOidcStateRedisDAO.set(state, ticket);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(entryUrl);
        if (StrUtil.isNotBlank(callback)) {
            builder.queryParam("redirectUri", callback);
        }
        builder.queryParam("state", state);
        builder.queryParam("nonce", nonce);
        builder.queryParam("target", targetUrl);
        builder.queryParam("scope", dataEaseProperties.getSsoScope());
        DataEaseAuthorizeContextDTO context = new DataEaseAuthorizeContextDTO();
        context.setAuthorizeUrl(builder.build().toUriString());
        context.setState(state);
        context.setNonce(nonce);
        return context;
    }

    @Override
    public boolean validateAndConsumeState(String state, String nonce, String redirectUri) {
        if (StrUtil.isBlank(state)) {
            return false;
        }
        if (!isRedirectUriAllowed(redirectUri)) {
            return false;
        }
        DataEaseOidcStateRedisDAO.OidcStateTicket ticket = dataEaseOidcStateRedisDAO.get(state);
        if (ticket == null) {
            return false;
        }
        if (!StrUtil.equals(ticket.getNonce(), nonce)) {
            return false;
        }
        if (StrUtil.isNotBlank(redirectUri) && StrUtil.isNotBlank(ticket.getRedirectUri())
                && !StrUtil.equals(ticket.getRedirectUri(), redirectUri)) {
            return false;
        }
        dataEaseOidcStateRedisDAO.delete(state); // 一次性消费
        return true;
    }

    @Override
    public boolean isRedirectUriAllowed(String redirectUri) {
        if (StrUtil.isBlank(redirectUri)) {
            return false;
        }
        return dataEaseProperties.getOidcRedirectWhitelist().stream()
                .filter(StrUtil::isNotBlank)
                .anyMatch(allowed -> StrUtil.equals(StrUtil.trim(allowed), StrUtil.trim(redirectUri)));
    }
}
