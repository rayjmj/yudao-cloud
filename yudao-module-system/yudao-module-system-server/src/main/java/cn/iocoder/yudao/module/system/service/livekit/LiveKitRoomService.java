package cn.iocoder.yudao.module.system.service.livekit;

/**
 * LiveKit Room API 服务（静音、请出等）
 *
 * @author yudao
 */
public interface LiveKitRoomService {

    /**
     * 静音指定参会人的麦克风
     *
     * @param roomName            房间名
     * @param participantIdentity 参会人 identity（如 admin:123）
     */
    void muteParticipant(String roomName, String participantIdentity);

    /**
     * 请出指定参会人
     *
     * @param roomName            房间名
     * @param participantIdentity 参会人 identity
     */
    void removeParticipant(String roomName, String participantIdentity);
}
