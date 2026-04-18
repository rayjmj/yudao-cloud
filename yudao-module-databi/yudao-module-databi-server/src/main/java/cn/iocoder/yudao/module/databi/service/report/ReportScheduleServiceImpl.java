package cn.iocoder.yudao.module.databi.service.report;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.report.ReportScheduleDO;
import cn.iocoder.yudao.module.databi.dal.mysql.report.ReportScheduleMapper;
import cn.iocoder.yudao.module.databi.engine.report.ReportScreenshotService;
import cn.iocoder.yudao.module.databi.engine.report.ReportSenderFactory;
import cn.iocoder.yudao.module.databi.enums.ResourceTypeEnum;
import cn.iocoder.yudao.module.databi.service.dashboard.DashboardService;
import cn.iocoder.yudao.module.databi.service.screen.ScreenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 定时报告 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class ReportScheduleServiceImpl implements ReportScheduleService {

    private final ReportScheduleMapper reportScheduleMapper;
    private final ReportScreenshotService reportScreenshotService;
    private final ReportSenderFactory reportSenderFactory;
    private final DashboardService dashboardService;
    private final ScreenService screenService;

    @Override
    public Long createReportSchedule(ReportScheduleDO schedule) {
        // 默认启用
        if (schedule.getEnabled() == null) {
            schedule.setEnabled(true);
        }
        reportScheduleMapper.insert(schedule);
        return schedule.getId();
    }

    @Override
    public void updateReportSchedule(ReportScheduleDO schedule) {
        // 校验存在
        validateReportScheduleExists(schedule.getId());
        // 更新
        reportScheduleMapper.updateById(schedule);
    }

    @Override
    public void deleteReportSchedule(Long id) {
        // 校验存在
        validateReportScheduleExists(id);
        // 删除
        reportScheduleMapper.deleteById(id);
    }

    @Override
    public PageResult<ReportScheduleDO> getReportSchedulePage(PageParam pageParam) {
        return reportScheduleMapper.selectPage(pageParam, new LambdaQueryWrapperX<ReportScheduleDO>()
                .orderByDesc(ReportScheduleDO::getId));
    }

    @Override
    public void sendNow(Long id) {
        ReportScheduleDO schedule = validateReportScheduleExists(id);

        // 1. 生成截图
        String format = schedule.getFormat() != null ? schedule.getFormat() : "png";
        byte[] screenshot;
        String reportName;
        try {
            if (ResourceTypeEnum.DASHBOARD.getType().equals(schedule.getResourceType())) {
                screenshot = reportScreenshotService.screenshotDashboard(schedule.getResourceId(), format);
                reportName = "仪表盘报告-" + schedule.getName();
            } else if (ResourceTypeEnum.SCREEN.getType().equals(schedule.getResourceType())) {
                screenshot = reportScreenshotService.screenshotScreen(schedule.getResourceId(), format);
                reportName = "大屏报告-" + schedule.getName();
            } else {
                throw exception(REPORT_SCREENSHOT_FAILED);
            }
        } catch (Exception e) {
            log.error("[sendNow][定时报告({}) 截图生成失败]", id, e);
            throw exception(REPORT_SCREENSHOT_FAILED);
        }

        // 2. 通过渠道发送
        try {
            String channel = schedule.getChannel();
            ReportSenderFactory.ReportSender sender = reportSenderFactory.getSender(channel);
            sender.send(channel, schedule.getChannelConfig(), screenshot, format, reportName);

            // 3. 更新最后发送时间
            schedule.setLastSendTime(LocalDateTime.now());
            reportScheduleMapper.updateById(schedule);

            log.info("[sendNow][定时报告({}) 发送成功, channel={}]", id, channel);
        } catch (Exception e) {
            log.error("[sendNow][定时报告({}) 发送失败]", id, e);
            throw exception(REPORT_SEND_FAILED);
        }
    }

    // ========== 校验方法 ==========

    private ReportScheduleDO validateReportScheduleExists(Long id) {
        ReportScheduleDO schedule = reportScheduleMapper.selectById(id);
        if (schedule == null) {
            throw exception(REPORT_SCHEDULE_NOT_EXISTS);
        }
        return schedule;
    }

}
