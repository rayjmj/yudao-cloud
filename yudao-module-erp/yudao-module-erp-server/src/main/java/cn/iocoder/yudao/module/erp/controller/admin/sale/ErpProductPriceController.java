package cn.iocoder.yudao.module.erp.controller.admin.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPricePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPriceRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPriceSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpProductPriceDO;
import cn.iocoder.yudao.module.erp.service.sale.ErpProductPriceService;
import cn.iocoder.yudao.module.erp.service.product.ErpProductPricingEngineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import java.math.BigDecimal;

@Tag(name = "管理后台 - ERP 产品价目管理")
@RestController
@RequestMapping("/erp/product-price")
@Validated
public class ErpProductPriceController {

    @Resource
    private ErpProductPriceService productPriceService;
    @Resource
    private ErpProductPricingEngineService pricingEngineService;

    @PostMapping("/create")
    @Operation(summary = "创建产品价目")
    @PreAuthorize("@ss.hasPermission('erp:product-price:create')")
    public CommonResult<Long> createProductPrice(@Valid @RequestBody ErpProductPriceSaveReqVO createReqVO) {
        return success(productPriceService.createProductPrice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新产品价目")
    @PreAuthorize("@ss.hasPermission('erp:product-price:update')")
    public CommonResult<Boolean> updateProductPrice(@Valid @RequestBody ErpProductPriceSaveReqVO updateReqVO) {
        productPriceService.updateProductPrice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除产品价目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:product-price:delete')")
    public CommonResult<Boolean> deleteProductPrice(@RequestParam("id") Long id) {
        productPriceService.deleteProductPrice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得产品价目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:product-price:query')")
    public CommonResult<ErpProductPriceRespVO> getProductPrice(@RequestParam("id") Long id) {
        ErpProductPriceDO price = productPriceService.getProductPrice(id);
        return success(BeanUtils.toBean(price, ErpProductPriceRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得产品价目分页")
    @PreAuthorize("@ss.hasPermission('erp:product-price:query')")
    public CommonResult<PageResult<ErpProductPriceRespVO>> getProductPricePage(@Valid ErpProductPricePageReqVO pageReqVO) {
        PageResult<ErpProductPriceDO> pageResult = productPriceService.getProductPricePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpProductPriceRespVO.class));
    }

    @GetMapping("/best-price")
    @Operation(summary = "获取产品最优价格（智能定价引擎）")
    @PreAuthorize("@ss.hasPermission('erp:product-price:query')")
    public CommonResult<BigDecimal> getBestPrice(@RequestParam("productId") Long productId,
                                                  @RequestParam(value = "customerId", required = false) Long customerId,
                                                  @RequestParam(value = "customerLevel", required = false) Integer customerLevel,
                                                  @RequestParam(value = "quantity", required = false) BigDecimal quantity) {
        BigDecimal bestPrice = pricingEngineService.getBestPrice(productId, customerId, customerLevel, quantity);
        return success(bestPrice);
    }

}
