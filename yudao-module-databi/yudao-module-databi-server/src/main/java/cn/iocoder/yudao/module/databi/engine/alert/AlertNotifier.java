package cn.iocoder.yudao.module.databi.engine.alert;

import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.databi.engine.report.ReportSenderFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DataBI 告警通知发送器
 * <p>
 * 当告警检查触发时，通过配置的渠道发送告警通知。
 * 复用 {@link ReportSenderFactory} 的多渠道能力，并额外支持 Webhook (HTTP POST)。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class AlertNotifier {

    private final ReportSenderFactory reportSenderFactory;
    private final RestTemplate restTemplate;

    public AlertNotifier(ReportSenderFactory reportSenderFactory) {
        this.reportSenderFactory = reportSenderFactory;
        this.restTemplate = new RestTemplate();
    }

    /**
     * 发送告警通知
     *
     * @param rule   告警规则
     * @param result 检查结果
     */
    public void notify(AlertRuleDO rule, AlertCheckEngine.AlertCheckResult result) {
        String channel = rule.getNotifyChannel();
        if (channel == null || channel.isBlank()) {
            log.warn("[DataBI] 告警规则未配置通知渠道: ruleId={}", rule.getId());
            return;
        }

        try {
            if ("webhook".equals(channel)) {
                sendWebhook(rule, result);
            } else if (reportSenderFactory.supports(channel)) {
                sendViaReportChannel(channel, rule, result);
            } else {
                log.warn("[DataBI] 不支持的告警通知渠道: channel={}, ruleId={}", channel, rule.getId());
            }
        } catch (Exception e) {
            log.error("[DataBI] 告警通知发送失败: ruleId={}, channel={}, error={}",
                    rule.getId(), channel, e.getMessage(), e);
        }
    }

    /**
     * 通过 Webhook (HTTP POST) 发送告警通知
     */
    @SuppressWarnings("unchecked")
    private void sendWebhook(AlertRuleDO rule, AlertCheckEngine.AlertCheckResult result) {
        Map<String, Object> notifyConfig = rule.getNotifyConfig();
        if (notifyConfig == null) {
            log.warn("[DataBI] Webhook 告警未配置 notifyConfig: ruleId={}", rule.getId());
            return;
        }

        String webhookUrl = (String) notifyConfig.get("webhookUrl");
        if (webhookUrl == null || webhookUrl.isBlank()) {
            log.warn("[DataBI] Webhook 告警未配置 webhookUrl: ruleId={}", rule.getId());
            return;
        }

        // 构建 JSON 请求体
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("alertName", rule.getName());
        payload.put("triggered", result.isTriggered());
        payload.put("currentValue", result.getCurrentValue());
        payload.put("threshold", result.getThreshold());
        payload.put("conditionOp", rule.getConditionOp());
        payload.put("aggregation", rule.getAggregation());
        payload.put("datasetId", rule.getDatasetId());
        payload.put("triggerTime", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // 自定义请求头
        Map<String, String> headers = (Map<String, String>) notifyConfig.get("headers");

        try {
            restTemplate.postForEntity(webhookUrl, payload, String.class);
            log.info("[DataBI] Webhook 告警通知已发送: ruleId={}, url={}", rule.getId(), webhookUrl);
        } catch (Exception e) {
            log.error("[DataBI] Webhook 告警通知发送失败: ruleId={}, url={}, error={}",
                    rule.getId(), webhookUrl, e.getMessage());
            throw e;
        }
    }

    /**
     * 通过报表发送渠道发送告警通知
     */
    @SuppressWarnings("unchecked")
    private void sendViaReportChannel(String channel, AlertRuleDO rule,
                                       AlertCheckEngine.AlertCheckResult result) {
        // 构建告警文本内容
        String alertContent = buildAlertContent(rule, result);
        byte[] contentBytes = alertContent.getBytes(StandardCharsets.UTF_8);

        Map<String, Object> channelConfig = rule.getNotifyConfig();
        String reportName = "告警通知: " + rule.getName();

        ReportSenderFactory.ReportSender sender = reportSenderFactory.getSender(channel);
        sender.send(channel, channelConfig, contentBytes, "text", reportName);

        log.info("[DataBI] 告警通知已通过 {} 渠道发送: ruleId={}", channel, rule.getId());
    }

    /**
     * 构建告警通知内容文本
     */
    private String buildAlertContent(AlertRuleDO rule, AlertCheckEngine.AlertCheckResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("【DataBI 告警通知】\n");
        sb.append("规则名称: ").append(rule.getName()).append("\n");
        sb.append("当前值: ").append(result.getCurrentValue()).append("\n");
        sb.append("阈值: ").append(result.getThreshold()).append("\n");
        sb.append("条件: ").append(formatConditionOp(rule.getConditionOp())).append("\n");
        sb.append("聚合方式: ").append(rule.getAggregation()).append("\n");
        sb.append("触发时间: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return sb.toString();
    }

    /**
     * 格式化条件运算符为可读文本
     */
    private String formatConditionOp(String op) {
        if (op == null) {
            return "未知";
        }
        return switch (op) {
            case "gt" -> "大于 (>)";
            case "gte" -> "大于等于 (>=)";
            case "lt" -> "小于 (<)";
            case "lte" -> "小于等于 (<=)";
            case "eq" -> "等于 (=)";
            case "ne" -> "不等于 (!=)";
            default -> op;
        };
    }

}
