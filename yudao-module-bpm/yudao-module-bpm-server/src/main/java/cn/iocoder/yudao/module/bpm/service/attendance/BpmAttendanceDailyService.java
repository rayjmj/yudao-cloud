package cn.iocoder.yudao.module.bpm.service.attendance;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 考勤日汇总 Service
 */
public interface BpmAttendanceDailyService {

    /**
     * 计算指定日期的考勤日汇总
     *
     * <p>逻辑流程：</p>
     * <ol>
     *   <li>查询该日期所有打卡记录（bpm_attendance_record）</li>
     *   <li>按员工分组</li>
     *   <li>对照排班和班次信息，计算上班/下班状态</li>
     *   <li>写入或更新 bpm_attendance_daily 表</li>
     * </ol>
     *
     * @param date 日期
     * @return 处理的员工记录数
     */
    int calculateDailySummary(LocalDate date);

    /**
     * 计算指定用户、指定日期的考勤日汇总（仅单人）
     *
     * <p>用于打卡后实时刷新该用户当日汇总，避免全量重算</p>
     *
     * @param userId 用户 ID
     * @param date   日期
     */
    void calculateDailySummaryForUser(Long userId, LocalDate date);

    /**
     * 设置指定用户、日期范围内的当日结果为请假/出差（BPM 审批通过后调用）
     *
     * @param userId 用户 ID
     * @param start  开始日期（含）
     * @param end    结束日期（含）
     * @param result 当日结果：3=请假，4=出差
     */
    void setDailyResultForUserDateRange(Long userId, LocalDate start, LocalDate end, int result);

    /**
     * 累加指定用户、日期的加班时长（BPM 加班审批通过后调用）
     *
     * @param userId  用户 ID
     * @param date    日期
     * @param addHours 加班时长（小时）
     */
    void addOvertimeForUserDate(Long userId, LocalDate date, BigDecimal addHours);

}
