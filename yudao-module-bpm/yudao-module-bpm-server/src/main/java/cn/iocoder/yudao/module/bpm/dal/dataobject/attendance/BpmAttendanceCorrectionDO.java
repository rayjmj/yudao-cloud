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
import java.time.LocalDateTime;

/**
 * 补卡申请 DO
 *
 * 走 BPM 审批的补卡
 */
@TableName("bpm_attendance_correction")
@KeySequence("bpm_attendance_correction_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmAttendanceCorrectionDO extends BaseDO {

    @TableId
    private Long id;

    /** 申请人 */
    private Long userId;

    /** 补卡日期 */
    private LocalDate attendanceDate;

    /**
     * 补卡类型：1=上班补卡，2=下班补卡
     */
    private Integer type;

    /** 补卡时间（声称的打卡时间） */
    private LocalDateTime correctionTime;

    /** 补卡原因 */
    private String reason;

    /**
     * 审批状态：0=审批中，1=已通过，2=已拒绝，3=已撤销
     */
    private Integer status;

    /** BPM 流程实例 ID */
    private String processInstanceId;

    private Long tenantId;

}
