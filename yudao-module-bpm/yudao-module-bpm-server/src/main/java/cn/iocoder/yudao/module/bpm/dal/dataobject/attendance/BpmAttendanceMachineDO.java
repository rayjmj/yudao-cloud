package cn.iocoder.yudao.module.bpm.dal.dataobject.attendance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 考勤机 DO
 *
 * 管理实体考勤机设备，对齐企业微信支持的主流品牌（共 67+ 款设备）：
 * - 得力（Deli）：19款，HTTP Webhook / ADMS 推送
 * - ZKTeco 熵基：10款，ADMS 推送 / TCP SDK 拉取
 * - 海康威视（Hikvision）：8款，ISAPI/ISUP/HTTP Webhook
 * - 大华股份（Dahua）：8款，HTTP Webhook 回调
 * - 宇泛（UNIUBI）：5款，HTTP Webhook / API 推送
 * - 安威士（ANVIZ）：5款，HTTP Webhook / API 推送
 * - 宇视科技（Uniview）：4款，HTTP Webhook
 * - 天敏（10moons）：3款，HTTP Webhook / ADMS
 * - 科密（Comet）：2款，ADMS / API 推送
 * - 浩顺（Hysoon）：2款，ADMS / API 推送
 * - 应人（PRESP）：1款，API 推送
 * - 通用 HTTP 设备：标准 JSON API 推送
 */
@TableName("bpm_attendance_machine")
@KeySequence("bpm_attendance_machine_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceMachineDO extends BaseDO {

    @TableId
    private Long id;

    /** 设备名称（如「前台人脸机」） */
    private String name;

    /** 设备序列号（唯一标识，厂商出厂 SN） */
    private String serialNumber;

    /** 设备密钥（用于接口认证） */
    private String deviceSecret;

    /** 设备类型：1=指纹机，2=人脸识别机，3=刷卡机，4=混合型 */
    private Integer deviceType;

    /**
     * 设备品牌（对齐企业微信）：
     * deli=得力, zkteco=中控熵基, hikvision=海康威视, dahua=大华股份,
     * uniubi=宇泛, anviz=安威士, uniview=宇视科技, 10moons=天敏,
     * comet=科密, hysoon=浩顺, presp=应人,
     * dingtalk=钉钉, generic=通用设备
     */
    private String brand;

    /**
     * 数据同步协议：
     * adms      - 中控 ADMS Push 协议（设备主动推送到服务端）
     * pull_sdk  - SDK 主动拉取（服务端定时连接设备获取数据）
     * isapi     - 海康 ISAPI 事件订阅
     * webhook   - HTTP Webhook 回调（通用）
     * api_push  - 标准 JSON API 推送（本系统原生接口）
     */
    private String syncProtocol;

    /** 设备连接地址（SDK拉取模式下的设备IP:端口，如 192.168.1.100:4370） */
    private String deviceAddress;

    /** 设备连接端口（SDK拉取模式下使用） */
    private Integer devicePort;

    /** 通信密钥/SDK密码（部分设备需要，如中控的 commKey） */
    private String commPassword;

    /** 所属考勤组 ID */
    private Long groupId;

    /** 安装位置/地址 */
    private String location;

    /** 设备 IP 地址 */
    private String ipAddress;

    /** 纬度 */
    private BigDecimal latitude;

    /** 经度 */
    private BigDecimal longitude;

    /** 状态：0=在线，1=离线，2=故障 */
    private Integer status;

    /** 最后心跳时间 */
    private LocalDateTime lastHeartbeatTime;

    /** 最后成功同步时间 */
    private LocalDateTime lastSyncTime;

    /** 最后同步结果描述 */
    private String lastSyncResult;

    /** 同步数据的员工 ID 映射方式：user_id=直接用系统用户ID，work_no=工号映射 */
    private String userMappingType;

    /** 固件版本 */
    private String firmwareVersion;

    /** 备注 */
    private String remark;

    /** 租户 ID */
    private Long tenantId;

}
