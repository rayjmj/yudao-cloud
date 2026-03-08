package cn.iocoder.yudao.module.bpm.service.report;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportCreateReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportPageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportReceiverDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportMapper;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportReceiverMapper;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import cn.hutool.core.util.StrUtil;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.*;

/**
 * 汇报记录 Service 实现类
 */
@Service
@Validated
@Slf4j
public class BpmReportServiceImpl implements BpmReportService {

    @Resource
    private BpmReportMapper reportMapper;

    @Resource
    private BpmReportReceiverMapper reportReceiverMapper;

    @Resource
    private BpmReportTemplateService reportTemplateService;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Resource
    private AdminUserApi adminUserApi;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrUpdateReport(Long userId, BpmReportCreateReqVO createReqVO) {
        // 校验模板存在
        BpmReportTemplateDO template = reportTemplateService.getTemplate(createReqVO.getTemplateId());
        if (template == null) {
            throw exception(REPORT_TEMPLATE_NOT_EXISTS);
        }

        BpmReportDO report;
        if (createReqVO.getId() != null) {
            // 更新草稿
            report = reportMapper.selectById(createReqVO.getId());
            if (report == null) {
                throw exception(REPORT_NOT_EXISTS);
            }
            if (report.getStatus() != 0) { // 只有草稿可以更新
                throw exception(REPORT_NOT_DRAFT);
            }
            report.setTitle(createReqVO.getTitle());
            report.setContent(createReqVO.getContent());
            report.setReportDate(createReqVO.getReportDate());
            report.setStatus(createReqVO.getStatus());
            reportMapper.updateById(report);
        } else {
            // 新建
            report = BeanUtils.toBean(createReqVO, BpmReportDO.class);
            report.setUserId(userId);
            if (report.getTitle() == null || report.getTitle().isEmpty()) {
                report.setTitle(createReqVO.getReportDate() + " " + template.getName());
            }
            report.setReadCount(0);
            report.setCommentCount(0);
            reportMapper.insert(report);
        }

        // 处理接收人
        if (CollUtil.isNotEmpty(createReqVO.getReceiverIds())) {
            // 删除旧接收人
            reportReceiverMapper.deleteByReportId(report.getId());
            // 插入新接收人
            List<BpmReportReceiverDO> receivers = createReqVO.getReceiverIds().stream()
                    .map(receiverUserId -> BpmReportReceiverDO.builder()
                            .reportId(report.getId())
                            .userId(receiverUserId)
                            .readStatus(0)
                            .build())
                    .collect(Collectors.toList());
            reportReceiverMapper.insertBatch(receivers);
        }

        // 已提交时，向接收人发送站内信 + App 推送（report_received），去重且排除提交人
        if (report.getStatus() != null && report.getStatus() == 1 && CollUtil.isNotEmpty(createReqVO.getReceiverIds())) {
            String reportTitle = report.getTitle() != null ? report.getTitle() : "汇报";
            String senderName = "同事";
            try {
                AdminUserRespDTO sender = adminUserApi.getUser(userId).getCheckedData();
                if (sender != null && StrUtil.isNotBlank(sender.getNickname())) {
                    senderName = sender.getNickname();
                }
            } catch (Exception e) {
                log.debug("[BpmReportServiceImpl] 获取发起人昵称失败 userId={}", userId, e);
            }
            Map<String, Object> notifyParams = new HashMap<>();
            notifyParams.put("reportId", report.getId());
            notifyParams.put("reportTitle", reportTitle);
            notifyParams.put("senderName", senderName);
            Map<String, String> pushData = new HashMap<>();
            pushData.put("reportId", String.valueOf(report.getId()));
            String title = "收到汇报";
            String body = reportTitle;
            Set<Long> distinctReceivers = new java.util.HashSet<>(createReqVO.getReceiverIds());
            for (Long receiverId : distinctReceivers) {
                if (receiverId.equals(userId)) continue; // 不推送给提交人自己
                try {
                    NotifySendSingleToUserReqDTO notifyReq = new NotifySendSingleToUserReqDTO();
                    notifyReq.setUserId(receiverId);
                    notifyReq.setTemplateCode("report_received");
                    notifyReq.setTemplateParams(notifyParams);
                    notifyMessageSendApi.sendSingleMessageToAdmin(notifyReq).checkError();
                } catch (Exception e) {
                    log.warn("[BpmReportServiceImpl] 汇报站内信失败 reportId={} receiverId={}", report.getId(), receiverId, e);
                }
                try {
                    AppPushSendReqDTO req = new AppPushSendReqDTO();
                    req.setUserId(receiverId);
                    req.setTitle(title);
                    req.setBody(body);
                    req.setData(pushData);
                    req.setCategory(PushCategoryConstants.REPORT_RECEIVED);
                    appPushApi.sendPushToAdmin(req);
                } catch (Exception e) {
                    log.warn("[BpmReportServiceImpl] 汇报推送失败 reportId={} receiverId={}", report.getId(), receiverId, e);
                }
            }
        }

        return report.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReport(Long userId, Long id) {
        BpmReportDO report = reportMapper.selectById(id);
        if (report == null) {
            throw exception(REPORT_NOT_EXISTS);
        }
        // 只能删除自己的草稿
        if (report.getStatus() != 0) {
            throw exception(REPORT_NOT_DRAFT);
        }
        reportMapper.deleteById(id);
        reportReceiverMapper.deleteByReportId(id);
    }

    @Override
    public BpmReportDO getReport(Long id) {
        return reportMapper.selectById(id);
    }

    @Override
    public List<BpmReportReceiverDO> getReportReceivers(Long reportId) {
        return reportReceiverMapper.selectListByReportId(reportId);
    }

    @Override
    public PageResult<BpmReportDO> getMyReportPage(Long userId, BpmReportPageReqVO pageReqVO) {
        return reportMapper.selectPageByUserId(userId, pageReqVO);
    }

    @Override
    public PageResult<BpmReportDO> getReceivedReportPage(Long userId, BpmReportPageReqVO pageReqVO) {
        // 先查出该用户收到的所有汇报 ID
        List<BpmReportReceiverDO> receivers = reportReceiverMapper.selectListByUserId(userId);
        if (CollUtil.isEmpty(receivers)) {
            return PageResult.empty();
        }
        Set<Long> reportIds = receivers.stream()
                .map(BpmReportReceiverDO::getReportId)
                .collect(Collectors.toSet());
        // 再分页查询这些汇报
        return reportMapper.selectPage(pageReqVO, new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<BpmReportDO>()
                .in(BpmReportDO::getId, reportIds)
                .eq(BpmReportDO::getStatus, 1) // 只查已提交的
                .eqIfPresent(BpmReportDO::getTemplateId, pageReqVO.getTemplateId())
                .orderByDesc(BpmReportDO::getId));
    }

    @Override
    public PageResult<BpmReportDO> getReportPage(BpmReportPageReqVO pageReqVO) {
        return reportMapper.selectPage(pageReqVO);
    }

    @Override
    public void readReport(Long userId, Long reportId) {
        BpmReportReceiverDO receiver = reportReceiverMapper.selectByReportIdAndUserId(reportId, userId);
        if (receiver == null || receiver.getReadStatus() == 1) {
            return; // 非接收人或已读，忽略
        }
        receiver.setReadStatus(1);
        receiver.setReadTime(LocalDateTime.now());
        reportReceiverMapper.updateById(receiver);

        // 更新汇报的已读计数（冗余字段）
        BpmReportDO report = reportMapper.selectById(reportId);
        if (report != null) {
            report.setReadCount(report.getReadCount() + 1);
            reportMapper.updateById(report);
        }
    }

}
