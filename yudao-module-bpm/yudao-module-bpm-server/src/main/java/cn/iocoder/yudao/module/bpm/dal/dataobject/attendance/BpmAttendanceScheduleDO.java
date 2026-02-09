package cn.iocoder.yudao.module.bpm.dal.dataobject.attendance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 排班 DO
 *
 * 某考勤组/某员工某天用哪个班次
 */
@TableName("bpm_attendance_schedule")
@KeySequence("bpm_attendance_schedule_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceScheduleDO extends BaseDO {

    @TableId
    private Long id;

    /** 考勤组 ID */
    private Long groupId;

    /** 员工 ID */
    private Long userId;

    /** 排班日期 */
    private LocalDate scheduleDate;

    /** 班次 ID（0=休息） */
    private Long shiftId;

    private Long tenantId;

}
