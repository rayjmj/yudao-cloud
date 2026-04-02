package cn.iocoder.yudao.module.erp.api.compensation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 合同订单补偿")
public interface ErpContractOrderCompensationApi {

    String PREFIX = ApiConstants.PREFIX + "/contract-order-compensation";

    @PostMapping(PREFIX + "/create")
    @Operation(summary = "创建合同→订单补偿记录")
    CommonResult<Long> createCompensation(@RequestParam("contractId") Long contractId,
                                           @RequestParam("errorMsg") String errorMsg);

}
