package cn.iocoder.yudao.module.databi.engine.watermark;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DataBI 水印配置生成器
 * <p>
 * 生成水印渲染配置供前端使用。
 * 内容默认为 "用户名 + 时间戳"，如果未指定则使用占位符。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class WatermarkGenerator {

    private static final int DEFAULT_FONT_SIZE = 14;
    private static final String DEFAULT_COLOR = "rgba(0, 0, 0, 0.08)";
    private static final double DEFAULT_OPACITY = 0.08;
    private static final int DEFAULT_ROTATE = -20;

    /**
     * 生成水印配置
     *
     * @param content 水印内容文本，为 null 时使用默认格式（当前时间）
     * @param enabled 是否启用水印
     * @return 水印配置 Map，包含: enabled, content, fontSize, color, opacity, rotate
     */
    public Map<String, Object> generateWatermark(String content, boolean enabled) {
        Map<String, Object> watermark = new LinkedHashMap<>();
        watermark.put("enabled", enabled);

        if (content == null || content.isBlank()) {
            // 默认水印内容：当前时间（用户名需在业务层填充）
            content = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }
        watermark.put("content", content);
        watermark.put("fontSize", DEFAULT_FONT_SIZE);
        watermark.put("color", DEFAULT_COLOR);
        watermark.put("opacity", DEFAULT_OPACITY);
        watermark.put("rotate", DEFAULT_ROTATE);

        return watermark;
    }

    /**
     * 生成包含用户名的水印配置
     *
     * @param username 用户名
     * @param enabled  是否启用水印
     * @return 水印配置 Map
     */
    public Map<String, Object> generateWatermark(String username, String customContent, boolean enabled) {
        String content;
        if (customContent != null && !customContent.isBlank()) {
            content = customContent;
        } else if (username != null && !username.isBlank()) {
            content = username + " " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        } else {
            content = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        }

        return generateWatermark(content, enabled);
    }

}
