package cn.iocoder.yudao.module.erp.service.sale;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPricePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPriceSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpProductPriceDO;
import jakarta.validation.Valid;

import java.util.List;

public interface ErpProductPriceService {

    Long createProductPrice(@Valid ErpProductPriceSaveReqVO createReqVO);

    void updateProductPrice(@Valid ErpProductPriceSaveReqVO updateReqVO);

    void deleteProductPrice(Long id);

    ErpProductPriceDO getProductPrice(Long id);

    PageResult<ErpProductPriceDO> getProductPricePage(ErpProductPricePageReqVO pageReqVO);

    List<ErpProductPriceDO> getProductPriceListByProductId(Long productId);

}
