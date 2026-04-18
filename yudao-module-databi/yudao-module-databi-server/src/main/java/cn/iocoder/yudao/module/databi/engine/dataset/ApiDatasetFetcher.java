package cn.iocoder.yudao.module.databi.engine.dataset;

import com.jayway.jsonpath.JsonPath;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * DataBI API 数据集抓取器
 * <p>
 * 通过 HTTP 请求获取外部 API 数据，使用 JsonPath 提取数据部分，
 * 将结果转换为通用的 List<Map<String, Object>> 格式。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class ApiDatasetFetcher {

    private final RestTemplate restTemplate;

    public ApiDatasetFetcher() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * 从 API 端点获取数据
     *
     * @param url      API 地址
     * @param method   HTTP 方法: GET / POST
     * @param headers  请求头
     * @param body     请求体（POST 时使用）
     * @param dataPath JsonPath 表达式，用于从响应中提取数据数组（如 "$.data.list"）
     * @return 数据行列表
     */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fetch(String url, String method, Map<String, String> headers,
                                            String body, String dataPath) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("API 地址不能为空");
        }

        try {
            // 1. 构建请求头
            HttpHeaders httpHeaders = new HttpHeaders();
            if (headers != null) {
                headers.forEach(httpHeaders::add);
            }
            if (!httpHeaders.containsKey("Content-Type")) {
                httpHeaders.add("Content-Type", "application/json");
            }

            // 2. 构建请求
            HttpMethod httpMethod = "POST".equalsIgnoreCase(method) ? HttpMethod.POST : HttpMethod.GET;
            HttpEntity<String> requestEntity = new HttpEntity<>(body, httpHeaders);

            // 3. 发送请求
            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = restTemplate.exchange(url, httpMethod, requestEntity, String.class);
            long elapsed = System.currentTimeMillis() - startTime;

            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isBlank()) {
                log.warn("[DataBI] API 响应为空: url={}", url);
                return Collections.emptyList();
            }

            // 4. 使用 JsonPath 提取数据
            List<Map<String, Object>> result;
            if (dataPath != null && !dataPath.isBlank()) {
                Object extracted = JsonPath.read(responseBody, dataPath);
                if (extracted instanceof List) {
                    result = (List<Map<String, Object>>) extracted;
                } else if (extracted instanceof Map) {
                    result = Collections.singletonList((Map<String, Object>) extracted);
                } else {
                    // 标量值
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("value", extracted);
                    result = Collections.singletonList(row);
                }
            } else {
                // 没有指定 dataPath，尝试直接解析为列表
                Object parsed = JsonPath.read(responseBody, "$");
                if (parsed instanceof List) {
                    result = (List<Map<String, Object>>) parsed;
                } else if (parsed instanceof Map) {
                    result = Collections.singletonList((Map<String, Object>) parsed);
                } else {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("value", parsed);
                    result = Collections.singletonList(row);
                }
            }

            log.info("[DataBI] API 数据获取完成: url={}, method={}, rows={}, elapsed={}ms",
                    url, method, result.size(), elapsed);
            return result;

        } catch (Exception e) {
            log.error("[DataBI] API 数据获取失败: url={}, method={}, error={}", url, method, e.getMessage(), e);
            throw new RuntimeException("API 数据源请求失败: " + e.getMessage(), e);
        }
    }

}
