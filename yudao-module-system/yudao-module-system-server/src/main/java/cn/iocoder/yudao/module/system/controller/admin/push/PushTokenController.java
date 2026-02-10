package cn.iocoder.yudao.module.system.controller.admin.push;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.system.service.push.PushTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理后台 - App 推送 Token（登录 App 后上报 Expo Push Token，用于审批等推送）
 *
 * @author Itabashi
 */
@Tag(name = "管理后台 - App 推送 Token")
@RestController
@RequestMapping("/system/push-token")
@Validated
public class PushTokenController {

    @Resource
    private PushTokenService pushTokenService;

    @PutMapping("/save")
    @Operation(summary = "上报当前用户的推送 Token（App 登录后调用）")
    public CommonResult<Boolean> savePushToken(
            @RequestParam @NotBlank(message = "推送 Token 不能为空") String token,
            @RequestParam @NotBlank(message = "平台不能为空") String platform) {
        Long userId = getLoginUserId();
        pushTokenService.saveOrUpdate(userId, UserTypeEnum.ADMIN.getValue(), platform, token);
        return success(true);
    }

}
