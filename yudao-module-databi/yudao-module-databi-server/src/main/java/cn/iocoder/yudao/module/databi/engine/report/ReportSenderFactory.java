package cn.iocoder.yudao.module.databi.engine.report;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DataBI 报表发送器
 * <p>
 * 支持通过多种渠道（邮件、钉钉、企业微信、飞书）发送报表。
 * 使用工厂模式根据渠道名称选择具体的发送实现。
 * <p>
 * 各渠道发送器目前为占位实现，需根据实际部署环境补充 SDK/API 调用。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class ReportSenderFactory {

    private final Map<String, ReportSender> senders = new ConcurrentHashMap<>();

    public ReportSenderFactory() {
        // 注册内置发送器
        senders.put("email", new EmailReportSender());
        senders.put("dingtalk", new DingTalkReportSender());
        senders.put("wecom", new WeComReportSender());
        senders.put("feishu", new FeishuReportSender());
    }

    /**
     * 获取指定渠道的发送器
     *
     * @param channel 渠道名称
     * @return 发送器实例
     * @throws IllegalArgumentException 不支持的渠道
     */
    public ReportSender getSender(String channel) {
        ReportSender sender = senders.get(channel);
        if (sender == null) {
            throw new IllegalArgumentException("不支持的报表发送渠道: " + channel);
        }
        return sender;
    }

    /**
     * 注册自定义发送器
     *
     * @param channel 渠道名称
     * @param sender  发送器实例
     */
    public void register(String channel, ReportSender sender) {
        senders.put(channel, sender);
    }

    /**
     * 判断是否支持指定渠道
     */
    public boolean supports(String channel) {
        return channel != null && senders.containsKey(channel);
    }

    // ================ 报表发送器接口 ================

    /**
     * 报表发送器接口
     */
    public interface ReportSender {

        /**
         * 发送报表
         *
         * @param channel       渠道名称
         * @param channelConfig 渠道配置（如 webhook URL、邮箱地址等）
         * @param content       报表内容（截图字节数组）
         * @param format        内容格式: "pdf" 或 "png"
         * @param reportName    报表名称
         */
        void send(String channel, Map<String, Object> channelConfig, byte[] content,
                  String format, String reportName);
    }

    // ================ 邮件发送器 ================

    @Slf4j
    static class EmailReportSender implements ReportSender {

        @Override
        public void send(String channel, Map<String, Object> channelConfig, byte[] content,
                         String format, String reportName) {
            // TODO: 实际实现:
            // 1. 从 channelConfig 获取 recipients (收件人列表), smtpHost, smtpPort 等
            // 2. 使用 JavaMail 创建 MimeMessage
            // 3. 将 content 作为附件添加
            // 4. 发送邮件
            String recipients = channelConfig != null ? String.valueOf(channelConfig.get("recipients")) : "未配置";
            log.warn("[DataBI] 邮件报表发送为占位实现: reportName={}, format={}, recipients={}",
                    reportName, format, recipients);
        }
    }

    // ================ 钉钉发送器 ================

    @Slf4j
    static class DingTalkReportSender implements ReportSender {

        @Override
        public void send(String channel, Map<String, Object> channelConfig, byte[] content,
                         String format, String reportName) {
            // TODO: 实际实现:
            // 1. 从 channelConfig 获取 webhookUrl 和 secret
            // 2. 构建钉钉 Webhook 请求体（Markdown 消息 + 文件上传链接）
            // 3. 计算签名（如有 secret）
            // 4. POST 请求发送
            String webhookUrl = channelConfig != null ? String.valueOf(channelConfig.get("webhookUrl")) : "未配置";
            log.warn("[DataBI] 钉钉报表发送为占位实现: reportName={}, format={}, webhookUrl={}",
                    reportName, format, webhookUrl);
        }
    }

    // ================ 企业微信发送器 ================

    @Slf4j
    static class WeComReportSender implements ReportSender {

        @Override
        public void send(String channel, Map<String, Object> channelConfig, byte[] content,
                         String format, String reportName) {
            // TODO: 实际实现:
            // 1. 从 channelConfig 获取 webhookUrl
            // 2. 如果是图片格式，先上传到企微获取 media_id
            // 3. 构建企业微信 Webhook 请求体
            // 4. POST 请求发送
            String webhookUrl = channelConfig != null ? String.valueOf(channelConfig.get("webhookUrl")) : "未配置";
            log.warn("[DataBI] 企业微信报表发送为占位实现: reportName={}, format={}, webhookUrl={}",
                    reportName, format, webhookUrl);
        }
    }

    // ================ 飞书发送器 ================

    @Slf4j
    static class FeishuReportSender implements ReportSender {

        @Override
        public void send(String channel, Map<String, Object> channelConfig, byte[] content,
                         String format, String reportName) {
            // TODO: 实际实现:
            // 1. 从 channelConfig 获取 webhookUrl 和 secret
            // 2. 构建飞书 Webhook 请求体（富文本消息）
            // 3. 计算签名（如有 secret）
            // 4. POST 请求发送
            String webhookUrl = channelConfig != null ? String.valueOf(channelConfig.get("webhookUrl")) : "未配置";
            log.warn("[DataBI] 飞书报表发送为占位实现: reportName={}, format={}, webhookUrl={}",
                    reportName, format, webhookUrl);
        }
    }

}
