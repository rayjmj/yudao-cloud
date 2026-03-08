package cn.iocoder.yudao.module.system.controller.admin.user;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.push.UserPushPreferencesRespVO;
import cn.iocoder.yudao.module.system.controller.admin.user.vo.push.UserPushPreferencesSaveReqVO;
import cn.iocoder.yudao.module.system.service.push.UserPushPreferencesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理后台 - 用户推送偏好（App 设置页消息通知）
 */
@Tag(name = "管理后台 - 用户推送偏好")
@RestController
@RequestMapping("/system/user")
@Validated
public class UserPushPreferencesController {

    @Resource
    private UserPushPreferencesService userPushPreferencesService;

    @GetMapping("/push-preferences")
    @Operation(summary = "获取当前用户的推送偏好")
    public CommonResult<UserPushPreferencesRespVO> getPushPreferences() {
        Long userId = getLoginUserId();
        UserPushPreferencesRespVO vo = userPushPreferencesService.getPreferences(userId, UserTypeEnum.ADMIN.getValue());
        return success(vo);
    }

    @PutMapping("/push-preferences")
    @Operation(summary = "保存当前用户的推送偏好")
    public CommonResult<Boolean> savePushPreferences(@Valid @RequestBody UserPushPreferencesSaveReqVO reqVO) {
        Long userId = getLoginUserId();
        userPushPreferencesService.savePreferences(userId, UserTypeEnum.ADMIN.getValue(), reqVO);
        return success(true);
    }
}
