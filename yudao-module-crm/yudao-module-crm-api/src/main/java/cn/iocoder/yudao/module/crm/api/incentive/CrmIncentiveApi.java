package cn.iocoder.yudao.module.crm.api.incentive;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.api.incentive.dto.CrmCommissionSummaryDTO;
import cn.iocoder.yudao.module.crm.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - 激励提成")
public interface CrmIncentiveApi {

    String PREFIX = ApiConstants.PREFIX + "/incentive";

    @GetMapping(PREFIX + "/commission-summary")
    @Operation(summary = "获取员工指定期间已审核提成总额")
    CommonResult<CrmCommissionSummaryDTO> getCommissionSummary(
            @RequestParam("userId") Long userId,
            @RequestParam("periodValue") String periodValue);

}
