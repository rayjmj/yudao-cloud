package cn.iocoder.yudao.module.crm.controller.admin.contract.ai;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.contract.ai.vo.CrmContractAiReviewRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractAiReviewDO;
import cn.iocoder.yudao.module.crm.service.contract.ai.CrmContractAiReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - CRM 合同 AI 审查")
@RestController
@RequestMapping("/crm/contract/ai")
public class CrmContractAiController {

    @Resource
    private CrmContractAiReviewService contractAiReviewService;

    @PostMapping(value = "/review-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "合同 AI 审查（流式）", description = "上传合同文档并流式返回审查结果")
    @PreAuthorize("@ss.hasPermission('crm:contract-ai:query')")
    public Flux<CommonResult<String>> reviewContractStream(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "contractId", required = false) Long contractId) {
        return contractAiReviewService.reviewContractStream(file, contractId, getLoginUserId());
    }

    @GetMapping("/review-history")
    @Operation(summary = "获取合同审查历史")
    @Parameter(name = "contractId", description = "合同 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:contract-ai:query')")
    public CommonResult<List<CrmContractAiReviewRespVO>> getReviewHistory(
            @RequestParam("contractId") Long contractId) {
        List<CrmContractAiReviewDO> list = contractAiReviewService.getReviewHistory(contractId);
        return success(BeanUtils.toBean(list, CrmContractAiReviewRespVO.class));
    }

    @GetMapping("/review-detail")
    @Operation(summary = "获取审查记录详情")
    @Parameter(name = "id", description = "审查记录 ID", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:contract-ai:query')")
    public CommonResult<CrmContractAiReviewRespVO> getReviewDetail(@RequestParam("id") Long id) {
        CrmContractAiReviewDO detail = contractAiReviewService.getReviewDetail(id);
        return success(BeanUtils.toBean(detail, CrmContractAiReviewRespVO.class));
    }

    @GetMapping("/my-review-history")
    @Operation(summary = "获取当前用户的审查记录列表", description = "独立审查页面使用，按用户维度查询")
    @PreAuthorize("@ss.hasPermission('crm:contract-ai:query')")
    public CommonResult<List<CrmContractAiReviewRespVO>> getMyReviewHistory() {
        List<CrmContractAiReviewDO> list = contractAiReviewService.getMyReviewHistory(getLoginUserId());
        return success(BeanUtils.toBean(list, CrmContractAiReviewRespVO.class));
    }

}
