package cn.iocoder.yudao.module.bpm.service.task.ai;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.controller.admin.task.vo.ai.BpmAiAnalysisReqVO;
import reactor.core.publisher.Flux;

/**
 * BPM AI 审批辅助 Service 接口
 *
 * 分析流程表单数据、历史审批记录，提供智能审批建议
 */
public interface BpmAiService {

    /**
     * 流式分析审批内容（SSE）
     *
     * @param reqVO  分析请求
     * @param userId 当前登录用户 ID
     * @return 流式返回 Markdown 格式的分析结果
     */
    Flux<CommonResult<String>> analyzeApprovalStream(BpmAiAnalysisReqVO reqVO, Long userId);

}
