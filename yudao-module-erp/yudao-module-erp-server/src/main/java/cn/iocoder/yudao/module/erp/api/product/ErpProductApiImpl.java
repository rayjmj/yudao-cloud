package cn.iocoder.yudao.module.erp.api.product;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.api.product.dto.ErpProductRespDTO;
import cn.iocoder.yudao.module.erp.dal.dataobject.product.ErpProductDO;
import cn.iocoder.yudao.module.erp.service.product.ErpProductService;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController // 提供 RESTful API 接口，给 Feign 调用
@Validated
public class ErpProductApiImpl implements ErpProductApi {

    @Resource
    private ErpProductService productService;
    @Resource
    private ErpStockService stockService;

    @Override
    public CommonResult<ErpProductRespDTO> getProduct(Long id) {
        ErpProductDO product = productService.getProduct(id);
        return success(BeanUtils.toBean(product, ErpProductRespDTO.class));
    }

    @Override
    public CommonResult<List<ErpProductRespDTO>> getProductList(Collection<Long> ids) {
        List<ErpProductDO> products = productService.validProductList(ids);
        return success(BeanUtils.toBean(products, ErpProductRespDTO.class));
    }

    @Override
    public CommonResult<BigDecimal> getProductStockCount(Long productId) {
        return success(stockService.getStockCount(productId));
    }

}
