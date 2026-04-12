package cn.iocoder.yudao.module.system.service.hr;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.ai.enums.model.AiModelTypeEnum;
import cn.iocoder.yudao.module.ai.service.model.AiModelService;
import cn.iocoder.yudao.module.system.controller.admin.hr.vo.HrResumeSaveReqVO;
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

import java.util.List;

/**
 * HR 简历文件 AI 解析服务
 *
 * 功能：上传 PDF/Word 简历文件 → Tika 提取纯文本 → LLM 结构化抽取 → 返回表单数据
 */
@Service
@Slf4j
public class HrResumeParseService {

    @Resource
    private AiModelService aiModelService;

    @Resource
    private ObjectMapper objectMapper;

    /**
     * 系统提示词：指导 LLM 从简历文本中提取结构化 JSON
     */
    private static final String SYSTEM_PROMPT = """
            你是一个专业的简历信息提取助手。用户将提供一份简历的纯文本内容，请你从中提取结构化信息，以 JSON 格式返回。

            **返回格式要求**（严格按此 JSON 结构，不要输出任何多余文字，只输出纯 JSON）：
            {
              "name": "姓名",
              "gender": 1,
              "phone": "手机号",
              "email": "邮箱",
              "birthDate": "1990-01-01",
              "currentCity": "现居城市",
              "workYears": 5,
              "highestEducation": 3,
              "currentCompany": "当前公司",
              "currentPosition": "当前职位",
              "jobStatus": 0,
              "expectedPosition": "期望职位",
              "expectedCity": "期望城市",
              "expectedSalaryMin": 10000,
              "expectedSalaryMax": 20000,
              "selfEvaluation": "自我评价",
              "educations": [
                {
                  "school": "学校名称",
                  "major": "专业",
                  "degree": 3,
                  "startDate": "2010-09-01",
                  "endDate": "2014-06-01",
                  "description": "在校经历"
                }
              ],
              "workExps": [
                {
                  "company": "公司名称",
                  "position": "职位",
                  "department": "部门",
                  "startDate": "2014-07-01",
                  "endDate": "2020-06-01",
                  "isCurrent": 0,
                  "description": "工作描述"
                }
              ],
              "projectExps": [
                {
                  "projectName": "项目名称",
                  "role": "担任角色",
                  "startDate": "2019-01-01",
                  "endDate": "2020-01-01",
                  "description": "项目描述"
                }
              ]
            }

            **字段说明**：
            - gender: 1=男, 2=女, 无法判断则为 null
            - highestEducation: 1=高中, 2=大专, 3=本科, 4=硕士, 5=博士
            - degree: 同 highestEducation
            - jobStatus: 0=在职, 1=离职, 2=在职看机会, 无法判断则为 null
            - isCurrent: 0=否, 1=是
            - 日期格式统一为 yyyy-MM-dd
            - 如果某个字段在简历中找不到信息，设为 null
            - 薪资单位为元/月
            - 手机号只提取11位中国手机号
            """;

    /**
     * 解析简历文件
     *
     * @param file 上传的 PDF/Word 文件
     * @return 解析出的简历结构化数据
     */
    public HrResumeSaveReqVO parseResumeFile(MultipartFile file) {
        // 1. 用 Tika 提取文件文本
        String text = extractText(file);
        if (StrUtil.isBlank(text)) {
            throw new RuntimeException("无法从文件中提取文本内容，请确认文件格式正确");
        }
        log.info("[parseResumeFile][文件={}, 提取文本长度={}]", file.getOriginalFilename(), text.length());

        // 2. 截断过长文本（避免超过模型上下文限制）
        if (text.length() > 15000) {
            text = text.substring(0, 15000);
        }

        // 3. 调用 LLM 解析
        String jsonResult = callLlm(text);
        log.info("[parseResumeFile][LLM 返回结果长度={}]", jsonResult.length());

        // 4. 解析 JSON 为 VO
        try {
            // 清理可能的 markdown 包裹
            jsonResult = cleanJsonString(jsonResult);
            return objectMapper.readValue(jsonResult, HrResumeSaveReqVO.class);
        } catch (Exception e) {
            log.error("[parseResumeFile][JSON 解析失败，原始内容={}]", jsonResult, e);
            throw new RuntimeException("AI 返回结果解析失败，请手动填写简历信息");
        }
    }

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
            throw new RuntimeException("文件内容读取失败: " + e.getMessage());
        }
    }

    /**
     * 调用 LLM 进行简历信息结构化提取
     */
    private String callLlm(String resumeText) {
        try {
            // 获取默认对话模型
            var model = aiModelService.getRequiredDefaultModel(AiModelTypeEnum.CHAT.getType());
            ChatModel chatModel = aiModelService.getChatModel(model.getId());

            // 构建提示词
            SystemMessage systemMessage = new SystemMessage(SYSTEM_PROMPT);
            UserMessage userMessage = new UserMessage("以下是一份简历的文本内容，请提取其中的结构化信息：\n\n" + resumeText);
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));

            // 调用
            ChatResponse response = chatModel.call(prompt);
            return response.getResult().getOutput().getText();
        } catch (Exception e) {
            log.error("[callLlm][LLM 调用失败]", e);
            throw new RuntimeException("AI 模型调用失败: " + e.getMessage());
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

}
