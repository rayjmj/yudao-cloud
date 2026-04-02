package cn.iocoder.yudao.module.erp.dal.mysql.sale;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.price.ErpProductPricePageReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpProductPriceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ErpProductPriceMapper extends BaseMapperX<ErpProductPriceDO> {

    default PageResult<ErpProductPriceDO> selectPage(ErpProductPricePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpProductPriceDO>()
                .eqIfPresent(ErpProductPriceDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ErpProductPriceDO::getPriceType, reqVO.getPriceType())
                .eqIfPresent(ErpProductPriceDO::getStatus, reqVO.getStatus())
                .orderByDesc(ErpProductPriceDO::getId));
    }

    default List<ErpProductPriceDO> selectListByProductId(Long productId) {
        return selectList(ErpProductPriceDO::getProductId, productId);
    }

}
