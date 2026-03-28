package cn.iocoder.yudao.module.system.service.im;

import cn.iocoder.yudao.module.system.dal.dataobject.im.SystemImCallDO;

import java.util.List;

/**
 * IM 私聊/群聊通话服务
 *
 * <p>负责管理系统内的语音/视频通话生命周期，并封装 LiveKit Token 生成逻辑。</p>
 *
 * @author yudao
 */
public interface ImCallService {

    /**
     * 发起 1v1 通话（语音/视频）
     *
     * @param conversationId IM 会话ID（如 Rocket.Chat rid）
     * @param targetUserId   被叫用户ID
     * @param mode           通话模式：audio/video
     * @param callerUserId   主叫用户ID（当前登录人）
     * @return 创建的通话记录
     */
    SystemImCallDO startCall(String conversationId, Long targetUserId, String mode, Long callerUserId);

    /**
     * 被叫接听通话
     *
     * @param callId     通话ID
     * @param calleeUserId 被叫用户ID（当前登录人）
     * @return 更新后的通话记录
     */
    SystemImCallDO acceptCall(Long callId, Long calleeUserId);

    /**
     * 被叫拒绝通话
     *
     * @param callId       通话ID
     * @param calleeUserId 被叫用户ID
     * @param reason       拒绝原因：busy=忙线中，declined=已拒绝；null 时默认 declined
     */
    void rejectCall(Long callId, Long calleeUserId, String reason);

    /**
     * 任一方挂断通话
     *
     * @param callId  通话ID
     * @param userId  操作人用户ID
     */
    void endCall(Long callId, Long userId);

    /**
     * 查询某会话下的通话历史
     *
     * @param conversationId IM 会话ID
     * @param tenantId       租户ID
     * @return 通话记录列表（按时间倒序，默认最多 50 条）
     */
    List<SystemImCallDO> getCallHistory(String conversationId, Long tenantId);

    /**
     * 查询某会话下的通话历史（支持条数限制）
     *
     * @param conversationId IM 会话ID
     * @param tenantId       租户ID
     * @param limit          最大条数，null 表示使用默认 50，单次最多 500
     * @return 通话记录列表（按时间倒序）
     */
    List<SystemImCallDO> getCallHistory(String conversationId, Long tenantId, Integer limit);

    /**
     * 处理来电超时：RINGING 超过指定秒数未接听 → MISSED，reject_reason=timeout，发送 call_rejected
     *
     * @param timeoutSeconds 超时秒数，默认 30
     * @return 处理的通话数量
     */
    int processCallTimeout(int timeoutSeconds);

    /**
     * 获取当前用户的待接来电列表（状态为 RINGING 且 calleeId = userId）
     *
     * @param userId   当前登录用户ID
     * @param tenantId 租户ID
     * @return RINGING 状态的通话记录
     */
    List<SystemImCallDO> getPendingCalls(Long userId, Long tenantId);
}

