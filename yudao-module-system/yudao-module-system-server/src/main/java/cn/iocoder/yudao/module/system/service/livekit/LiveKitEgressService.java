package cn.iocoder.yudao.module.system.service.livekit;

/**
 * LiveKit Egress 录制 API 服务
 *
 * @author yudao
 */
public interface LiveKitEgressService {

    /**
     * 启动房间合流录制
     *
     * @param roomName  房间名
     * @param meetingId 会议ID（用于存储路径）
     * @param tenantId  租户ID（用于存储路径）
     * @return egressId
     */
    String startRoomCompositeEgress(String roomName, Long meetingId, Long tenantId);

    /**
     * 停止录制
     *
     * @param egressId Egress 任务ID
     */
    void stopEgress(String egressId);

    /**
     * 获取 Egress 状态
     *
     * @param egressId Egress 任务ID
     * @return 状态信息，含 file_url（若已完成）
     */
    EgressInfo getEgressInfo(String egressId);

    record EgressInfo(String egressId, boolean running, String fileUrl, String status) {}
}
