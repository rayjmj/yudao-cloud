package cn.iocoder.yudao.module.aiquotient.controller.app;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatCreateReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqQuestionReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.app.vo.AqEmbeddedConfigVO;
import cn.iocoder.yudao.module.aiquotient.controller.app.vo.AqEmbeddedQuestionReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.embedded.AqEmbeddedAssistantDO;
import cn.iocoder.yudao.module.aiquotient.service.chat.AqChatService;
import cn.iocoder.yudao.module.aiquotient.service.embedded.AqEmbeddedService;
import cn.iocoder.yudao.module.aiquotient.service.engine.AqNL2SqlEngine;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.error;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "嵌入式助手 - 公开接口")
@RestController
@RequestMapping("/aiquotient/embedded-chat")
@Validated
@Slf4j
public class AqEmbeddedChatController {

    @Resource
    private AqEmbeddedService embeddedService;
    @Resource
    private AqNL2SqlEngine nl2SqlEngine;
    @Resource
    private AqChatService chatService;

    @PostMapping(value = "/{assistantId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "嵌入式助手 - 流式问答")
    @PermitAll
    public Flux<ServerSentEvent<CommonResult<?>>> streamChat(
            @PathVariable("assistantId") Long assistantId,
            @RequestBody @Validated AqEmbeddedQuestionReqVO reqVO,
            HttpServletRequest request) {

        // 1. 验证助手存在且已启用
        AqEmbeddedAssistantDO assistant = embeddedService.getEmbedded(assistantId);
        if (assistant == null || assistant.getStatus() != 0) {
            return Flux.just(ServerSentEvent.<CommonResult<?>>builder()
                    .event("error").data(error(400, "助手不存在或已禁用")).build());
        }

        // 2. 验证域名白名单
        String origin = request.getHeader("Origin");
        if (!validateDomain(origin, assistant.getDomains())) {
            return Flux.just(ServerSentEvent.<CommonResult<?>>builder()
                    .event("error").data(error(403, "域名未授权")).build());
        }

        // 3. 验证chatId
        if (reqVO.getChatId() == null) {
            return Flux.just(ServerSentEvent.<CommonResult<?>>builder()
                    .event("error").data(error(400, "会话编号不能为空，请先创建会话")).build());
        }

        // 4. 构建引擎请求
        AqQuestionReqVO questionReq = new AqQuestionReqVO();
        questionReq.setQuestion(reqVO.getQuestion());
        questionReq.setChatId(reqVO.getChatId());
        questionReq.setDatasourceId(assistant.getDatasourceId());
        if (assistant.getModelId() != null) {
            questionReq.setModelId(assistant.getModelId());
        }

        // 5. 调用引擎 (userId = 0 表示匿名用户)
        log.info("[streamChat] assistantId={}, chatId={}, question={}",
                assistantId, reqVO.getChatId(), reqVO.getQuestion());
        return nl2SqlEngine.processQuestion(questionReq, 0L);
    }

    @GetMapping("/{assistantId}/config")
    @Operation(summary = "获取助手配置")
    @PermitAll
    public CommonResult<AqEmbeddedConfigVO> getConfig(@PathVariable("assistantId") Long assistantId) {
        AqEmbeddedAssistantDO assistant = embeddedService.getEmbedded(assistantId);
        if (assistant == null || assistant.getStatus() != 0) {
            return error(400, "助手不存在或已禁用");
        }
        // 返回公开配置（不含敏感数据）
        return success(new AqEmbeddedConfigVO(
                assistant.getName(), assistant.getWelcomeMsg(),
                assistant.getLogoUrl(), assistant.getThemeColor()
        ));
    }

    @PostMapping("/{assistantId}/chat/create")
    @Operation(summary = "创建匿名会话")
    @PermitAll
    public CommonResult<Long> createChat(
            @PathVariable("assistantId") Long assistantId,
            HttpServletRequest request) {

        // 1. 验证助手存在且已启用
        AqEmbeddedAssistantDO assistant = embeddedService.getEmbedded(assistantId);
        if (assistant == null || assistant.getStatus() != 0) {
            return error(400, "助手不存在或已禁用");
        }

        // 2. 验证域名白名单
        String origin = request.getHeader("Origin");
        if (!validateDomain(origin, assistant.getDomains())) {
            return error(403, "域名未授权");
        }

        // 3. 创建匿名会话
        AqChatCreateReqVO createReqVO = new AqChatCreateReqVO();
        createReqVO.setDatasourceId(assistant.getDatasourceId());
        createReqVO.setModelId(assistant.getModelId());
        createReqVO.setTitle("嵌入式会话");
        Long chatId = chatService.createChat(createReqVO, 0L); // userId=0 匿名用户
        return success(chatId);
    }

    /**
     * 验证请求来源域名是否在白名单中
     *
     * @param origin         请求 Origin 头
     * @param allowedDomains 允许的域名列表（逗号分隔）
     * @return 是否通过验证
     */
    private boolean validateDomain(String origin, String allowedDomains) {
        if (allowedDomains == null || allowedDomains.isBlank()) {
            return true; // 未配置限制 = 允许所有域名
        }
        if (origin == null || origin.isBlank()) {
            return false;
        }
        String[] domains = allowedDomains.split(",");
        for (String domain : domains) {
            domain = domain.trim();
            if (!domain.isEmpty() && origin.contains(domain)) {
                return true;
            }
        }
        return false;
    }

}
