package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthLoginRespVO;
import cn.iocoder.yudao.module.system.controller.admin.auth.vo.AuthSocialLoginReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseAuthorizeUrlReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseAuthorizeUrlRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseCallbackLoginReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseCallbackLoginRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.auth.AdminAuthService;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseAuditService;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseOidcService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseAuthorizeContextDTO;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import cn.hutool.core.util.StrUtil;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataEase OIDC")
@RestController
@RequestMapping("/system/dataease/oidc")
@Validated
public class DataEaseOidcController {

    @Resource
    private DataEaseOidcService dataEaseOidcService;
    @Resource
    private AdminAuthService adminAuthService;
    @Resource
    private AdminUserService adminUserService;
    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private DataEaseAuditService dataEaseAuditService;

    @PostMapping("/authorize-url")
    @Operation(summary = "获取 DataEase 授权地址")
    @PreAuthorize("@ss.hasPermission('system:dataease:access')")
    public CommonResult<DataEaseAuthorizeUrlRespVO> authorizeUrl(@Valid @RequestBody DataEaseAuthorizeUrlReqVO reqVO) {
        String redirectUri = StrUtil.blankToDefault(reqVO.getRedirectUri(), dataEaseProperties.getSsoDefaultRedirectUri());
        if (!dataEaseOidcService.isRedirectUriAllowed(redirectUri)) {
            dataEaseAuditService.record("oidc_authorize_rejected", "redirectUri=" + redirectUri);
            return error(40011, "redirectUri 不在白名单中");
        }
        DataEaseAuthorizeContextDTO context = dataEaseOidcService.buildAuthorizeContext(redirectUri, reqVO.getTarget());
        DataEaseAuthorizeUrlRespVO vo = new DataEaseAuthorizeUrlRespVO();
        vo.setAuthorizeUrl(context.getAuthorizeUrl());
        vo.setState(context.getState());
        vo.setNonce(context.getNonce());
        dataEaseAuditService.record("oidc_authorize_url", "state=" + context.getState());
        return success(vo);
    }

    @PostMapping("/callback-login")
    @Operation(summary = "DataEase OIDC 回调登录")
    @PermitAll
    public CommonResult<DataEaseCallbackLoginRespVO> callbackLogin(@Valid @RequestBody DataEaseCallbackLoginReqVO reqVO) {
        String redirectUri = StrUtil.blankToDefault(reqVO.getRedirectUri(), dataEaseProperties.getSsoDefaultRedirectUri());
        if (!dataEaseOidcService.isRedirectUriAllowed(redirectUri)) {
            dataEaseAuditService.record("oidc_callback_rejected", "redirectUri=" + redirectUri);
            return error(40011, "redirectUri 不在白名单中");
        }
        boolean stateValid = dataEaseOidcService.validateAndConsumeState(reqVO.getState(), reqVO.getNonce(), redirectUri);
        if (!stateValid) {
            dataEaseAuditService.record("oidc_callback_rejected", "state/nonce invalid, state=" + reqVO.getState());
            return error(40010, "OIDC state 或 nonce 无效或已过期");
        }
        AuthSocialLoginReqVO socialReq = AuthSocialLoginReqVO.builder()
                .type(dataEaseProperties.getOidcSocialType())
                .code(reqVO.getCode())
                .state(reqVO.getState())
                .build();
        AuthLoginRespVO loginResp = adminAuthService.socialLogin(socialReq);
        DataEaseCallbackLoginRespVO vo = new DataEaseCallbackLoginRespVO();
        vo.setUserId(loginResp.getUserId());
        vo.setAccessToken(loginResp.getAccessToken());
        vo.setRefreshToken(loginResp.getRefreshToken());
        vo.setExpiresTime(loginResp.getExpiresTime());
        AdminUserDO user = adminUserService.getUser(loginResp.getUserId());
        vo.setTenantId(user != null ? user.getTenantId() : null);
        dataEaseAuditService.record("oidc_callback_success", "userId=" + loginResp.getUserId());
        return success(vo);
    }
}
