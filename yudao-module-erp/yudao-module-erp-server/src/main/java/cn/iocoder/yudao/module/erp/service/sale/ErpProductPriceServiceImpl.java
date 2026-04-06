package cn.iocoder.yudao.module.erp.service.sale;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPricePageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPriceSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpPriceChangeLogDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpProductPriceDO;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpPriceChangeLogMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.sale.ErpProductPriceMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.PRODUCT_PRICE_NOT_EXISTS;

@Service
@Validated
public class ErpProductPriceServiceImpl implements ErpProductPriceService {

    @Resource
    private ErpProductPriceMapper productPriceMapper;

    @Resource
    private ErpPriceChangeLogMapper priceChangeLogMapper;

    @Override
    public Long createProductPrice(ErpProductPriceSaveReqVO createReqVO) {
        ErpProductPriceDO price = BeanUtils.toBean(createReqVO, ErpProductPriceDO.class);
        productPriceMapper.insert(price);
        return price.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProductPrice(ErpProductPriceSaveReqVO updateReqVO) {
        ErpProductPriceDO oldPrice = validateProductPriceExists(updateReqVO.getId());
        // 记录调价日志
        if (updateReqVO.getPrice() != null && oldPrice.getPrice() != null
                && updateReqVO.getPrice().compareTo(oldPrice.getPrice()) != 0) {
            ErpPriceChangeLogDO log = ErpPriceChangeLogDO.builder()
                    .productPriceId(oldPrice.getId())
                    .productId(oldPrice.getProductId())
                    .priceType(oldPrice.getPriceType())
                    .oldPrice(oldPrice.getPrice())
                    .newPrice(updateReqVO.getPrice())
                    .operatorId(getLoginUserId())
                    .changeTime(LocalDateTime.now())
                    .build();
            priceChangeLogMapper.insert(log);
        }
        ErpProductPriceDO updateObj = BeanUtils.toBean(updateReqVO, ErpProductPriceDO.class);
        productPriceMapper.updateById(updateObj);
    }

    @Override
    public void deleteProductPrice(Long id) {
        validateProductPriceExists(id);
        productPriceMapper.deleteById(id);
    }

    @Override
    public ErpProductPriceDO getProductPrice(Long id) {
        return productPriceMapper.selectById(id);
    }

    @Override
    public PageResult<ErpProductPriceDO> getProductPricePage(ErpProductPricePageReqVO pageReqVO) {
        return productPriceMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ErpProductPriceDO> getProductPriceListByProductId(Long productId) {
        return productPriceMapper.selectListByProductId(productId);
    }

    private ErpProductPriceDO validateProductPriceExists(Long id) {
        ErpProductPriceDO price = productPriceMapper.selectById(id);
        if (price == null) {
            throw exception(PRODUCT_PRICE_NOT_EXISTS);
        }
        return price;
    }

    @Override
    public void updateProductPriceStatus(Long id, Integer status) {
        validateProductPriceExists(id);
        ErpProductPriceDO updateObj = new ErpProductPriceDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        productPriceMapper.updateById(updateObj);
    }

}
