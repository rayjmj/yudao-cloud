package cn.iocoder.yudao.module.aiquotient.service.engine;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqQuestionReqVO;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;

/**
 * NL2SQL 核心引擎接口
 * <p>
 * 处理用户自然语言问题，通过 LLM 生成 SQL 并执行，以 SSE 流式返回各阶段结果。
 * </p>
 */
public interface AqNL2SqlEngine {

    /**
     * 处理用户自然语言问题，生成 SQL 并执行，以 SSE 流式返回
     *
     * @param reqVO  问题请求
     * @param userId 用户编号
     * @return SSE 事件流
     */
    Flux<ServerSentEvent<CommonResult<?>>> processQuestion(AqQuestionReqVO reqVO, Long userId);

}
