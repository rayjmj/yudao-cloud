package cn.iocoder.yudao.module.erp.api.stock;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.stock.dto.ErpStockRespDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 库存")
public interface ErpStockApi {

    String PREFIX = ApiConstants.PREFIX + "/stock";

    @GetMapping(PREFIX + "/get-count")
    @Operation(summary = "查询产品库存数量")
    @Parameter(name = "productId", description = "产品编号", example = "1", required = true)
    CommonResult<BigDecimal> getStockCount(@RequestParam("productId") Long productId);

    @GetMapping(PREFIX + "/list-by-product")
    @Operation(summary = "查询产品各仓库库存明细")
    @Parameter(name = "productId", description = "产品编号", example = "1", required = true)
    CommonResult<List<ErpStockRespDTO>> getStockListByProduct(@RequestParam("productId") Long productId);

}
