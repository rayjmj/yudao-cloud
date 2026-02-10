package cn.iocoder.yudao.module.system.api.push;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.push.PushTokenDO;
import cn.iocoder.yudao.module.system.service.push.AliyunPushSender;
import cn.iocoder.yudao.module.system.service.push.ExpoPushSender;
import cn.iocoder.yudao.module.system.service.push.PushTokenService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * App 推送 API 实现类（供 BPM 等模块调用，发送审批等推送）
 *
 * @author Itabashi
 */
@RestController
@Validated
@Slf4j
public class AppPushApiImpl implements AppPushApi {

    @Resource
    private PushTokenService pushTokenService;

    @Resource
    private ExpoPushSender expoPushSender;

    @Resource
    private AliyunPushSender aliyunPushSender;

    @Override
    @PostMapping(AppPushApi.PREFIX + "/send-to-admin")
    public CommonResult<Boolean> sendPushToAdmin(@RequestBody AppPushSendReqDTO reqDTO) {
        List<PushTokenDO> tokens = pushTokenService.getTokensByUser(reqDTO.getUserId(), UserTypeEnum.ADMIN.getValue());
        if (tokens == null || tokens.isEmpty()) {
            return success(true); // 未绑定 Token 视为跳过，不报错
        }
        Map<String, String> data = reqDTO.getData() != null ? reqDTO.getData() : Collections.emptyMap();
        boolean anyOk = false;
        for (PushTokenDO row : tokens) {
            String platform = row.getPlatform();
            String token = row.getToken();
            if (token == null || token.isBlank()) continue;
            if ("ios".equalsIgnoreCase(platform)) {
                anyOk |= expoPushSender.send(token, reqDTO.getTitle(), reqDTO.getBody(), data);
            } else if ("android".equalsIgnoreCase(platform)) {
                anyOk |= aliyunPushSender.send(token, reqDTO.getTitle(), reqDTO.getBody(), data);
            }
        }
        return success(anyOk);
    }

}
