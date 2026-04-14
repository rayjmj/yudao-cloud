package cn.iocoder.yudao.module.crm.service.contract.ai;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractAiReviewDO;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * CRM 合同 AI 审查 Service 接口
 */
public interface CrmContractAiReviewService {

    /**
     * 流式审查合同文档（SSE）
     *
     * @param file       合同文档文件（PDF/Word）
     * @param contractId 关联的 CRM 合同 ID（可选）
     * @param userId     当前登录用户 ID
     * @return 流式返回 Markdown 格式的审查结果
     */
    Flux<CommonResult<String>> reviewContractStream(MultipartFile file, Long contractId, Long userId);

    /**
     * 获取合同审查历史记录
     *
     * @param contractId 合同 ID
     * @return 审查记录列表
     */
    List<CrmContractAiReviewDO> getReviewHistory(Long contractId);

    /**
     * 获取审查记录详情
     *
     * @param reviewId 审查记录 ID
     * @return 审查记录详情
     */
    CrmContractAiReviewDO getReviewDetail(Long reviewId);

    /**
     * 获取当前用户的审查记录列表（独立审查页面用）
     *
     * @param userId 用户 ID
     * @return 审查记录列表（按创建时间倒序）
     */
    List<CrmContractAiReviewDO> getMyReviewHistory(Long userId);

}
