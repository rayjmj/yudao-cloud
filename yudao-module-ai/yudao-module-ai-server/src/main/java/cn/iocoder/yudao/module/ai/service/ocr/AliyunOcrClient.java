package cn.iocoder.yudao.module.ai.service.ocr;

import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrInvoiceRespVO;
import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrReceiptRespVO;
import cn.iocoder.yudao.module.ai.framework.ai.config.YudaoAiProperties;
import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.ocr_api20210707.AsyncClient;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeInvoiceRequest;
import com.aliyun.sdk.service.ocr_api20210707.models.RecognizeInvoiceResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import darabonba.core.client.ClientOverrideConfiguration;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ai.enums.ErrorCodeConstants.OCR_PARSE_FAIL;

/**
 * 阿里云 OCR 客户端（V2 SDK - 异步风格）
 *
 * 封装阿里云增值税发票识别 API 调用，
 * 将阿里云返回的字段映射为系统已有的 VO 结构
 */
@Component
@Slf4j
public class AliyunOcrClient {

    @Resource
    private YudaoAiProperties yudaoAiProperties;

    @Resource
    private ObjectMapper objectMapper;

    private AsyncClient client;

    @PostConstruct
    public void init() {
        YudaoAiProperties.Ocr ocrConfig = yudaoAiProperties.getOcr();
        if (ocrConfig == null || ocrConfig.getAliyun() == null) {
            log.info("[init][阿里云 OCR 未配置，跳过初始化]");
            return;
        }
        YudaoAiProperties.Ocr.Aliyun aliyun = ocrConfig.getAliyun();
        if (aliyun.getAccessKeyId() == null || aliyun.getAccessKeyId().isEmpty()) {
            log.info("[init][阿里云 OCR AccessKeyId 未配置，跳过初始化]");
            return;
        }
        try {
            StaticCredentialProvider provider = StaticCredentialProvider.create(
                    Credential.builder()
                            .accessKeyId(aliyun.getAccessKeyId())
                            .accessKeySecret(aliyun.getAccessKeySecret())
                            .build()
            );
            this.client = AsyncClient.builder()
                    .credentialsProvider(provider)
                    .overrideConfiguration(
                            ClientOverrideConfiguration.create()
                                    .setEndpointOverride("ocr-api.cn-hangzhou.aliyuncs.com")
                    )
                    .build();
            log.info("[init][阿里云 OCR 客户端初始化成功，endpoint={}]", aliyun.getEndpoint());
        } catch (Exception e) {
            log.error("[init][阿里云 OCR 客户端初始化失败]", e);
        }
    }

    @PreDestroy
    public void destroy() {
        if (client != null) {
            client.close();
        }
    }

    /**
     * 识别发票
     *
     * @param file 发票图片/PDF
     * @return 结构化发票数据
     */
    public AiOcrInvoiceRespVO recognizeInvoice(MultipartFile file) {
        String jsonData = callRecognizeInvoice(file);
        return mapInvoiceResponse(jsonData);
    }

    /**
     * 识别收据/票据
     *
     * @param file 收据图片/PDF
     * @return 结构化收据数据
     */
    public AiOcrReceiptRespVO recognizeReceipt(MultipartFile file) {
        // 收据也走发票识别接口（阿里云的通用发票识别可以处理各类票据）
        String jsonData = callRecognizeInvoice(file);
        return mapReceiptResponse(jsonData);
    }

    // ==================== 阿里云 API 调用 ====================

    /**
     * 调用阿里云 RecognizeInvoice API
     */
    private String callRecognizeInvoice(MultipartFile file) {
        if (client == null) {
            log.error("[callRecognizeInvoice][阿里云 OCR 客户端未初始化]");
            throw exception(OCR_PARSE_FAIL);
        }
        try (InputStream inputStream = file.getInputStream()) {
            RecognizeInvoiceRequest request = RecognizeInvoiceRequest.builder()
                    .body(inputStream)
                    .build();
            CompletableFuture<RecognizeInvoiceResponse> future = client.recognizeInvoice(request);
            RecognizeInvoiceResponse response = future.get(); // 阻塞等待结果

            String jsonData = response.getBody().getData();
            log.info("[callRecognizeInvoice][阿里云 OCR 返回数据长度={}, 文件={}]",
                    jsonData.length(), file.getOriginalFilename());
            return jsonData;
        } catch (Exception e) {
            log.error("[callRecognizeInvoice][阿里云 OCR 调用失败, 文件={}]", file.getOriginalFilename(), e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    // ==================== 阿里云响应映射 ====================

    /**
     * 将阿里云发票识别结果映射为 AiOcrInvoiceRespVO
     */
    private AiOcrInvoiceRespVO mapInvoiceResponse(String jsonData) {
        try {
            JsonNode root = objectMapper.readTree(jsonData);

            AiOcrInvoiceRespVO vo = new AiOcrInvoiceRespVO();

            // 发票类型映射（阿里云 invoiceType: 增值税专用发票/增值税普通发票/...）
            String typeStr = getTextValue(root, "invoiceType");
            vo.setInvoiceType(mapInvoiceType(typeStr));

            // 基本信息
            vo.setInvoiceCode(getTextValue(root, "invoiceCode"));
            vo.setInvoiceNumber(getTextValue(root, "invoiceNumber", "invoiceNo"));
            vo.setInvoiceDate(getTextValue(root, "invoiceDate"));

            // 购方信息
            vo.setBuyerName(getTextValue(root, "buyerName", "purchaserName"));
            vo.setBuyerTaxNo(getTextValue(root, "buyerTaxNo", "purchaserRegisterNo"));

            // 销方信息
            vo.setSellerName(getTextValue(root, "sellerName"));
            vo.setSellerTaxNo(getTextValue(root, "sellerTaxNo", "sellerRegisterNo"));

            // 金额
            vo.setTotalAmount(getDecimalValue(root, "totalAmount", "invoiceAmount", "amountInFiguers"));
            vo.setTaxExclusiveAmount(getDecimalValue(root, "sumAmount", "totalAmountExcludingTax"));
            vo.setTaxAmount(getDecimalValue(root, "taxAmount", "totalTax"));

            // 税率（尝试从明细行获取）
            JsonNode items = root.path("invoiceItems");
            if (items.isArray() && !items.isEmpty()) {
                String taxRateStr = getTextValue(items.get(0), "taxRate");
                if (taxRateStr != null) {
                    taxRateStr = taxRateStr.replace("%", "").trim();
                    try {
                        vo.setTaxRate(new BigDecimal(taxRateStr));
                    } catch (NumberFormatException ignored) {
                    }
                }

                // 明细行映射
                List<AiOcrInvoiceRespVO.LineItem> lineItems = new ArrayList<>();
                for (JsonNode item : items) {
                    AiOcrInvoiceRespVO.LineItem lineItem = new AiOcrInvoiceRespVO.LineItem();
                    lineItem.setName(getTextValue(item, "itemName"));
                    lineItem.setQuantity(getDecimalValue(item, "quantity"));
                    lineItem.setUnitPrice(getDecimalValue(item, "unitPrice"));
                    lineItem.setAmount(getDecimalValue(item, "itemAmount", "amount"));
                    String itemTaxRate = getTextValue(item, "taxRate");
                    if (itemTaxRate != null) {
                        itemTaxRate = itemTaxRate.replace("%", "").trim();
                        try {
                            lineItem.setTaxRate(new BigDecimal(itemTaxRate));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    lineItem.setTaxAmount(getDecimalValue(item, "taxAmount"));
                    lineItems.add(lineItem);
                }
                vo.setRawItems(lineItems);
            }

            // 置信度：阿里云返回中可能包含 confidence 字段
            JsonNode confidenceNode = root.path("confidence");
            if (confidenceNode.isNumber()) {
                vo.setConfidence((int) (confidenceNode.asDouble() * 100));
            } else {
                vo.setConfidence(95); // 阿里云专业 OCR 默认高置信度
            }

            return vo;
        } catch (Exception e) {
            log.error("[mapInvoiceResponse][阿里云返回结果映射失败, data={}]", jsonData, e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    /**
     * 将阿里云发票识别结果映射为 AiOcrReceiptRespVO（收据场景）
     */
    private AiOcrReceiptRespVO mapReceiptResponse(String jsonData) {
        try {
            JsonNode root = objectMapper.readTree(jsonData);

            AiOcrReceiptRespVO vo = new AiOcrReceiptRespVO();

            // 日期
            vo.setExpenseDate(getTextValue(root, "invoiceDate"));

            // 金额
            BigDecimal amount = getDecimalValue(root, "totalAmount", "invoiceAmount", "amountInFiguers");
            vo.setAmount(amount);

            // 发票号
            vo.setInvoiceNo(getTextValue(root, "invoiceNumber", "invoiceNo", "invoiceCode"));

            // 发票类型
            String typeStr = getTextValue(root, "invoiceType");
            vo.setInvoiceType(mapInvoiceType(typeStr));

            // 税额
            vo.setTaxAmount(getDecimalValue(root, "taxAmount", "totalTax"));

            // 类别推断（从商品名称）
            JsonNode items = root.path("invoiceItems");
            if (items.isArray() && !items.isEmpty()) {
                String itemName = getTextValue(items.get(0), "itemName");
                vo.setCategory(inferCategory(itemName));
                vo.setRemark(itemName);
            }

            // 置信度
            JsonNode confidenceNode = root.path("confidence");
            if (confidenceNode.isNumber()) {
                vo.setConfidence((int) (confidenceNode.asDouble() * 100));
            } else {
                vo.setConfidence(95);
            }

            return vo;
        } catch (Exception e) {
            log.error("[mapReceiptResponse][阿里云返回结果映射失败, data={}]", jsonData, e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    // ==================== 工具方法 ====================

    /**
     * 从 JsonNode 中按多个可能的字段名获取文本值
     */
    private String getTextValue(JsonNode node, String... fieldNames) {
        for (String field : fieldNames) {
            JsonNode child = node.path(field);
            if (!child.isMissingNode() && !child.isNull()) {
                String val = child.asText().trim();
                if (!val.isEmpty()) {
                    return val;
                }
            }
        }
        return null;
    }

    /**
     * 从 JsonNode 中按多个可能的字段名获取 BigDecimal 值
     */
    private BigDecimal getDecimalValue(JsonNode node, String... fieldNames) {
        for (String field : fieldNames) {
            JsonNode child = node.path(field);
            if (!child.isMissingNode() && !child.isNull()) {
                try {
                    String val = child.asText().replace(",", "").replace("¥", "")
                            .replace("￥", "").trim();
                    if (!val.isEmpty()) {
                        return new BigDecimal(val);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return null;
    }

    /**
     * 映射阿里云发票类型到系统发票类型
     */
    private Integer mapInvoiceType(String aliyunType) {
        if (aliyunType == null) {
            return null;
        }
        if (aliyunType.contains("专用")) {
            return 2; // 进项
        }
        if (aliyunType.contains("普通") || aliyunType.contains("电子")) {
            return 3; // 费用
        }
        return 1; // 默认销项
    }

    /**
     * 根据商品名称推断费用类别
     */
    private String inferCategory(String itemName) {
        if (itemName == null) {
            return "其他";
        }
        if (itemName.contains("餐") || itemName.contains("食") || itemName.contains("饮")) {
            return "餐饮";
        }
        if (itemName.contains("车") || itemName.contains("交通") || itemName.contains("出租")
                || itemName.contains("打车") || itemName.contains("火车") || itemName.contains("机票")
                || itemName.contains("航空")) {
            return "交通";
        }
        if (itemName.contains("住宿") || itemName.contains("酒店") || itemName.contains("宾馆")) {
            return "住宿";
        }
        if (itemName.contains("办公") || itemName.contains("文具") || itemName.contains("打印")) {
            return "办公用品";
        }
        if (itemName.contains("通讯") || itemName.contains("电话") || itemName.contains("话费")) {
            return "通讯";
        }
        return "其他";
    }

}
