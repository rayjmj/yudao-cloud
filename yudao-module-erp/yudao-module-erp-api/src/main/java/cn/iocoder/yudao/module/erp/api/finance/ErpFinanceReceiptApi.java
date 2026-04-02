package cn.iocoder.yudao.module.erp.api.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpFinanceReceiptCreateReqDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 收款单")
public interface ErpFinanceReceiptApi {

    String PREFIX = ApiConstants.PREFIX + "/finance-receipt";

    @PostMapping(PREFIX + "/create")
    @Operation(summary = "创建收款单（CRM 回款联动自动调用）")
    CommonResult<Long> createFinanceReceipt(@Valid @RequestBody ErpFinanceReceiptCreateReqDTO createReqDTO);

}
