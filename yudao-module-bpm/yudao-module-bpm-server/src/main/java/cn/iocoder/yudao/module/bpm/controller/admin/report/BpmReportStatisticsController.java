package cn.iocoder.yudao.module.bpm.controller.admin.report;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportStatisticsRespVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportMapper;
import cn.iocoder.yudao.module.bpm.service.report.BpmReportTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 汇报统计")
@RestController
@RequestMapping("/bpm/report/statistics")
@Validated
public class BpmReportStatisticsController {

    @Resource
    private BpmReportMapper reportMapper;

    @Resource
    private BpmReportTemplateService reportTemplateService;

    @GetMapping("/summary")
    @Operation(summary = "汇报统计概览")
    @PreAuthorize("@ss.hasPermission('bpm:report:query')")
    public CommonResult<BpmReportStatisticsRespVO> getStatisticsSummary() {
        BpmReportStatisticsRespVO resp = new BpmReportStatisticsRespVO();
        LocalDate today = LocalDate.now();

        // 今日提交数
        Long todayCount = reportMapper.selectCount(new LambdaQueryWrapperX<BpmReportDO>()
                .eq(BpmReportDO::getReportDate, today)
                .eq(BpmReportDO::getStatus, 1));
        resp.setTodayCount(todayCount);

        // 本周提交数
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Long weekCount = reportMapper.selectCount(new LambdaQueryWrapperX<BpmReportDO>()
                .ge(BpmReportDO::getReportDate, weekStart)
                .le(BpmReportDO::getReportDate, today)
                .eq(BpmReportDO::getStatus, 1));
        resp.setWeekCount(weekCount);

        // 本月提交数
        LocalDate monthStart = today.with(TemporalAdjusters.firstDayOfMonth());
        Long monthCount = reportMapper.selectCount(new LambdaQueryWrapperX<BpmReportDO>()
                .ge(BpmReportDO::getReportDate, monthStart)
                .le(BpmReportDO::getReportDate, today)
                .eq(BpmReportDO::getStatus, 1));
        resp.setMonthCount(monthCount);

        // 按模板统计
        List<BpmReportTemplateDO> templates = reportTemplateService.getTemplateSimpleList();
        List<BpmReportStatisticsRespVO.TemplateStatVO> templateStats = new ArrayList<>();
        for (BpmReportTemplateDO template : templates) {
            Long count = reportMapper.selectCount(new LambdaQueryWrapperX<BpmReportDO>()
                    .eq(BpmReportDO::getTemplateId, template.getId())
                    .eq(BpmReportDO::getStatus, 1));
            BpmReportStatisticsRespVO.TemplateStatVO stat = new BpmReportStatisticsRespVO.TemplateStatVO();
            stat.setTemplateId(template.getId());
            stat.setTemplateName(template.getName());
            stat.setCount(count);
            templateStats.add(stat);
        }
        resp.setTemplateStats(templateStats);

        return success(resp);
    }

}
