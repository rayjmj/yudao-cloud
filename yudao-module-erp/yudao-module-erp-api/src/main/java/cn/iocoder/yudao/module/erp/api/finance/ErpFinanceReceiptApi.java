package cn.iocoder.yudao.module.erp.api.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpFinanceReceiptCreateReqDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 收款单")
public interface ErpFinanceReceiptApi {

    String PREFIX = ApiConstants.PREFIX + "/finance-receipt";

    @PostMapping(PREFIX + "/create")
    @Operation(summary = "创建收款单（CRM 回款联动自动调用）")
    CommonResult<Long> createFinanceReceipt(@Valid @RequestBody ErpFinanceReceiptCreateReqDTO createReqDTO);

    @PutMapping(PREFIX + "/approve-for-crm")
    @Operation(summary = "审核通过收款单（CRM 回款联动且开启自动审核时调用）")
    CommonResult<Boolean> approveFinanceReceiptForCrm(@RequestParam("receiptId") Long receiptId);

}
