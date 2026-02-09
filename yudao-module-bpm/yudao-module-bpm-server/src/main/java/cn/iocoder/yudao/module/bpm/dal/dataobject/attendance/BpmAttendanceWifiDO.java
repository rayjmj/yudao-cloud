package cn.iocoder.yudao.module.bpm.dal.dataobject.attendance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 打卡 WiFi DO
 */
@TableName("bpm_attendance_wifi")
@KeySequence("bpm_attendance_wifi_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceWifiDO extends BaseDO {

    @TableId
    private Long id;

    /** 考勤组 ID */
    private Long groupId;

    /** WiFi 名称（SSID） */
    private String wifiName;

    /** WiFi MAC 地址（BSSID） */
    private String macAddress;

    private Long tenantId;

}
