package cn.iocoder.yudao.module.system.framework.livekit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * LiveKit 配置属性
 *
 * <p>说明：
 * <ul>
 *   <li>仅在 {@code yudao.livekit.enabled = true} 时生效；</li>
 *   <li>启用时需同时配置 serverUrl、apiKey、apiSecret，且与 LiveKit Server {@code LIVEKIT_KEYS} 一致；</li>
 *   <li>serverUrl 建议使用 ws(s) 协议，勿以 / 结尾，例如 {@code ws://localhost:7880}。</li>
 * </ul>
 * </p>
 *
 * @author yudao
 */
@ConfigurationProperties(prefix = "yudao.livekit")
@Validated
@Data
public class LiveKitProperties {

    /**
     * 是否启用 LiveKit 集成
     */
    private Boolean enabled = false;

    /**
     * LiveKit Server 信令地址，例如 ws://localhost:7880（勿以 / 结尾）
     */
    private String serverUrl = "";

    /**
     * LiveKit API Key（与 LIVEKIT_KEYS 中的 key 一致）
     */
    private String apiKey = "";

    /**
     * LiveKit API Secret（与 LIVEKIT_KEYS 中的 secret 一致）
     */
    private String apiSecret = "";

    /**
     * 录制存储配置（可选）。配置后录制文件保存到 OSS meeting-recordings/ 路径，不显示在企业云盘
     */
    private Recording recording = new Recording();

    @Data
    public static class Recording {
        /** 是否启用 S3/OSS 输出（不启用则 Egress 使用默认本地输出） */
        private Boolean s3Enabled = false;
        private String accessKey = "";
        private String secret = "";
        private String region = "";
        private String endpoint = "";
        private String bucket = "";
        /** 路径前缀，如 meeting-recordings，最终路径为 {prefix}/{tenantId}/{meetingId}/{egressId}.mp4 */
        private String pathPrefix = "meeting-recordings";
    }
}

