package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceDailyPageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceMonthlyReportRespVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceDailyDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.attendance.BpmAttendanceDailyMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 考勤统计")
@RestController
@RequestMapping("/attendance/daily")
@Validated
public class BpmAttendanceDailyController {

    @Resource
    private BpmAttendanceDailyMapper dailyMapper;

    @GetMapping("/my-stat")
    @Operation(summary = "我的考勤统计（按月）")
    @Parameter(name = "month", description = "月份，格式 yyyy-MM", required = true, example = "2026-02")
    public CommonResult<List<BpmAttendanceDailyDO>> getMyAttendanceStat(@RequestParam("month") String month) {
        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<BpmAttendanceDailyDO> list = dailyMapper.selectByUserIdAndMonth(getLoginUserId(), start, end);
        return success(list);
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('attendance:daily:query')")
    @Operation(summary = "每日考勤汇总分页")
    public CommonResult<PageResult<BpmAttendanceDailyDO>> getDailyPage(@Valid BpmAttendanceDailyPageReqVO reqVO) {
        return success(dailyMapper.selectPage(reqVO));
    }

    @GetMapping("/monthly-report")
    @PreAuthorize("@ss.hasPermission('attendance:daily:query')")
    @Operation(summary = "月度考勤报表")
    public CommonResult<List<BpmAttendanceMonthlyReportRespVO>> getMonthlyReport(
            @RequestParam(value = "groupId", required = false) Long groupId,
            @RequestParam("month") String month) {
        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<BpmAttendanceDailyDO> dailyList = dailyMapper.selectByDateRange(start, end);
        return success(aggregateMonthlyReport(dailyList, ym));
    }

    @GetMapping("/export")
    @Operation(summary = "导出月度考勤报表 Excel")
    @PreAuthorize("@ss.hasPermission('attendance:report:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportMonthlyReport(
            @RequestParam(value = "groupId", required = false) Long groupId,
            @RequestParam("month") String month,
            HttpServletResponse response) throws IOException {
        YearMonth ym = YearMonth.parse(month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<BpmAttendanceDailyDO> dailyList = dailyMapper.selectByDateRange(start, end);
        List<BpmAttendanceMonthlyReportRespVO> reportList = aggregateMonthlyReport(dailyList, ym);
        // 导出 Excel
        ExcelUtils.write(response, "考勤月报_" + month + ".xls", "数据",
                BpmAttendanceMonthlyReportRespVO.class, reportList);
    }

    @PutMapping("/confirm")
    @PreAuthorize("@ss.hasPermission('attendance:daily:update')")
    @Operation(summary = "确认考勤记录")
    public CommonResult<Boolean> confirmDaily(@RequestBody List<Long> ids) {
        for (Long id : ids) {
            BpmAttendanceDailyDO daily = dailyMapper.selectById(id);
            if (daily != null) {
                daily.setConfirmed(true);
                dailyMapper.updateById(daily);
            }
        }
        return success(true);
    }

    // ==================== 私有方法 ====================

    /**
     * 将每日考勤记录聚合为月度报表（每人一行）
     */
    private List<BpmAttendanceMonthlyReportRespVO> aggregateMonthlyReport(
            List<BpmAttendanceDailyDO> dailyList, YearMonth yearMonth) {
        // 计算应出勤天数（工作日数，排除周六日）
        int shouldDays = calculateWorkdays(yearMonth);

        // 按 userId 分组聚合
        Map<Long, BpmAttendanceMonthlyReportRespVO> reportMap = new LinkedHashMap<>();
        for (BpmAttendanceDailyDO daily : dailyList) {
            Long userId = daily.getUserId();
            BpmAttendanceMonthlyReportRespVO report = reportMap.computeIfAbsent(userId, k -> {
                BpmAttendanceMonthlyReportRespVO vo = new BpmAttendanceMonthlyReportRespVO();
                vo.setUserId(userId);
                vo.setShouldDays(shouldDays);
                vo.setActualDays(0);
                vo.setNormalDays(0);
                vo.setLateTimes(0);
                vo.setEarlyTimes(0);
                vo.setMissTimes(0);
                vo.setAbsentDays(0);
                vo.setCorrectionTimes(0);
                vo.setOutsideTimes(0);
                vo.setOvertimeHours(BigDecimal.ZERO);
                vo.setTotalWorkHours(BigDecimal.ZERO);
                return vo;
            });

            // result: 0=正常, 1=异常, 2=休息, 3=请假, 4=出差
            Integer result = daily.getResult();
            if (result != null && result != 2) { // 非休息日都算实际出勤
                report.setActualDays(report.getActualDays() + 1);
            }
            if (result != null && result == 0) {
                report.setNormalDays(report.getNormalDays() + 1);
            }

            // checkInStatus: 0=正常, 1=迟到, 3=缺卡, 4=补卡
            Integer checkInStatus = daily.getCheckInStatus();
            if (checkInStatus != null) {
                if (checkInStatus == 1) report.setLateTimes(report.getLateTimes() + 1);
                if (checkInStatus == 3) report.setMissTimes(report.getMissTimes() + 1);
                if (checkInStatus == 4) report.setCorrectionTimes(report.getCorrectionTimes() + 1);
            }

            // checkOutStatus: 0=正常, 2=早退, 3=缺卡, 4=补卡
            Integer checkOutStatus = daily.getCheckOutStatus();
            if (checkOutStatus != null) {
                if (checkOutStatus == 2) report.setEarlyTimes(report.getEarlyTimes() + 1);
                if (checkOutStatus == 3) report.setMissTimes(report.getMissTimes() + 1);
                if (checkOutStatus == 4) report.setCorrectionTimes(report.getCorrectionTimes() + 1);
            }

            // 上下班都缺卡 = 旷工
            if (checkInStatus != null && checkOutStatus != null
                    && checkInStatus == 3 && checkOutStatus == 3) {
                report.setAbsentDays(report.getAbsentDays() + 1);
            }

            // 外出次数
            if (daily.getOutsideCount() != null) {
                report.setOutsideTimes(report.getOutsideTimes() + daily.getOutsideCount());
            }

            // 加班时长
            if (daily.getOvertimeHours() != null) {
                report.setOvertimeHours(report.getOvertimeHours().add(daily.getOvertimeHours()));
            }

            // 工作时长
            if (daily.getWorkHours() != null) {
                report.setTotalWorkHours(report.getTotalWorkHours().add(daily.getWorkHours()));
            }
        }

        return new ArrayList<>(reportMap.values());
    }

    /**
     * 计算某月的工作日天数（排除周六日）
     */
    private int calculateWorkdays(YearMonth yearMonth) {
        int workdays = 0;
        LocalDate date = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        while (!date.isAfter(end)) {
            DayOfWeek dow = date.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                workdays++;
            }
            date = date.plusDays(1);
        }
        return workdays;
    }

}
