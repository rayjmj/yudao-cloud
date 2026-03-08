package cn.iocoder.yudao.module.system.api.notify;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendSingleToUserReqDTO;
import cn.iocoder.yudao.module.system.api.notify.dto.NotifySendToAllAdminsReqDTO;
import cn.iocoder.yudao.module.system.service.notify.NotifySendService;
import cn.iocoder.yudao.module.system.service.push.PushTokenService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController // 提供 RESTful API 接口，给 Feign 调用
@Validated
public class NotifyMessageSendApiImpl implements NotifyMessageSendApi {

    @Resource
    private NotifySendService notifySendService;

    @Resource
    private PushTokenService pushTokenService;

    @Override
    public CommonResult<Long> sendSingleMessageToAdmin(NotifySendSingleToUserReqDTO reqDTO) {
        return success(notifySendService.sendSingleNotifyToAdmin(reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams()));
    }

    @Override
    public CommonResult<Long> sendSingleMessageToMember(NotifySendSingleToUserReqDTO reqDTO) {
        return success(notifySendService.sendSingleNotifyToMember(reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams()));
    }

    @Override
    public CommonResult<Integer> sendToAllAdmins(NotifySendToAllAdminsReqDTO reqDTO) {
        List<Long> userIds = pushTokenService.getDistinctUserIdsByUserType(UserTypeEnum.ADMIN.getValue());
        if (userIds == null || userIds.isEmpty()) {
            return success(0);
        }
        Map<String, Object> params = reqDTO.getTemplateParams() != null ? reqDTO.getTemplateParams() : Collections.emptyMap();
        int sent = 0;
        for (Long userId : userIds) {
            try {
                Long id = notifySendService.sendSingleNotifyToAdmin(userId, reqDTO.getTemplateCode(), params);
                if (id != null) {
                    sent++;
                }
            } catch (Exception e) {
                // 单用户失败不中断，继续下发
            }
        }
        return success(sent);
    }

}
