package cn.iocoder.yudao.module.system.service.im;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.GroupCallStartReqVO;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.ImCallTokenRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.im.SystemImCallDO;
import cn.iocoder.yudao.module.system.dal.mysql.im.SystemImCallMapper;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.module.system.framework.livekit.config.LiveKitProperties;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitTokenService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class GroupCallServiceImpl implements GroupCallService {

    @Resource
    private SystemImCallMapper imCallMapper;

    @Resource
    private LiveKitTokenService liveKitTokenService;

    @Resource
    private LiveKitProperties liveKitProperties;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImCallTokenRespVO startGroupCall(GroupCallStartReqVO reqVO, Long userId) {
        String mode = reqVO.getMode() != null ? reqVO.getMode().toLowerCase() : "audio";
        if (!"video".equals(mode)) mode = "audio";

        String roomName = generateGroupRoomName(reqVO.getConversationId(), mode);
        Long tenantId = TenantContextHolder.getTenantId();

        SystemImCallDO call = SystemImCallDO.builder()
                .conversationId(reqVO.getConversationId())
                .callerId(userId)
                .calleeId(0L)
                .mode(mode)
                .roomName(roomName)
                .status("IN_PROGRESS")
                .startTime(LocalDateTime.now())
                .extra("{\"type\":\"group\"}")
                .build();
        call.setTenantId(tenantId);
        imCallMapper.insert(call);

        String identity = "admin:" + userId;
        String token = liveKitTokenService.createJoinToken(roomName, identity, 4 * 3600, true, true, true);

        ImCallTokenRespVO resp = new ImCallTokenRespVO();
        resp.setCallId(call.getId());
        resp.setMode(mode);
        resp.setRoomName(roomName);
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());

        log.info("[GroupCall] started callId={} conv={} user={}", call.getId(), reqVO.getConversationId(), userId);
        return resp;
    }

    @Override
    public ImCallTokenRespVO joinGroupCall(Long callId, Long userId) {
        Long tenantId = TenantContextHolder.getTenantId();
        SystemImCallDO call = imCallMapper.selectByIdAndTenantId(callId, tenantId);
        if (call == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.GROUP_CALL_NOT_EXISTS);
        }
        if ("ENDED".equals(call.getStatus()) || "MISSED".equals(call.getStatus())) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.GROUP_CALL_ALREADY_ENDED);
        }

        String identity = "admin:" + userId;
        String token = liveKitTokenService.createJoinToken(call.getRoomName(), identity, 4 * 3600, true, true, true);

        ImCallTokenRespVO resp = new ImCallTokenRespVO();
        resp.setCallId(call.getId());
        resp.setMode(call.getMode());
        resp.setRoomName(call.getRoomName());
        resp.setToken(token);
        resp.setServerUrl(liveKitProperties.getServerUrl());

        log.info("[GroupCall] joined callId={} user={}", callId, userId);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaveGroupCall(Long callId, Long userId) {
        Long tenantId = TenantContextHolder.getTenantId();
        SystemImCallDO call = imCallMapper.selectByIdAndTenantId(callId, tenantId);
        if (call == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.GROUP_CALL_NOT_EXISTS);
        }
        log.info("[GroupCall] user left callId={} user={}", callId, userId);
    }

    private String generateGroupRoomName(String conversationId, String mode) {
        String safeConv = conversationId.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        String ts = String.valueOf(System.currentTimeMillis());
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        return "call-p-" + safeConv + "-" + ts + "-" + rand;
    }
}
