package cn.iocoder.yudao.module.system.api.push;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendToAllReqDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.push.PushTokenDO;
import cn.iocoder.yudao.module.system.service.push.AliyunPushSender;
import cn.iocoder.yudao.module.system.service.push.ExpoPushSender;
import cn.iocoder.yudao.module.system.service.push.HuaweiPushSender;
import cn.iocoder.yudao.module.system.service.push.PushTokenService;
import cn.iocoder.yudao.module.system.service.push.UserPushPreferencesService;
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

    @Resource
    private HuaweiPushSender huaweiPushSender;

    @Resource
    private UserPushPreferencesService userPushPreferencesService;

    @Override
    @PostMapping(AppPushApi.PREFIX + "/send-to-admin")
    public CommonResult<Boolean> sendPushToAdmin(@RequestBody AppPushSendReqDTO reqDTO) {
        String category = reqDTO.getCategory();
        if (category != null && !category.isBlank()) {
            if (!userPushPreferencesService.isCategoryEnabled(reqDTO.getUserId(), UserTypeEnum.ADMIN.getValue(), category)) {
                return success(true); // 用户已关闭该类别推送，跳过
            }
        }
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
            } else if ("harmony".equalsIgnoreCase(platform)) {
                anyOk |= huaweiPushSender.send(token, reqDTO.getTitle(), reqDTO.getBody(), data);
            }
        }
        return success(anyOk);
    }

    @Override
    @PostMapping(AppPushApi.PREFIX + "/send-to-all-admins")
    public CommonResult<Integer> sendPushToAllAdmins(@RequestBody AppPushSendToAllReqDTO reqDTO) {
        List<Long> userIds = pushTokenService.getDistinctUserIdsByUserType(UserTypeEnum.ADMIN.getValue());
        if (userIds == null || userIds.isEmpty()) {
            return success(0);
        }
        Map<String, String> data = reqDTO.getData() != null ? reqDTO.getData() : Collections.emptyMap();
        AppPushSendReqDTO perUser = new AppPushSendReqDTO();
        perUser.setTitle(reqDTO.getTitle());
        perUser.setBody(reqDTO.getBody());
        perUser.setData(data);
        perUser.setCategory(reqDTO.getCategory());
        int sent = 0;
        for (Long userId : userIds) {
            perUser.setUserId(userId);
            if (Boolean.TRUE.equals(sendPushToAdmin(perUser).getData())) {
                sent++;
            }
        }
        return success(sent);
    }

}
