package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock.CrmChannelStockPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelStockDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 渠道库存 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmChannelStockMapper extends BaseMapperX<CrmChannelStockDO> {

    default PageResult<CrmChannelStockDO> selectPage(CrmChannelStockPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmChannelStockDO>()
                .eqIfPresent(CrmChannelStockDO::getChannelId, reqVO.getChannelId())
                .likeIfPresent(CrmChannelStockDO::getChannelName, reqVO.getChannelName())
                .eqIfPresent(CrmChannelStockDO::getProductId, reqVO.getProductId())
                .likeIfPresent(CrmChannelStockDO::getProductName, reqVO.getProductName())
                .likeIfPresent(CrmChannelStockDO::getProductNo, reqVO.getProductNo())
                .likeIfPresent(CrmChannelStockDO::getBatchNo, reqVO.getBatchNo())
                .orderByDesc(CrmChannelStockDO::getId));
    }

    default List<CrmChannelStockDO> selectListByChannelId(Long channelId) {
        return selectList(CrmChannelStockDO::getChannelId, channelId);
    }

    default CrmChannelStockDO selectByChannelIdAndProductId(Long channelId, Long productId) {
        return selectOne(new LambdaQueryWrapperX<CrmChannelStockDO>()
                .eq(CrmChannelStockDO::getChannelId, channelId)
                .eq(CrmChannelStockDO::getProductId, productId));
    }

}
