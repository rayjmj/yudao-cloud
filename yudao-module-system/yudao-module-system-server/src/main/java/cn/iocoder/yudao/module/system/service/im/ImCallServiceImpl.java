package cn.iocoder.yudao.module.system.service.im;

import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.system.dal.dataobject.im.SystemImCallDO;
import cn.iocoder.yudao.module.system.dal.mysql.im.SystemImCallMapper;
import cn.iocoder.yudao.module.system.service.livekit.LiveKitTokenService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * IM 私聊/群聊通话服务实现
 *
 * <p>说明：</p>
 * <ul>
 *   <li>当前仅实现 1v1 通话的核心生命周期；</li>
 *   <li>通话状态机：RINGING -> IN_PROGRESS -> ENDED/MISSED/REJECTED；</li>
 *   <li>实际 LiveKit Token 生成由 {@link LiveKitTokenService} 提供，Controller 负责调用。</li>
 * </ul>
 *
 * @author yudao
 */
@Service
@Slf4j
public class ImCallServiceImpl implements ImCallService {

    private static final String MODE_AUDIO = "audio";
    private static final String MODE_VIDEO = "video";

    @Resource
    private SystemImCallMapper imCallMapper;

    @Resource
    private LiveKitTokenService liveKitTokenService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SystemImCallDO startCall(String conversationId, Long targetUserId, String mode, Long callerUserId) {
        if (!StringUtils.hasText(conversationId)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_CONVERSATION_ID_BLANK);
        }
        if (targetUserId == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_TARGET_USER_INVALID);
        }
        if (callerUserId == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_TARGET_USER_INVALID);
        }
        if (Objects.equals(callerUserId, targetUserId)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_TARGET_USER_INVALID);
        }
        String normalizedMode = normalizeMode(mode);

        Long tenantId = TenantContextHolder.getTenantId();
        String roomName = generateRoomName(conversationId, normalizedMode);

        SystemImCallDO call = SystemImCallDO.builder()
                .conversationId(conversationId)
                .callerId(callerUserId)
                .calleeId(targetUserId)
                .mode(normalizedMode)
                .roomName(roomName)
                .status("RINGING")
                .extra(null)
                .build();
        call.setTenantId(tenantId);
        imCallMapper.insert(call);
        log.info("[ImCall] startCall callId={} tenantId={} conv={} caller={} callee={} mode={}",
                call.getId(), tenantId, conversationId, callerUserId, targetUserId, normalizedMode);
        return call;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SystemImCallDO acceptCall(Long callId, Long calleeUserId) {
        Long tenantId = TenantContextHolder.getTenantId();
        SystemImCallDO call = imCallMapper.selectByIdAndTenantId(callId, tenantId);
        if (call == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_NOT_EXISTS);
        }
        if (!Objects.equals(call.getCalleeId(), calleeUserId)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_NOT_CALLEE);
        }
        if (!"RINGING".equals(call.getStatus())) {
            // 已被接听/结束/拒绝，直接返回现状
            return call;
        }
        call.setStatus("IN_PROGRESS");
        call.setStartTime(LocalDateTime.now());
        imCallMapper.updateById(call);
        log.info("[ImCall] acceptCall callId={} callee={}", callId, calleeUserId);
        return call;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectCall(Long callId, Long calleeUserId) {
        Long tenantId = TenantContextHolder.getTenantId();
        SystemImCallDO call = imCallMapper.selectByIdAndTenantId(callId, tenantId);
        if (call == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_NOT_EXISTS);
        }
        if (!Objects.equals(call.getCalleeId(), calleeUserId)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_NOT_CALLEE);
        }
        if (!"RINGING".equals(call.getStatus())) {
            return;
        }
        call.setStatus("REJECTED");
        call.setEndTime(LocalDateTime.now());
        call.setDurationSeconds(0);
        imCallMapper.updateById(call);
        log.info("[ImCall] rejectCall callId={} callee={}", callId, calleeUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endCall(Long callId, Long userId) {
        Long tenantId = TenantContextHolder.getTenantId();
        SystemImCallDO call = imCallMapper.selectByIdAndTenantId(callId, tenantId);
        if (call == null) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_NOT_EXISTS);
        }
        if (!Objects.equals(call.getCallerId(), userId) && !Objects.equals(call.getCalleeId(), userId)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_NOT_EXISTS);
        }
        if ("ENDED".equals(call.getStatus()) || "MISSED".equals(call.getStatus()) || "REJECTED".equals(call.getStatus())) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        call.setEndTime(now);
        if ("RINGING".equals(call.getStatus())) {
            call.setStatus("MISSED");
            call.setDurationSeconds(0);
        } else if ("IN_PROGRESS".equals(call.getStatus())) {
            call.setStatus("ENDED");
            if (call.getStartTime() != null) {
                long seconds = Duration.between(call.getStartTime(), now).getSeconds();
                call.setDurationSeconds((int) Math.max(seconds, 0));
            } else {
                call.setDurationSeconds(0);
            }
        } else {
            call.setDurationSeconds(0);
        }
        imCallMapper.updateById(call);
        log.info("[ImCall] endCall callId={} operator={}", callId, userId);
    }

    private static final int HISTORY_DEFAULT_LIMIT = 50;
    private static final int HISTORY_MAX_LIMIT = 500;

    @Override
    public List<SystemImCallDO> getCallHistory(String conversationId, Long tenantId) {
        return getCallHistory(conversationId, tenantId, HISTORY_DEFAULT_LIMIT);
    }

    @Override
    public List<SystemImCallDO> getCallHistory(String conversationId, Long tenantId, Integer limit) {
        if (!StringUtils.hasText(conversationId)) {
            throw ServiceExceptionUtil.exception(ErrorCodeConstants.IM_CALL_CONVERSATION_ID_BLANK);
        }
        int effectiveLimit = limit == null || limit <= 0 ? HISTORY_DEFAULT_LIMIT : Math.min(limit, HISTORY_MAX_LIMIT);
        return imCallMapper.selectByConversationId(conversationId, tenantId, effectiveLimit);
    }

    private String normalizeMode(String mode) {
        String m = (mode != null ? mode.toLowerCase() : MODE_AUDIO);
        if (!MODE_VIDEO.equals(m)) {
            m = MODE_AUDIO;
        }
        return m;
    }

    private String generateRoomName(String conversationId, String mode) {
        // call-d-{conversationId}-{timestamp}-{random}
        String safeConv = conversationId.replaceAll("[^a-zA-Z0-9_\\-]", "_");
        String ts = String.valueOf(System.currentTimeMillis());
        String rand = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        return "call-" + ("audio".equals(mode) ? "a" : "v") + "-" + safeConv + "-" + ts + "-" + rand;
    }
}

