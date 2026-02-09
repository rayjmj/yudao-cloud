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
 * 每日考勤汇总 DO
 *
 * 每人每天一条汇总记录，便于统计
 */
@TableName("bpm_attendance_daily")
@KeySequence("bpm_attendance_daily_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceDailyDO extends BaseDO {

    @TableId
    private Long id;

    /** 员工 ID */
    private Long userId;

    /** 考勤组 ID */
    private Long groupId;

    /** 班次 ID */
    private Long shiftId;

    /** 日期 */
    private LocalDate attendanceDate;

    /** 实际上班打卡时间 */
    private LocalDateTime checkInTime;

    /**
     * 上班状态：0=正常，1=迟到，3=缺卡，4=补卡
     */
    private Integer checkInStatus;

    /** 实际下班打卡时间 */
    private LocalDateTime checkOutTime;

    /**
     * 下班状态：0=正常，2=早退，3=缺卡，4=补卡
     */
    private Integer checkOutStatus;

    /** 实际工作时长（小时） */
    private BigDecimal workHours;

    /** 加班时长 */
    private BigDecimal overtimeHours;

    /** 外出打卡次数 */
    private Integer outsideCount;

    /**
     * 当日结果：0=正常，1=异常（有迟到/早退/缺卡），2=休息，3=请假，4=出差
     */
    private Integer result;

    /** 是否已确认（HR 月底确认） */
    private Boolean confirmed;

    private Long tenantId;

}
