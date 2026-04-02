package cn.iocoder.yudao.module.erp.api.product;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.module.erp.api.product.dto.ErpProductRespDTO;
import cn.iocoder.yudao.module.erp.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - ERP 产品")
public interface ErpProductApi {

    String PREFIX = ApiConstants.PREFIX + "/product";

    @GetMapping(PREFIX + "/get")
    @Operation(summary = "通过产品编号查询产品")
    @Parameter(name = "id", description = "产品编号", example = "1", required = true)
    CommonResult<ErpProductRespDTO> getProduct(@RequestParam("id") Long id);

    @GetMapping(PREFIX + "/list")
    @Operation(summary = "通过产品编号列表查询产品")
    @Parameter(name = "ids", description = "产品编号列表", example = "1,2", required = true)
    CommonResult<List<ErpProductRespDTO>> getProductList(@RequestParam("ids") Collection<Long> ids);

    /**
     * 获得产品 Map
     *
     * @param ids 产品编号列表
     * @return 产品 Map
     */
    default Map<Long, ErpProductRespDTO> getProductMap(Collection<Long> ids) {
        List<ErpProductRespDTO> products = getProductList(ids).getCheckedData();
        return CollectionUtils.convertMap(products, ErpProductRespDTO::getId);
    }

    @GetMapping(PREFIX + "/get-stock-count")
    @Operation(summary = "查询产品实时库存数量")
    @Parameter(name = "productId", description = "产品编号", example = "1", required = true)
    CommonResult<BigDecimal> getProductStockCount(@RequestParam("productId") Long productId);

}
