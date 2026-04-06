package cn.iocoder.yudao.module.erp.api.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * OA / HR 与总账集成的 RPC
 */
@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 业财集成凭证")
public interface ErpOaFinanceApi {

    String PREFIX = ApiConstants.PREFIX + "/finance-bridge";

    @PostMapping(PREFIX + "/integrated-journal/create")
    @Operation(summary = "创建并审核通过一张集成记账凭证（借贷两行）")
    CommonResult<Long> createIntegratedJournal(@Valid @RequestBody ErpIntegratedJournalCreateReqDTO createReqDTO);

    @GetMapping(PREFIX + "/budget/check")
    @Operation(summary = "预算校验：检查指定科目+期间的预算是否充足")
    CommonResult<Boolean> checkBudget(@RequestParam("bizType") Integer bizType,
                                     @RequestParam("accountId") Long accountId,
                                     @RequestParam("amount") BigDecimal amount);

}
