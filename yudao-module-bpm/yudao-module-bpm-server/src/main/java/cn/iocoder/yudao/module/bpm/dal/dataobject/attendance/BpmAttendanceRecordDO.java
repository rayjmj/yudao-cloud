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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 打卡记录 DO（核心表）
 *
 * 每次打卡一条记录
 */
@TableName("bpm_attendance_record")
@KeySequence("bpm_attendance_record_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceRecordDO extends BaseDO {

    @TableId
    private Long id;

    /** 打卡员工 ID */
    private Long userId;

    /** 考勤组 ID */
    private Long groupId;

    /** 对应班次 ID */
    private Long shiftId;

    /** 考勤日期 */
    private LocalDate attendanceDate;

    /**
     * 打卡类型：1=上班，2=下班，3=外出，4=外出返回
     */
    private Integer type;

    /** 实际打卡时间 */
    private LocalDateTime checkTime;

    /**
     * 打卡状态：0=正常，1=迟到，2=早退，3=缺卡，4=补卡，5=外勤
     */
    private Integer status;

    /** 打卡纬度 */
    private BigDecimal latitude;

    /** 打卡经度 */
    private BigDecimal longitude;

    /** 打卡地址（反地理编码） */
    private String address;

    /**
     * 定位结果：0=范围内，1=范围外，2=无法定位
     */
    private Integer locationResult;

    /** 打卡时连接的 WiFi */
    private String wifiName;

    /** WiFi MAC */
    private String wifiMac;

    /** 设备标识（防作弊用） */
    private String deviceId;

    /** 拍照打卡图片 URL */
    private String photoUrl;

    /** 备注（外出打卡必填） */
    private String remark;

    /**
     * 来源：0=手动打卡，1=考勤机，2=补卡，3=系统自动
     */
    private Integer source;

    private Long tenantId;

}
