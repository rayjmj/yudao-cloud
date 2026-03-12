package cn.iocoder.yudao.module.system.service.livekit;

/**
 * LiveKit 访问 Token 生成服务
 *
 * <p>用于为前端/其他服务签发加入房间所需的 JWT Token。</p>
 *
 * @author yudao
 */
public interface LiveKitTokenService {

    /**
     * 生成加入房间的 Token
     *
     * @param roomName   房间名（不可为空）
     * @param identity   参会人身份标识（通常为 yudaoUserId 或 userType:tenant:userId 组合，不可为空）
     * @param ttlSeconds Token 有效期（秒），建议在 60 ~ 86400（1 分钟 ~ 24 小时）之间
     * @param canPublish 是否允许发布音视频轨道
     * @param canSubscribe 是否允许订阅他人轨道
     * @param canPublishData 是否允许发送数据通道消息
     * @return 签名后的 JWT 字符串
     */
    String createJoinToken(String roomName,
                           String identity,
                           long ttlSeconds,
                           boolean canPublish,
                           boolean canSubscribe,
                           boolean canPublishData);

    /**
     * 生成房间管理 Token（用于 Room API：静音、请出等）
     *
     * @param roomName   房间名（不可为空）
     * @param ttlSeconds Token 有效期（秒）
     * @return 签名后的 JWT 字符串
     */
    String createRoomAdminToken(String roomName, long ttlSeconds);

    /**
     * 生成 Egress 录制 Token（需 roomRecord 权限）
     *
     * @param roomName   房间名（不可为空）
     * @param ttlSeconds Token 有效期（秒）
     * @return 签名后的 JWT 字符串
     */
    String createEgressToken(String roomName, long ttlSeconds);
}

