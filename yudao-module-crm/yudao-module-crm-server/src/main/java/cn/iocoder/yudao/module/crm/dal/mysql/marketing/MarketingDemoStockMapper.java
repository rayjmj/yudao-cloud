package cn.iocoder.yudao.module.crm.dal.mysql.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoStockDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingDemoStockMapper extends BaseMapperX<MarketingDemoStockDO> {

    default PageResult<MarketingDemoStockDO> selectPage(MarketingDemoStockPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MarketingDemoStockDO>()
                .eqIfPresent(MarketingDemoStockDO::getProductId, reqVO.getProductId())
                .eqIfPresent(MarketingDemoStockDO::getLocationType, reqVO.getLocationType())
                .eqIfPresent(MarketingDemoStockDO::getCustomerId, reqVO.getCustomerId())
                .orderByDesc(MarketingDemoStockDO::getId));
    }

}
