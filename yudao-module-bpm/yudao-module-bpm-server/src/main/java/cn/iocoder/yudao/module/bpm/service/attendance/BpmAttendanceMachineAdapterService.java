package cn.iocoder.yudao.module.bpm.service.attendance;

/**
 * 考勤机协议适配器 Service
 *
 * 负责处理不同品牌/协议的考勤机数据对接：
 * - 中控智慧 ADMS 协议
 * - 海康威视/大华 HTTP Webhook
 * - 通用 HTTP JSON 推送
 */
public interface BpmAttendanceMachineAdapterService {

    /**
     * 处理中控 ZKTeco ATTLOG 格式数据
     *
     * @param serialNumber 设备序列号
     * @param attlogData   ATTLOG 文本数据（制表符分隔，多行）
     * @return 成功处理的记录数
     */
    int processZktecoAttlog(String serialNumber, String attlogData);

    /**
     * 处理海康威视/大华等设备的 Webhook 事件
     *
     * @param serialNumber 设备序列号
     * @param eventType    事件类型
     * @param eventData    事件 JSON 数据
     * @return 成功处理的记录数
     */
    int processWebhookEvent(String serialNumber, String eventType, String eventData);

    /**
     * 设备心跳上报处理
     *
     * @param serialNumber 设备序列号
     * @param protocol     协议类型
     */
    void onDeviceHeartbeat(String serialNumber, String protocol);

}
