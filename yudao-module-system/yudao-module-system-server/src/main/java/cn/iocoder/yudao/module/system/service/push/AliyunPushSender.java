package cn.iocoder.yudao.module.system.service.push;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.system.framework.push.config.PushAliyunProperties;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.push.model.v20160801.PushRequest;
import com.aliyuncs.push.model.v20160801.PushResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 阿里云移动推送发送器（Android 端）
 * <p>
 * 按设备推送：Target=DEVICE，TargetValue=DeviceId，DeviceType=ANDROID，PushType=NOTICE。
 * 扩展数据通过 AndroidExtParameters 传递（如 processInstanceId、taskId）。
 * </p>
 *
 * @author Itabashi
 */
@Component
@Slf4j
public class AliyunPushSender {

    @Resource
    private PushAliyunProperties pushAliyunProperties;

    /**
     * 发送推送到指定设备（Android）
     *
     * @param deviceId 阿里云设备 ID（即 App 上报的 token）
     * @param title    标题
     * @param body     内容
     * @param data     扩展数据（如 processInstanceId、taskId，供 App 点击跳转）
     * @return 是否发送成功
     */
    public boolean send(String deviceId, String title, String body, Map<String, String> data) {
        if (deviceId == null || deviceId.isBlank()) {
            return false;
        }
        if (!Boolean.TRUE.equals(pushAliyunProperties.getEnabled())
                || pushAliyunProperties.getAppKey() == null
                || pushAliyunProperties.getAppKey() <= 0
                || pushAliyunProperties.getAccessKeyId() == null
                || pushAliyunProperties.getAccessKeyId().isBlank()) {
            log.debug("[AliyunPushSender] 阿里云推送未配置或未启用，跳过");
            return false;
        }
        try {
            DefaultProfile profile = DefaultProfile.getProfile(
                    pushAliyunProperties.getRegionId(),
                    pushAliyunProperties.getAccessKeyId(),
                    pushAliyunProperties.getAccessKeySecret());
            DefaultAcsClient client = new DefaultAcsClient(profile);

            PushRequest request = new PushRequest();
            request.setAppKey(pushAliyunProperties.getAppKey());
            request.setTarget("DEVICE");
            request.setTargetValue(deviceId.trim());
            request.setDeviceType("ANDROID");
            request.setPushType("NOTICE");
            request.setTitle(title != null ? title : "");
            request.setBody(body != null ? body : "");
            if (data != null && !data.isEmpty()) {
                request.setAndroidExtParameters(JsonUtils.toJsonString(data));
            }

            PushResponse response = client.getAcsResponse(request);
            if (response != null && response.getRequestId() != null) {
                log.debug("[AliyunPushSender] 阿里云推送已发送 requestId={}", response.getRequestId());
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("[AliyunPushSender] 发送阿里云推送失败 deviceId={}", deviceId, e);
            return false;
        }
    }
}
