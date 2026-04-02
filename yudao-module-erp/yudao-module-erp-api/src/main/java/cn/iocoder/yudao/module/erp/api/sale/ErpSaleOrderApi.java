package cn.iocoder.yudao.module.erp.api.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.sale.dto.ErpSaleOrderCreateReqDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 销售订单")
public interface ErpSaleOrderApi {

    String PREFIX = ApiConstants.PREFIX + "/sale-order";

    @PostMapping(PREFIX + "/create")
    @Operation(summary = "创建销售订单（CRM 合同审批通过自动调用）")
    CommonResult<Long> createSaleOrder(@Valid @RequestBody ErpSaleOrderCreateReqDTO createReqDTO);

}
