package cn.iocoder.yudao.module.bpm.controller.admin.task;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.task.vo.ai.BpmAiAnalysisReqVO;
import cn.iocoder.yudao.module.bpm.service.task.ai.BpmAiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - BPM AI 审批辅助")
@RestController
@RequestMapping("/bpm/ai")
public class BpmAiController {

    @Resource
    private BpmAiService bpmAiService;

    @PostMapping(value = "/analyze-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "AI 审批分析（流式）", description = "流式返回 Markdown 格式的审批分析结果")
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public Flux<CommonResult<String>> analyzeApprovalStream(@RequestBody @Valid BpmAiAnalysisReqVO reqVO) {
        return bpmAiService.analyzeApprovalStream(reqVO, getLoginUserId());
    }

}
