package cn.iocoder.yudao.module.bpm.service.message;

import cn.iocoder.yudao.framework.web.config.WebProperties;
import cn.iocoder.yudao.module.bpm.convert.message.BpmMessageConvert;
import cn.iocoder.yudao.module.bpm.enums.message.BpmMessageEnum;
import cn.iocoder.yudao.module.bpm.service.message.dto.BpmMessageSendWhenProcessInstanceApproveReqDTO;
import cn.iocoder.yudao.module.bpm.service.message.dto.BpmMessageSendWhenProcessInstanceCreatedReqDTO;
import cn.iocoder.yudao.module.bpm.service.message.dto.BpmMessageSendWhenProcessInstanceRejectReqDTO;
import cn.iocoder.yudao.module.bpm.service.message.dto.BpmMessageSendWhenTaskCreatedReqDTO;
import cn.iocoder.yudao.module.bpm.service.message.dto.BpmMessageSendWhenTaskTimeoutReqDTO;
import cn.iocoder.yudao.module.system.api.notify.NotifyMessageSendApi;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.push.AppPushApi;
import cn.iocoder.yudao.module.system.api.push.NotifyTemplatePushCategoryResolver;
import cn.iocoder.yudao.module.system.api.push.PushCategoryConstants;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.api.sms.SmsSendApi;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.Map;

/**
 * BPM 消息 Service 实现类
 * <p>
 * 同时发送短信（如已配置）和站内信；站内信携带 processInstanceId、taskId 供 Web/App 通知中心「去审批」跳转。
 * </p>
 */
@Service
@Validated
@Slf4j
public class BpmMessageServiceImpl implements BpmMessageService {

    @Resource
    private SmsSendApi smsSendApi;

    @Resource
    private NotifyMessageSendApi notifyMessageSendApi;

    @Resource
    private AppPushApi appPushApi;

    @Resource
    private WebProperties webProperties;

    @Override
    public void sendMessageWhenProcessInstanceCreated(BpmMessageSendWhenProcessInstanceCreatedReqDTO reqDTO) {
        Map<String, Object> templateParams = buildApproveParams(reqDTO.getProcessInstanceId(), reqDTO.getProcessInstanceName(), null);
        sendNotify(reqDTO.getStartUserId(), BpmMessageEnum.PROCESS_INSTANCE_CREATED.getSmsTemplateCode(), templateParams);
    }

    @Override
    public void sendMessageWhenProcessInstanceApprove(BpmMessageSendWhenProcessInstanceApproveReqDTO reqDTO) {
        Map<String, Object> templateParams = buildApproveParams(reqDTO.getProcessInstanceId(), reqDTO.getProcessInstanceName(), null);
        sendSms(reqDTO.getStartUserId(), BpmMessageEnum.PROCESS_INSTANCE_APPROVE.getSmsTemplateCode(), templateParams);
        sendNotify(reqDTO.getStartUserId(), BpmMessageEnum.PROCESS_INSTANCE_APPROVE.getSmsTemplateCode(), templateParams);
    }

    @Override
    public void sendMessageWhenProcessInstanceReject(BpmMessageSendWhenProcessInstanceRejectReqDTO reqDTO) {
        Map<String, Object> templateParams = buildApproveParams(reqDTO.getProcessInstanceId(), reqDTO.getProcessInstanceName(), null);
        templateParams.put("reason", reqDTO.getReason());
        sendSms(reqDTO.getStartUserId(), BpmMessageEnum.PROCESS_INSTANCE_REJECT.getSmsTemplateCode(), templateParams);
        sendNotify(reqDTO.getStartUserId(), BpmMessageEnum.PROCESS_INSTANCE_REJECT.getSmsTemplateCode(), templateParams);
    }

    @Override
    public void sendMessageWhenTaskAssigned(BpmMessageSendWhenTaskCreatedReqDTO reqDTO) {
        Map<String, Object> templateParams = buildTaskParams(reqDTO.getProcessInstanceId(), reqDTO.getProcessInstanceName(),
                reqDTO.getTaskId(), reqDTO.getTaskName(), reqDTO.getStartUserNickname());
        sendSms(reqDTO.getAssigneeUserId(), BpmMessageEnum.TASK_ASSIGNED.getSmsTemplateCode(), templateParams);
        sendNotify(reqDTO.getAssigneeUserId(), BpmMessageEnum.TASK_ASSIGNED.getSmsTemplateCode(), templateParams);
    }

    @Override
    public void sendMessageWhenTaskTimeout(BpmMessageSendWhenTaskTimeoutReqDTO reqDTO) {
        Map<String, Object> templateParams = buildTaskParams(reqDTO.getProcessInstanceId(), reqDTO.getProcessInstanceName(),
                reqDTO.getTaskId(), reqDTO.getTaskName(), null);
        sendSms(reqDTO.getAssigneeUserId(), BpmMessageEnum.TASK_TIMEOUT.getSmsTemplateCode(), templateParams);
        sendNotify(reqDTO.getAssigneeUserId(), BpmMessageEnum.TASK_TIMEOUT.getSmsTemplateCode(), templateParams);
    }

    private Map<String, Object> buildApproveParams(String processInstanceId, String processInstanceName, String taskId) {
        Map<String, Object> map = new HashMap<>();
        map.put("processInstanceId", processInstanceId);
        map.put("processInstanceName", processInstanceName);
        map.put("detailUrl", getProcessInstanceDetailUrl(processInstanceId));
        if (taskId != null) {
            map.put("taskId", taskId);
        }
        return map;
    }

    private Map<String, Object> buildTaskParams(String processInstanceId, String processInstanceName,
                                                String taskId, String taskName, String startUserNickname) {
        Map<String, Object> map = buildApproveParams(processInstanceId, processInstanceName, taskId);
        map.put("taskName", taskName);
        if (startUserNickname != null) {
            map.put("startUserNickname", startUserNickname);
        }
        return map;
    }

    private void sendSms(Long userId, String templateCode, Map<String, Object> templateParams) {
        try {
            smsSendApi.sendSingleSmsToAdmin(BpmMessageConvert.INSTANCE.convert(userId, templateCode, templateParams)).checkError();
        } catch (Exception e) {
            log.warn("[sendSms][userId={} templateCode={}] 发送短信失败", userId, templateCode, e);
        }
    }

    private void sendNotify(Long userId, String templateCode, Map<String, Object> templateParams) {
        try {
            NotifySendSingleToUserReqDTO req = new NotifySendSingleToUserReqDTO();
            req.setUserId(userId);
            req.setTemplateCode(templateCode);
            req.setTemplateParams(templateParams);
            notifyMessageSendApi.sendSingleMessageToAdmin(req).checkError();
            sendAppPush(userId, templateCode, templateParams);
        } catch (Exception e) {
            log.warn("[sendNotify][userId={} templateCode={}] 发送站内信失败（请检查是否已执行 bpm_notify_template.sql）", userId, templateCode, e);
        }
    }

    private void sendAppPush(Long userId, String templateCode, Map<String, Object> templateParams) {
        try {
            String title = "审批通知";
            String body = String.valueOf(templateParams.get("processInstanceName"));
            if (body == null || "null".equals(body)) {
                body = "您有一条审批相关通知";
            }
            Map<String, String> data = new HashMap<>();
            Object pid = templateParams.get("processInstanceId");
            if (pid != null) {
                data.put("processInstanceId", pid.toString());
            }
            Object tid = templateParams.get("taskId");
            if (tid != null) {
                data.put("taskId", tid.toString());
            }
            AppPushSendReqDTO pushReq = new AppPushSendReqDTO();
            pushReq.setUserId(userId);
            pushReq.setTitle(title);
            pushReq.setBody(body);
            pushReq.setData(data);
            String category = NotifyTemplatePushCategoryResolver.getCategoryByTemplateCode(templateCode);
            pushReq.setCategory(category != null ? category : PushCategoryConstants.APPROVAL);
            appPushApi.sendPushToAdmin(pushReq).checkError();
        } catch (Exception e) {
            log.debug("[sendAppPush][userId={}] App 推送跳过或失败", userId, e);
        }
    }

    private String getProcessInstanceDetailUrl(String processInstanceId) {
        return webProperties.getAdminUi().getUrl() + "/bpm/process-instance/detail?id=" + processInstanceId;
    }

}
