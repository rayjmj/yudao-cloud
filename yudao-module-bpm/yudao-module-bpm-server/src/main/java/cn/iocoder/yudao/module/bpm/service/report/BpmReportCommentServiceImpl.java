package cn.iocoder.yudao.module.bpm.service.report;

import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCommentCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportCommentDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportCommentMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportMapper;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.*;

/**
 * 汇报评论 Service 实现类
 */
@Service
@Validated
@Slf4j
public class BpmReportCommentServiceImpl implements BpmReportCommentService {

    @Resource
    private BpmReportCommentMapper reportCommentMapper;

    @Resource
    private BpmReportMapper reportMapper;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Resource
    private AdminUserApi adminUserApi;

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

        // 评论者不是汇报人时，向汇报人发送站内信 + App 推送（report_commented）
        Long reportOwnerId = report.getUserId();
        if (reportOwnerId != null && !reportOwnerId.equals(userId)) {
            String reportTitle = report.getTitle() != null ? report.getTitle() : "汇报";
            String commentUserName = "同事";
            try {
                AdminUserRespDTO commenter = adminUserApi.getUser(userId).getCheckedData();
                if (commenter != null && StrUtil.isNotBlank(commenter.getNickname())) {
                    commentUserName = commenter.getNickname();
                }
            } catch (Exception e) {
                log.debug("[BpmReportCommentServiceImpl] 获取评论人昵称失败 userId={}", userId, e);
            }
            try {
                Map<String, Object> notifyParams = new HashMap<>();
                notifyParams.put("reportId", report.getId());
                notifyParams.put("reportTitle", reportTitle);
                notifyParams.put("commentUserName", commentUserName);
                NotifySendSingleToUserReqDTO notifyReq = new NotifySendSingleToUserReqDTO();
                notifyReq.setUserId(reportOwnerId);
                notifyReq.setTemplateCode("report_commented");
                notifyReq.setTemplateParams(notifyParams);
                notifyMessageSendApi.sendSingleMessageToAdmin(notifyReq).checkError();
            } catch (Exception e) {
                log.warn("[BpmReportCommentServiceImpl] 汇报评论站内信失败 reportId={} ownerId={}", report.getId(), reportOwnerId, e);
            }
            try {
                Map<String, String> data = new HashMap<>();
                data.put("reportId", String.valueOf(report.getId()));
                AppPushSendReqDTO req = new AppPushSendReqDTO();
                req.setUserId(reportOwnerId);
                req.setTitle("汇报被评论");
                req.setBody("您的汇报「" + reportTitle + "」收到新评论");
                req.setData(data);
                req.setCategory(PushCategoryConstants.REPORT_COMMENTED);
                appPushApi.sendPushToAdmin(req);
            } catch (Exception e) {
                log.warn("[BpmReportCommentServiceImpl] 汇报评论推送失败 reportId={} ownerId={}", report.getId(), reportOwnerId, e);
            }
        }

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
