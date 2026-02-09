package cn.iocoder.yudao.module.bpm.job.attendance;

import cn.iocoder.yudao.module.bpm.job.InfraJobStatusChecker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

/**
 * 考勤打卡提醒定时任务
 *
 * <p>每天执行两次：</p>
 * <ul>
 *   <li>上午 9:05 - 检查未签到的员工，发送上班打卡提醒</li>
 *   <li>下午 17:55 - 提醒即将下班的员工记得签退</li>
 * </ul>
 *
 * <p>提醒方式：</p>
 * <ul>
 *   <li>系统站内消息</li>
 *   <li>TODO: 对接企业微信/钉钉消息推送</li>
 *   <li>TODO: 对接短信推送</li>
 * </ul>
 *
 * <p>管理入口：基础设施 → 定时任务</p>
 */
@Component
@Slf4j
public class AttendanceRemindJob {

    private static final String HANDLER_CHECK_IN = "attendanceCheckInRemindJob";
    private static final String HANDLER_CHECK_OUT = "attendanceCheckOutRemindJob";

    @Resource
    private InfraJobStatusChecker jobStatusChecker;

    /**
     * 上午 9:05 执行 - 上班打卡提醒
     */
    @Scheduled(cron = "0 5 9 * * ?")
    public void executeCheckIn() {
        // 检查管理后台的任务状态，暂停则跳过
        if (!jobStatusChecker.shouldExecute(HANDLER_CHECK_IN)) {
            return;
        }
        log.info("[AttendanceRemindJob] 开始发送上班打卡提醒");
        try {
            int count = sendCheckInRemind();
            log.info("[AttendanceRemindJob] 上班打卡提醒完成，发送 {} 条", count);
        } catch (Exception e) {
            log.error("[AttendanceRemindJob] 上班打卡提醒执行失败", e);
        }
    }

    /**
     * 下午 17:55 执行 - 下班打卡提醒
     */
    @Scheduled(cron = "0 55 17 * * ?")
    public void executeCheckOut() {
        // 检查管理后台的任务状态，暂停则跳过
        if (!jobStatusChecker.shouldExecute(HANDLER_CHECK_OUT)) {
            return;
        }
        log.info("[AttendanceRemindJob] 开始发送下班打卡提醒");
        try {
            int count = sendCheckOutRemind();
            log.info("[AttendanceRemindJob] 下班打卡提醒完成，发送 {} 条", count);
        } catch (Exception e) {
            log.error("[AttendanceRemindJob] 下班打卡提醒执行失败", e);
        }
    }

    /**
     * 发送上班打卡提醒
     * 查找当天应签到但未签到的员工，发送提醒消息
     */
    private int sendCheckInRemind() {
        // TODO: 查询排班表，找出当天应上班但 9:05 前仍未打卡的员工
        // TODO: 通过站内消息/企业微信/短信等渠道发送提醒
        // 1. 查询所有考勤组中，今天应上班的员工列表
        // 2. 查询 bpm_attendance_record，过滤出今天有 type=1（签到）记录的员工
        // 3. 差集 = 未打卡员工
        // 4. 发送消息通知
        log.info("[AttendanceRemindJob] 上班打卡提醒（待完善业务逻辑）");
        return 0;
    }

    /**
     * 发送下班打卡提醒
     * 提醒即将下班的员工记得签退
     */
    private int sendCheckOutRemind() {
        // TODO: 查询排班表，找出当天应下班的员工，发送签退提醒
        // 1. 查询所有考勤组中，今天应上班的员工列表
        // 2. 发送下班打卡提醒消息
        log.info("[AttendanceRemindJob] 下班打卡提醒（待完善业务逻辑）");
        return 0;
    }

}
