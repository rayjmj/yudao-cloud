package cn.iocoder.yudao.module.system.controller.admin.im;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.im.SystemImCallDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import cn.iocoder.yudao.module.system.service.im.ImCallService;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitTokenService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理后台 - IM 通话（语音/视频）
 *
 * <p>说明：
 * <ul>
 *   <li>当前实现 1v1 通话的发起/接听/拒绝/挂断；</li>
 *   <li>LiveKit Token 在 start/accept 阶段生成，并返回给前端。</li>
 * </ul>
 * </p>
 *
 * @author yudao
 */
@Tag(name = "管理后台 - IM 通话")
@RestController
@RequestMapping("/system/im/call")
@Validated
public class ImCallController {

    @Resource
    private ImCallService imCallService;

    @Resource
    private LiveKitTokenService liveKitTokenService;

    @Resource
    private LiveKitProperties liveKitProperties;

    @Resource
    private AdminUserService adminUserService;

    @PostMapping("/start")
    @Operation(summary = "发起 1v1 通话（语音/视频）")
    public CommonResult<ImCallTokenRespVO> start(@Valid @RequestBody ImCallStartReqVO reqVO) {
        Long userId = getLoginUserId();
        SystemImCallDO call = imCallService.startCall(
                reqVO.getConversationId(),
                reqVO.getTargetUserId(),
                reqVO.getMode(),
                userId
        );
        // 主叫加入房间的 Token
        String identity = "admin:" + userId;
        String token = liveKitTokenService.createJoinToken(
                call.getRoomName(),
                identity,
                2 * 60 * 60, // 2 小时
                true,
                true,
                true
        );
        ImCallTokenRespVO resp = new ImCallTokenRespVO();
        resp.setCallId(call.getId());
        resp.setMode(call.getMode());
        resp.setRoomName(call.getRoomName());
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());
        return success(resp);
    }

    @PostMapping("/accept")
    @Operation(summary = "接听通话")
    public CommonResult<ImCallTokenRespVO> accept(@Valid @RequestBody ImCallAcceptReqVO reqVO) {
        Long userId = getLoginUserId();
        SystemImCallDO call = imCallService.acceptCall(reqVO.getCallId(), userId);
        String identity = "admin:" + userId;
        String token = liveKitTokenService.createJoinToken(
                call.getRoomName(),
                identity,
                2 * 60 * 60,
                true,
                true,
                true
        );
        ImCallTokenRespVO resp = new ImCallTokenRespVO();
        resp.setCallId(call.getId());
        resp.setMode(call.getMode());
        resp.setRoomName(call.getRoomName());
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());
        return success(resp);
    }

    @PostMapping("/reject")
    @Operation(summary = "拒绝通话")
    public CommonResult<Boolean> reject(@Valid @RequestBody ImCallRejectReqVO reqVO) {
        Long userId = getLoginUserId();
        imCallService.rejectCall(reqVO.getCallId(), userId, reqVO.getReason());
        return success(true);
    }

    @PostMapping("/end")
    @Operation(summary = "挂断通话")
    public CommonResult<Boolean> end(@Valid @RequestBody ImCallIdReqVO reqVO) {
        Long userId = getLoginUserId();
        imCallService.endCall(reqVO.getCallId(), userId);
        return success(true);
    }

    @GetMapping("/history")
    @Operation(summary = "获取某会话的通话记录（最近若干条）")
    public CommonResult<List<SystemImCallDO>> history(
            @RequestParam("conversationId") String conversationId,
            @RequestParam(value = "limit", required = false) @jakarta.validation.constraints.Max(500) Integer limit) {
        Long tenantId = TenantContextHolder.getTenantId();
        List<SystemImCallDO> list = imCallService.getCallHistory(conversationId, tenantId, limit);
        return success(list);
    }

    @GetMapping("/pending")
    @Operation(summary = "获取当前用户的待接来电（WebSocket 断开时轮询降级用）")
    public CommonResult<List<ImCallPendingRespVO>> pending() {
        Long userId = getLoginUserId();
        Long tenantId = TenantContextHolder.getTenantId();
        List<SystemImCallDO> calls = imCallService.getPendingCalls(userId, tenantId);
        List<ImCallPendingRespVO> result = new ArrayList<>(calls.size());
        for (SystemImCallDO call : calls) {
            ImCallPendingRespVO vo = new ImCallPendingRespVO();
            vo.setCallId(call.getId());
            vo.setRoomName(call.getRoomName());
            vo.setMode(call.getMode());
            vo.setCallerId(call.getCallerId());
            vo.setConversationId(call.getConversationId());
            // 查主叫姓名
            AdminUserDO caller = adminUserService.getUser(call.getCallerId());
            vo.setCallerName(caller != null
                    ? StrUtil.blankToDefault(caller.getNickname(), caller.getUsername())
                    : "User" + call.getCallerId());
            result.add(vo);
        }
        return success(result);
    }
}

