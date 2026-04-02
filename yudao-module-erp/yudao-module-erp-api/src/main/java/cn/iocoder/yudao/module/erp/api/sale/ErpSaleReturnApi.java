package cn.iocoder.yudao.module.erp.api.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.sale.dto.ErpSaleReturnCreateReqDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 销售退货")
public interface ErpSaleReturnApi {

    String PREFIX = ApiConstants.PREFIX + "/sale-return";

    @PostMapping(PREFIX + "/create-from-complaint")
    @Operation(summary = "从投诉单创建销售退货单")
    CommonResult<Long> createSaleReturnFromComplaint(@Valid @RequestBody ErpSaleReturnCreateReqDTO reqDTO);

}
