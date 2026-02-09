package cn.iocoder.yudao.module.bpm.service.report;

import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCommentCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportCommentDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportCommentMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.*;

/**
 * 汇报评论 Service 实现类
 */
@Service
@Validated
public class BpmReportCommentServiceImpl implements BpmReportCommentService {

    @Resource
    private BpmReportCommentMapper reportCommentMapper;

    @Resource
    private BpmReportMapper reportMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(Long userId, BpmReportCommentCreateReqVO createReqVO) {
        // 校验汇报存在
        BpmReportDO report = reportMapper.selectById(createReqVO.getReportId());
        if (report == null) {
            throw exception(REPORT_NOT_EXISTS);
        }

        // 创建评论
        BpmReportCommentDO comment = BpmReportCommentDO.builder()
                .reportId(createReqVO.getReportId())
                .userId(userId)
                .content(createReqVO.getContent())
                .parentId(createReqVO.getParentId() != null ? createReqVO.getParentId() : 0L)
                .build();
        reportCommentMapper.insert(comment);

        // 更新汇报评论数（冗余字段）
        report.setCommentCount(report.getCommentCount() + 1);
        reportMapper.updateById(report);

        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long id) {
        BpmReportCommentDO comment = reportCommentMapper.selectById(id);
        if (comment == null) {
            throw exception(REPORT_COMMENT_NOT_EXISTS);
        }
        // 只能删除自己的评论
        if (!comment.getUserId().equals(userId)) {
            throw exception(REPORT_COMMENT_NOT_EXISTS);
        }
        reportCommentMapper.deleteById(id);

        // 更新汇报评论数
        BpmReportDO report = reportMapper.selectById(comment.getReportId());
        if (report != null && report.getCommentCount() > 0) {
            report.setCommentCount(report.getCommentCount() - 1);
            reportMapper.updateById(report);
        }
    }

    @Override
    public List<BpmReportCommentDO> getCommentListByReportId(Long reportId) {
        return reportCommentMapper.selectListByReportId(reportId);
    }

}
