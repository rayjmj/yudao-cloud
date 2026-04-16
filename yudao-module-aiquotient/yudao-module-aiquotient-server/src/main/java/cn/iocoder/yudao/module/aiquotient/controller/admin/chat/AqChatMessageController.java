package cn.iocoder.yudao.module.aiquotient.controller.admin.chat;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqQuestionReqVO;
import cn.iocoder.yudao.module.aiquotient.service.engine.AqNL2SqlEngine;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 智能问数消息")
@RestController
@RequestMapping("/aiquotient/chat/message")
@Slf4j
public class AqChatMessageController {

    @Resource
    private AqNL2SqlEngine nl2SqlEngine;

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式问答 - SSE")
    @PreAuthorize("@ss.hasPermission('ai:aq-chat:query')")
    public Flux<ServerSentEvent<CommonResult<?>>> streamQuestion(@Valid @RequestBody AqQuestionReqVO reqVO) {
        Long userId = getLoginUserId();
        log.info("[streamQuestion] userId={}, chatId={}, question={}", userId, reqVO.getChatId(), reqVO.getQuestion());
        return nl2SqlEngine.processQuestion(reqVO, userId);
    }

}
