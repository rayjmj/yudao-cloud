package cn.iocoder.yudao.module.system.service.dataease;

import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseAuthorizeContextDTO;

/**
 * DataEase OIDC 跳转编排 Service
 */
public interface DataEaseOidcService {

    /**
     * 生成 DataEase 授权入口 URL
     *
     * @param redirectUri 回调地址
     * @param target      登录成功后的目标地址
     * @return 授权上下文
     */
    DataEaseAuthorizeContextDTO buildAuthorizeContext(String redirectUri, String target);

    /**
     * 校验并消费 state
     */
    boolean validateAndConsumeState(String state, String nonce, String redirectUri);

    /**
     * 校验 redirectUri 是否在白名单中
     */
    boolean isRedirectUriAllowed(String redirectUri);
}
