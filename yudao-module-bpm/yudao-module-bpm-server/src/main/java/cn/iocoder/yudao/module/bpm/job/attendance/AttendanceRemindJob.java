package cn.iocoder.yudao.module.bpm.job.attendance;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceGroupDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceRecordMapper;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceGroupService;
import cn.iocoder.yudao.module.bpm.job.InfraJobStatusChecker;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

/**
 * 考勤打卡提醒定时任务
 *
 * <p>每天执行两次：</p>
 * <ul>
 *   <li>上午 9:05 - 检查未签到的员工，发送上班打卡提醒（含 App 推送）</li>
 *   <li>下午 17:55 - 提醒即将下班的员工记得签退（含 App 推送）</li>
 * </ul>
 *
 * <p>管理入口：基础设施 → 定时任务</p>
 */
@Component
@Slf4j
public class AttendanceRemindJob {

    private static final String HANDLER_CHECK_IN = "attendanceCheckInRemindJob";
    private static final String HANDLER_CHECK_OUT = "attendanceCheckOutRemindJob";
    private static final int TYPE_CHECK_IN = 1;
    private static final int TYPE_CHECK_OUT = 2;

    @Resource
    private InfraJobStatusChecker jobStatusChecker;

    @Resource
    private BpmAttendanceGroupService attendanceGroupService;

    @Resource
    private BpmAttendanceRecordMapper attendanceRecordMapper;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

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
     * 查找考勤组内当天应签到但未签到的员工，发送 App 推送
     */
    private int sendCheckInRemind() {
        Set<Long> allMemberIds = collectAllGroupMemberIds();
        if (CollUtil.isEmpty(allMemberIds)) return 0;
        LocalDate today = LocalDate.now();
        int sent = 0;
        for (Long userId : allMemberIds) {
            List<BpmAttendanceRecordDO> records = attendanceRecordMapper.selectByUserIdAndDate(userId, today);
            boolean hasCheckIn = records != null && records.stream().anyMatch(r -> TYPE_CHECK_IN == r.getType());
            if (!hasCheckIn) {
                sent += sendAttendanceNotifyAndPush(userId, "上班打卡提醒", "记得及时上班打卡哦", "attendance_remind_check_in");
            }
        }
        return sent;
    }

    /**
     * 发送下班打卡提醒
     * 仅向已签到(type=1)但未签退(type=2)的员工推送，避免重复打扰
     */
    private int sendCheckOutRemind() {
        Set<Long> allMemberIds = collectAllGroupMemberIds();
        if (CollUtil.isEmpty(allMemberIds)) return 0;
        LocalDate today = LocalDate.now();
        int sent = 0;
        for (Long userId : allMemberIds) {
            List<BpmAttendanceRecordDO> records = attendanceRecordMapper.selectByUserIdAndDate(userId, today);
            boolean hasCheckIn = records != null && records.stream().anyMatch(r -> TYPE_CHECK_IN == r.getType());
            boolean hasCheckOut = records != null && records.stream().anyMatch(r -> TYPE_CHECK_OUT == r.getType());
            if (hasCheckIn && !hasCheckOut) {
                sent += sendAttendanceNotifyAndPush(userId, "下班打卡提醒", "记得及时下班签退哦", "attendance_remind_check_out");
            }
        }
        return sent;
    }

    /** 汇总所有开启考勤组的成员 ID（含 memberUserIds + memberDeptIds 展开） */
    private Set<Long> collectAllGroupMemberIds() {
        List<BpmAttendanceGroupDO> groups = attendanceGroupService.getGroupSimpleList();
        if (CollUtil.isEmpty(groups)) return Collections.emptySet();
        Set<Long> userIds = new HashSet<>();
        for (BpmAttendanceGroupDO g : groups) {
            if (CollUtil.isNotEmpty(g.getMemberUserIds())) {
                userIds.addAll(g.getMemberUserIds());
            }
            if (CollUtil.isNotEmpty(g.getMemberDeptIds())) {
                try {
                    List<AdminUserRespDTO> deptUsers = adminUserApi.getUserListByDeptIds(g.getMemberDeptIds()).getCheckedData();
                    if (CollUtil.isNotEmpty(deptUsers)) {
                        deptUsers.forEach(u -> userIds.add(u.getId()));
                    }
                } catch (Exception e) {
                    log.warn("[AttendanceRemindJob] 获取部门用户失败 deptIds={}", g.getMemberDeptIds(), e);
                }
            }
        }
        return userIds;
    }

    private int sendAttendanceNotifyAndPush(Long userId, String title, String body, String templateCode) {
        try {
            NotifySendSingleToUserReqDTO notifyReq = new NotifySendSingleToUserReqDTO();
            notifyReq.setUserId(userId);
            notifyReq.setTemplateCode(templateCode);
            notifyReq.setTemplateParams(Collections.emptyMap());
            notifyMessageSendApi.sendSingleMessageToAdmin(notifyReq).checkError();
        } catch (Exception e) {
            log.debug("[AttendanceRemindJob] 站内信失败 userId={} templateCode={}", userId, templateCode, e);
        }
        try {
            AppPushSendReqDTO req = new AppPushSendReqDTO();
            req.setUserId(userId);
            req.setTitle(title);
            req.setBody(body);
            req.setCategory(PushCategoryConstants.ATTENDANCE);
            appPushApi.sendPushToAdmin(req);
            return 1;
        } catch (Exception e) {
            log.debug("[AttendanceRemindJob] 推送失败 userId={}", userId, e);
            return 0;
        }
    }

}
