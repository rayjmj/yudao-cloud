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
import java.time.LocalTime;

/**
 * 班次配置 DO
 *
 * 定义每个班次的上下班时间
 */
@TableName("bpm_attendance_shift")
@KeySequence("bpm_attendance_shift_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceShiftDO extends BaseDO {

    @TableId
    private Long id;

    /** 所属考勤组 */
    private Long groupId;

    /** 班次名称（如「早班」「晚班」「弹性班」） */
    private String name;

    /** 上班打卡时间（如 09:00） */
    private LocalTime checkInTime;

    /** 最早可打卡时间（如 07:00） */
    private LocalTime checkInStart;

    /** 上班打卡截止时间（如 09:30，之后算迟到） */
    private LocalTime checkInEnd;

    /** 下班打卡时间（如 18:00） */
    private LocalTime checkOutTime;

    /** 最早可下班打卡时间（如 17:30） */
    private LocalTime checkOutStart;

    /** 最晚下班打卡时间（如 23:59） */
    private LocalTime checkOutEnd;

    /** 迟到容忍分钟数（默认 0） */
    private Integer lateMinutes;

    /** 早退容忍分钟数（默认 0） */
    private Integer earlyMinutes;

    /** 弹性时间（分钟），仅弹性班制有效 */
    private Integer flexibleMinutes;

    /** 工作时长（小时），弹性班制按此判断 */
    private BigDecimal workHours;

    private Long tenantId;

}
