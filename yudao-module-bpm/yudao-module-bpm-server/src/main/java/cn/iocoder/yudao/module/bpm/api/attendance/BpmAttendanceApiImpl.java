package cn.iocoder.yudao.module.bpm.api.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.api.attendance.dto.BpmAttendanceMonthlySummaryDTO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceDailyDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceDailyMapper;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class BpmAttendanceApiImpl implements BpmAttendanceApi {

    @Resource
    private BpmAttendanceDailyMapper attendanceDailyMapper;

    @Override
    public CommonResult<BpmAttendanceMonthlySummaryDTO> getMonthlySummary(Long userId, String month) {
        YearMonth ym = YearMonth.parse(month, DateTimeFormatter.ofPattern("yyyy-MM"));
        LocalDate monthStart = ym.atDay(1);
        LocalDate monthEnd = ym.atEndOfMonth();

        List<BpmAttendanceDailyDO> dailyList = attendanceDailyMapper.selectByUserIdAndMonth(userId, monthStart, monthEnd);

        BpmAttendanceMonthlySummaryDTO dto = new BpmAttendanceMonthlySummaryDTO();
        dto.setUserId(userId);

        int lateCount = 0, earlyLeaveCount = 0, absentDays = 0, leaveDays = 0, tripDays = 0, workDays = 0;
        BigDecimal overtimeHours = BigDecimal.ZERO;

        for (BpmAttendanceDailyDO daily : dailyList) {
            // result: 0=正常, 1=异常, 2=休息, 3=请假, 4=出差
            if (daily.getResult() != null) {
                switch (daily.getResult()) {
                    case 0: workDays++; break;
                    case 1: workDays++; break; // 异常也算出勤，但统计迟到/早退
                    case 3: leaveDays++; break;
                    case 4: tripDays++; break;
                }
            }
            // checkInStatus: 1=迟到
            if (Integer.valueOf(1).equals(daily.getCheckInStatus())) {
                lateCount++;
            }
            // checkOutStatus: 2=早退
            if (Integer.valueOf(2).equals(daily.getCheckOutStatus())) {
                earlyLeaveCount++;
            }
            // 缺卡状态3且无请假/出差 → 旷工
            if (Integer.valueOf(3).equals(daily.getCheckInStatus())
                    && daily.getResult() != null && daily.getResult() != 3 && daily.getResult() != 4) {
                absentDays++;
            }
            if (daily.getOvertimeHours() != null) {
                overtimeHours = overtimeHours.add(daily.getOvertimeHours());
            }
        }

        dto.setLateCount(lateCount);
        dto.setEarlyLeaveCount(earlyLeaveCount);
        dto.setAbsentDays(absentDays);
        dto.setLeaveDays(leaveDays);
        dto.setBusinessTripDays(tripDays);
        dto.setOvertimeHours(overtimeHours);
        dto.setActualWorkDays(workDays);

        return success(dto);
    }

}
