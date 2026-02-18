package cn.iocoder.yudao.module.system.framework.speech.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 讯飞语音识别配置
 *
 * @author yudao
 */
@ConfigurationProperties(prefix = "yudao.xfyun")
@Data
public class XfyunProperties {

    /**
     * 是否启用讯飞语音识别
     */
    private Boolean enabled = false;
    /**
     * 讯飞开放平台 APPID
     */
    private String appId = "";
    /**
     * 讯飞 API Key（语音听写流式版）
     */
    private String apiKey = "";
    /**
     * 讯飞 API Secret
     */
    private String apiSecret = "";
}
