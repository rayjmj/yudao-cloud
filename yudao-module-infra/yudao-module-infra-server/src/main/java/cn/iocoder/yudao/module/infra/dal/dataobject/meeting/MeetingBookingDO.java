package cn.iocoder.yudao.module.infra.dal.dataobject.meeting;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 会议室预约记录 DO
 */
@TableName("meeting_booking")
@KeySequence("meeting_booking_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingBookingDO extends BaseDO {

    @TableId
    private Long id;
    /** 会议室ID */
    private Long roomId;
    /** 会议主题 */
    private String title;
    /** 预约人ID */
    private Long bookerId;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 重复类型（0=不重复 1=每天 2=每周 3=每月） */
    private Integer repeatType;
    /** 重复结束日期 */
    private LocalDate repeatEndDate;
    /** 状态（0=已取消 1=已预约 2=已签到 3=已结束） */
    private Integer status;
    /** 备注 */
    private String remark;
    /** 关联的线上会议ID（system_meeting.id），同步创建时写入 */
    private Long meetingId;

    /** 有效预约状态：已预约、已签到 */
    public static final int STATUS_BOOKED = 1;
    public static final int STATUS_SIGNED = 2;
    public static final int STATUS_CANCELLED = 0;
    public static final int STATUS_ENDED = 3;
}
