package cn.iocoder.yudao.module.bpm.service.report;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCreateReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportPageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportReceiverDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 汇报记录 Service 接口
 */
public interface BpmReportService {

    /**
     * 创建/更新汇报
     *
     * @param userId     提交人 ID
     * @param createReqVO 请求 VO
     * @return 汇报编号
     */
    Long createOrUpdateReport(Long userId, @Valid BpmReportCreateReqVO createReqVO);

    /**
     * 删除汇报（仅草稿可删）
     */
    void deleteReport(Long userId, Long id);

    /**
     * 获得汇报详情
     */
    BpmReportDO getReport(Long id);

    /**
     * 获得汇报的接收人列表
     */
    List<BpmReportReceiverDO> getReportReceivers(Long reportId);

    /**
     * 我提交的汇报分页
     */
    PageResult<BpmReportDO> getMyReportPage(Long userId, BpmReportPageReqVO pageReqVO);

    /**
     * 我收到的汇报分页
     */
    PageResult<BpmReportDO> getReceivedReportPage(Long userId, BpmReportPageReqVO pageReqVO);

    /**
     * 所有汇报分页（管理端）
     */
    PageResult<BpmReportDO> getReportPage(BpmReportPageReqVO pageReqVO);

    /**
     * 标记汇报已读
     */
    void readReport(Long userId, Long reportId);

}
