package cn.iocoder.yudao.module.ai.service.ocr;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrInvoiceRespVO;
import cn.iocoder.yudao.module.ai.controller.admin.ocr.vo.AiOcrReceiptRespVO;
import cn.iocoder.yudao.module.ai.dal.dataobject.model.AiModelDO;
import cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum;
import cn.iocoder.yudao.module.ai.framework.ai.config.YudaoAiProperties;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.ai.enums.ErrorCodeConstants.*;

/**
 * AI OCR 识别 Service 实现类
 *
 * 采用 LLM 多模态/文本理解方案：
 * 1. 使用 Tika 提取文件文本（支持 PDF/Word/图片等）
 * 2. 将文本发送给 LLM，要求按固定 JSON Schema 返回结构化数据
 * 3. 解析 JSON 为 VO 返回
 *
 * 复用 HrResumeParseService 的成熟模式
 */
@Service
@Slf4j
public class AiOcrServiceImpl implements AiOcrService {

    private static final String PROVIDER_ALIYUN = "aliyun";

    @Resource
    private AiModelService aiModelService;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private AliyunOcrClient aliyunOcrClient;

    @Resource
    private YudaoAiProperties yudaoAiProperties;

    // ==================== 发票识别提示词 ====================

    private static final String INVOICE_SYSTEM_PROMPT = """
            你是一个专业的发票OCR识别助手。用户将提供一份发票文档的文本内容，请从中提取结构化信息，以 JSON 格式返回。

            **返回格式要求**（严格按此 JSON 结构，不要输出任何多余文字，只输出纯 JSON）：
            {
              "invoiceType": 1,
              "invoiceCode": "发票代码",
              "invoiceNumber": "发票号码",
              "invoiceDate": "2025-04-10",
              "buyerName": "购方名称",
              "buyerTaxNo": "购方税号",
              "sellerName": "销方名称",
              "sellerTaxNo": "销方税号",
              "totalAmount": 11300.00,
              "taxExclusiveAmount": 10000.00,
              "taxAmount": 1300.00,
              "taxRate": 13,
              "confidence": 95,
              "rawItems": [
                {
                  "name": "货物/服务名称",
                  "quantity": 10,
                  "unitPrice": 100.00,
                  "amount": 1000.00,
                  "taxRate": 13,
                  "taxAmount": 130.00
                }
              ]
            }

            **字段说明**：
            - invoiceType: 1=销项发票, 2=进项发票, 3=费用发票，根据内容推断
            - 日期格式统一为 yyyy-MM-dd
            - 金额单位为元
            - 税率为百分比数值（如 13 表示 13%）
            - confidence: 你对识别结果的置信度评估，0-100
            - 如果某个字段找不到信息，设为 null
            - rawItems: 发票明细行列表，如无明细则设为空数组 []
            """;

    // ==================== 收据识别提示词 ====================

    private static final String RECEIPT_SYSTEM_PROMPT = """
            你是一个专业的收据/票据OCR识别助手。用户将提供一份收据或票据的文本内容，请从中提取结构化信息，以 JSON 格式返回。

            **返回格式要求**（严格按此 JSON 结构，不要输出任何多余文字，只输出纯 JSON）：
            {
              "expenseDate": "2025-04-10",
              "category": "餐饮",
              "amount": 158.00,
              "invoiceNo": "发票号",
              "invoiceType": 1,
              "taxAmount": 15.80,
              "remark": "商务午餐",
              "confidence": 90
            }

            **字段说明**：
            - expenseDate: 消费日期，格式 yyyy-MM-dd
            - category: 费用类别，如 餐饮、交通、住宿、办公用品、通讯 等
            - amount: 总金额，单位为元
            - invoiceNo: 发票号码（如有）
            - invoiceType: 1=增值税普通发票, 2=增值税专用发票, 3=定额发票, 4=机打发票, 5=电子发票，根据内容推断
            - taxAmount: 税额（如有）
            - remark: 消费摘要/备注
            - confidence: 你对识别结果的置信度评估，0-100
            - 如果某个字段找不到信息，设为 null
            """;

    // ==================== 批量收据提示词 ====================

    private static final String RECEIPT_BATCH_SYSTEM_PROMPT = """
            你是一个专业的收据/票据OCR识别助手。用户将提供多份收据的文本内容（以分隔线分隔），请依次识别每份收据，以 JSON 数组格式返回。

            **返回格式要求**（严格返回 JSON 数组，不要输出任何多余文字，只输出纯 JSON）：
            [
              {
                "expenseDate": "2025-04-10",
                "category": "餐饮",
                "amount": 158.00,
                "invoiceNo": "发票号",
                "invoiceType": 1,
                "taxAmount": 15.80,
                "remark": "商务午餐",
                "confidence": 90
              }
            ]

            **字段说明**：
            - expenseDate: 消费日期，格式 yyyy-MM-dd
            - category: 费用类别，如 餐饮、交通、住宿、办公用品、通讯 等
            - amount: 总金额，单位为元
            - invoiceNo: 发票号码（如有）
            - invoiceType: 1=增值税普通发票, 2=增值税专用发票, 3=定额发票, 4=机打发票, 5=电子发票
            - taxAmount: 税额（如有）
            - remark: 消费摘要/备注
            - confidence: 置信度 0-100
            - 如果某个字段找不到信息，设为 null
            """;

    // ==================== 接口实现 ====================

    @Override
    public AiOcrInvoiceRespVO parseInvoice(MultipartFile file) {
        // 优先使用阿里云专业 OCR
        if (isAliyunProvider()) {
            return aliyunOcrClient.recognizeInvoice(file);
        }

        // 降级使用 LLM 方案（原有逻辑）
        // 1. 提取文本
        String text = extractText(file);
        if (StrUtil.isBlank(text)) {
            throw exception(OCR_FILE_EMPTY);
        }
        log.info("[parseInvoice][文件={}, 提取文本长度={}]", file.getOriginalFilename(), text.length());

        // 2. 截断过长文本
        if (text.length() > 15000) {
            text = text.substring(0, 15000);
        }

        // 3. 调用 LLM 识别
        String jsonResult = callLlm(INVOICE_SYSTEM_PROMPT,
                "以下是一份发票的文本内容，请提取其中的结构化信息：\n\n" + text);
        log.info("[parseInvoice][LLM 返回结果长度={}]", jsonResult.length());

        // 4. 解析 JSON
        try {
            return objectMapper.readValue(cleanJsonString(jsonResult), AiOcrInvoiceRespVO.class);
        } catch (Exception e) {
            log.error("[parseInvoice][JSON 解析失败，原始内容={}]", jsonResult, e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    @Override
    public AiOcrReceiptRespVO parseReceipt(MultipartFile file) {
        // 优先使用阿里云专业 OCR
        if (isAliyunProvider()) {
            return aliyunOcrClient.recognizeReceipt(file);
        }

        // 降级使用 LLM 方案（原有逻辑）
        // 1. 提取文本
        String text = extractText(file);
        if (StrUtil.isBlank(text)) {
            throw exception(OCR_FILE_EMPTY);
        }
        log.info("[parseReceipt][文件={}, 提取文本长度={}]", file.getOriginalFilename(), text.length());

        // 2. 截断过长文本
        if (text.length() > 15000) {
            text = text.substring(0, 15000);
        }

        // 3. 调用 LLM 识别
        String jsonResult = callLlm(RECEIPT_SYSTEM_PROMPT,
                "以下是一份收据/票据的文本内容，请提取其中的结构化信息：\n\n" + text);
        log.info("[parseReceipt][LLM 返回结果长度={}]", jsonResult.length());

        // 4. 解析 JSON
        try {
            return objectMapper.readValue(cleanJsonString(jsonResult), AiOcrReceiptRespVO.class);
        } catch (Exception e) {
            log.error("[parseReceipt][JSON 解析失败，原始内容={}]", jsonResult, e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    @Override
    public List<AiOcrReceiptRespVO> parseReceiptBatch(MultipartFile[] files) {
        // 优先使用阿里云专业 OCR（阿里云不支持批量接口，循环调用单次识别）
        if (isAliyunProvider()) {
            List<AiOcrReceiptRespVO> results = new ArrayList<>();
            for (MultipartFile file : files) {
                results.add(aliyunOcrClient.recognizeReceipt(file));
            }
            return results;
        }

        // 降级使用 LLM 方案（原有逻辑）
        // 1. 提取所有文件的文本
        StringBuilder allTexts = new StringBuilder();
        for (int i = 0; i < files.length; i++) {
            String text = extractText(files[i]);
            if (StrUtil.isBlank(text)) {
                log.warn("[parseReceiptBatch][文件={}，无法提取文本，跳过]", files[i].getOriginalFilename());
                continue;
            }
            // 截断单个文件
            if (text.length() > 8000) {
                text = text.substring(0, 8000);
            }
            allTexts.append("===== 第 ").append(i + 1).append(" 份收据（").append(files[i].getOriginalFilename()).append("） =====\n");
            allTexts.append(text).append("\n\n");
        }

        if (allTexts.isEmpty()) {
            throw exception(OCR_FILE_EMPTY);
        }

        // 2. 调用 LLM 批量识别
        String jsonResult = callLlm(RECEIPT_BATCH_SYSTEM_PROMPT,
                "以下是多份收据/票据的文本内容，请依次识别并返回 JSON 数组：\n\n" + allTexts);
        log.info("[parseReceiptBatch][LLM 返回结果长度={}]", jsonResult.length());

        // 3. 解析 JSON 数组
        try {
            return objectMapper.readValue(cleanJsonString(jsonResult),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, AiOcrReceiptRespVO.class));
        } catch (Exception e) {
            log.error("[parseReceiptBatch][JSON 解析失败，原始内容={}]", jsonResult, e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    // ==================== 内部方法 ====================

    /**
     * 使用 Tika 从 MultipartFile 提取纯文本
     */
    private String extractText(MultipartFile file) {
        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };
            TikaDocumentReader reader = new TikaDocumentReader(resource);
            List<Document> documents = reader.get();
            if (documents == null || documents.isEmpty()) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            for (Document doc : documents) {
                if (StrUtil.isNotBlank(doc.getText())) {
                    sb.append(doc.getText()).append("\n");
                }
            }
            return sb.toString().trim();
        } catch (Exception e) {
            log.error("[extractText][文件文本提取失败: {}]", file.getOriginalFilename(), e);
            throw exception(OCR_PARSE_FAIL);
        }
    }

    /**
     * 调用 LLM 进行 OCR 结构化提取（阻塞式调用）
     */
    private String callLlm(String systemPrompt, String userContent) {
        try {
            // 获取默认对话模型
            AiModelDO model = aiModelService.getRequiredDefaultModel(AiModelTypeEnum.CHAT.getType());
            ChatModel chatModel = aiModelService.getChatModel(model.getId());

            // 构建提示词
            SystemMessage systemMessage = new SystemMessage(systemPrompt);
            UserMessage userMessage = new UserMessage(userContent);
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

            // 阻塞式调用
            ChatResponse response = chatModel.call(prompt);
            return response.getResult().getOutput().getText();
        } catch (Exception e) {
            log.error("[callLlm][LLM 调用失败]", e);
            throw exception(OCR_LLM_CALL_FAIL);
        }
    }

    /**
     * 清理 LLM 返回的 JSON 字符串（去掉 markdown 代码块包裹等）
     */
    private String cleanJsonString(String json) {
        if (json == null) {
            return null;
        }
        json = json.trim();
        // 去掉 ```json ... ``` 包裹
        if (json.startsWith("```json")) {
            json = json.substring(7);
        } else if (json.startsWith("```")) {
            json = json.substring(3);
        }
        if (json.endsWith("```")) {
            json = json.substring(0, json.length() - 3);
        }
        return json.trim();
    }

    /**
     * 判断是否使用阿里云 OCR 服务
     */
    private boolean isAliyunProvider() {
        YudaoAiProperties.Ocr ocrConfig = yudaoAiProperties.getOcr();
        return ocrConfig != null && PROVIDER_ALIYUN.equals(ocrConfig.getProvider());
    }

}
