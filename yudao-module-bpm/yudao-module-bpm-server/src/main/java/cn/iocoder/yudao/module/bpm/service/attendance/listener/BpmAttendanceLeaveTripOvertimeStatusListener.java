package cn.iocoder.yudao.module.bpm.service.attendance.listener;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.bpm.api.event.BpmProcessInstanceStatusEvent;
import cn.iocoder.yudao.module.bpm.enums.task.BpmProcessInstanceStatusEnum;
import cn.iocoder.yudao.module.bpm.framework.flowable.core.enums.BpmnVariableConstants;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceDailyService;
import cn.iocoder.yudao.module.bpm.service.task.BpmProcessInstanceService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * 考勤请假/出差/加班审批通过后，更新每日考勤汇总（当日结果=请假/出差，或累加加班时长）
 *
 * <p>监听流程 key：attendance_leave、attendance_trip、attendance_overtime</p>
 * <p>流程变量需含：PROCESS_START_USER_ID、startTime、endTime（请假/出差）；workDate、startTime、endTime 或加班时长（加班）</p>
 */
@Component
@Slf4j
public class BpmAttendanceLeaveTripOvertimeStatusListener implements ApplicationListener<BpmProcessInstanceStatusEvent> {

    private static final Set<String> PROCESS_KEYS = Set.of("attendance_leave", "attendance_trip", "attendance_overtime");

    /** 当日结果：请假 */
    private static final int RESULT_LEAVE = 3;
    /** 当日结果：出差 */
    private static final int RESULT_TRIP = 4;

    @Resource
    private BpmProcessInstanceService processInstanceService;

    @Resource
    private BpmAttendanceDailyService dailyService;

    @Override
    public void onApplicationEvent(BpmProcessInstanceStatusEvent event) {
        if (!PROCESS_KEYS.contains(event.getProcessDefinitionKey())) {
            return;
        }
        // 仅处理审批通过；驳回/取消时请假/出差/加班不生效，无需回写
        if (!BpmProcessInstanceStatusEnum.APPROVE.getStatus().equals(event.getStatus())) {
            log.debug("[onApplicationEvent] 流程 {} 状态 {}，跳过考勤回写",
                    event.getId(), event.getStatus());
            return;
        }
        try {
            ProcessInstance instance = processInstanceService.getProcessInstance(event.getId());
            if (instance == null || instance.getProcessVariables() == null) {
                return;
            }
            Map<String, Object> vars = instance.getProcessVariables();
            Object startUserIdObj = vars.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID);
            if (startUserIdObj == null) {
                return;
            }
            long userId = toLong(startUserIdObj);

            String key = event.getProcessDefinitionKey();
            if ("attendance_leave".equals(key)) {
                applyLeaveOrTrip(userId, vars, RESULT_LEAVE);
            } else if ("attendance_trip".equals(key)) {
                applyLeaveOrTrip(userId, vars, RESULT_TRIP);
            } else if ("attendance_overtime".equals(key)) {
                applyOvertime(userId, vars);
            }
        } catch (Exception e) {
            log.warn("[BpmAttendanceLeaveTripOvertimeStatusListener] 处理流程 {} 考勤回写失败", event.getId(), e);
        }
    }

    private void applyLeaveOrTrip(long userId, Map<String, Object> vars, int result) {
        LocalDate start = parseDateFromObject(vars.get("startTime"));
        LocalDate end = parseDateFromObject(vars.get("endTime"));
        if (start == null || end == null) {
            return;
        }
        if (end.isBefore(start)) {
            end = start;
        }
        dailyService.setDailyResultForUserDateRange(userId, start, end, result);
    }

    private void applyOvertime(long userId, Map<String, Object> vars) {
        LocalDate workDate = parseDateFromObject(vars.get("workDate"));
        if (workDate == null) {
            return;
        }
        // 优先从表单字段取加班时长；若无则用 endTime - startTime 估算
        Object hoursObj = vars.get("overtimeHours");
        if (hoursObj != null) {
            BigDecimal hours = toBigDecimal(hoursObj);
            if (hours != null && hours.compareTo(BigDecimal.ZERO) > 0) {
                dailyService.addOvertimeForUserDate(userId, workDate, hours);
                return;
            }
        }
        LocalDateTime start = parseDateTime(vars.get("startTime"));
        LocalDateTime end = parseDateTime(vars.get("endTime"));
        if (start != null && end != null && end.isAfter(start)) {
            long minutes = java.time.Duration.between(start, end).toMinutes();
            BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 1, java.math.RoundingMode.HALF_UP);
            dailyService.addOvertimeForUserDate(userId, workDate, hours);
        }
    }

    private static long toLong(Object o) {
        if (o instanceof Number) {
            return ((Number) o).longValue();
        }
        return Long.parseLong(String.valueOf(o));
    }

    private static BigDecimal toBigDecimal(Object o) {
        if (o == null) return null;
        if (o instanceof BigDecimal) return (BigDecimal) o;
        if (o instanceof Number) return BigDecimal.valueOf(((Number) o).doubleValue());
        String s = String.valueOf(o);
        if (StrUtil.isBlank(s)) return null;
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static LocalDate parseDateFromObject(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDate) return (LocalDate) o;
        if (o instanceof LocalDateTime) return ((LocalDateTime) o).toLocalDate();
        if (o instanceof Date) {
            return ((Date) o).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        String s = String.valueOf(o);
        if (StrUtil.isBlank(s)) return null;
        try {
            return DateUtil.parseDate(s).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        } catch (Exception e) {
            return null;
        }
    }

    private static LocalDateTime parseDateTime(Object o) {
        if (o == null) return null;
        if (o instanceof LocalDateTime) return (LocalDateTime) o;
        if (o instanceof Date) {
            return ((Date) o).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        return null;
    }
}
