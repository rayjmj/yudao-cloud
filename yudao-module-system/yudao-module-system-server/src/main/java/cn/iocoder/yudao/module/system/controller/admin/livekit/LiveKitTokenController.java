package cn.iocoder.yudao.module.system.controller.admin.livekit;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.livekit.vo.LiveKitTokenCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.livekit.vo.LiveKitTokenRespVO;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitTokenService;
import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - LiveKit 调试 / 通用 Token 生成接口
 *
 * <p>说明：
 * <ul>
 *   <li>仅在 {@code yudao.livekit.enabled = true} 时返回有效 Token；</li>
 *   <li>建议在权限上仅开放给内部管理/运维角色使用，业务侧可在自己的模块包装更细粒度的接口。</li>
 * </ul>
 * </p>
 *
 * @author yudao
 */
@Tag(name = "管理后台 - LiveKit 调试")
@RestController
@RequestMapping("/system/livekit")
@Validated
public class LiveKitTokenController {

    @Resource
    private LiveKitTokenService liveKitTokenService;

    @Resource
    private LiveKitProperties liveKitProperties;

    @PostMapping("/token")
    @Operation(summary = "生成 LiveKit 房间访问 Token（内部/调试接口）")
    public CommonResult<LiveKitTokenRespVO> createToken(@Valid @RequestBody LiveKitTokenCreateReqVO reqVO) {
        if (!Boolean.TRUE.equals(liveKitProperties.getEnabled())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.LIVEKIT_DISABLED);
        }

        long ttl = reqVO.getTtlSeconds() != null ? reqVO.getTtlSeconds() : 3600L;
        boolean canPublish = reqVO.getCanPublish() == null || reqVO.getCanPublish();
        boolean canSubscribe = reqVO.getCanSubscribe() == null || reqVO.getCanSubscribe();
        boolean canPublishData = reqVO.getCanPublishData() == null || reqVO.getCanPublishData();

        String token = liveKitTokenService.createJoinToken(
                reqVO.getRoomName(),
                reqVO.getIdentity(),
                ttl,
                canPublish,
                canSubscribe,
                canPublishData
        );

        LiveKitTokenRespVO resp = new LiveKitTokenRespVO();
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());
        return success(resp);
    }
}

