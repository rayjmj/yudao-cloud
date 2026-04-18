package cn.iocoder.yudao.module.databi.service.report;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.report.ReportScheduleDO;

import jakarta.validation.Valid;

/**
 * DataBI 定时报告 Service 接口
 *
 * @author DataBI
 */
public interface ReportScheduleService {

    /**
     * 创建定时报告
     *
     * @param schedule 定时报告信息
     * @return 编号
     */
    Long createReportSchedule(@Valid ReportScheduleDO schedule);

    /**
     * 更新定时报告
     *
     * @param schedule 更新信息
     */
    void updateReportSchedule(@Valid ReportScheduleDO schedule);

    /**
     * 删除定时报告
     *
     * @param id 编号
     */
    void deleteReportSchedule(Long id);

    /**
     * 获得定时报告分页
     *
     * @param pageParam 分页参数
     * @return 定时报告分页
     */
    PageResult<ReportScheduleDO> getReportSchedulePage(PageParam pageParam);

    /**
     * 立即发送报告
     *
     * @param id 定时报告编号
     */
    void sendNow(Long id);

}
