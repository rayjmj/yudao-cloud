package cn.iocoder.yudao.module.bpm.service.report;

import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCommentCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportCommentDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 汇报评论 Service 接口
 */
public interface BpmReportCommentService {

    /**
     * 创建评论
     *
     * @param userId     评论人
     * @param createReqVO 请求
     * @return 评论编号
     */
    Long createComment(Long userId, @Valid BpmReportCommentCreateReqVO createReqVO);

    /**
     * 删除评论
     */
    void deleteComment(Long userId, Long id);

    /**
     * 获取某个汇报的评论列表
     */
    List<BpmReportCommentDO> getCommentListByReportId(Long reportId);

}
