package cn.iocoder.yudao.module.crm.dal.mysql.order;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound.CrmChannelInboundPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelInboundDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 渠道入库 Mapper
 *
 * @author qoder
 */
@Mapper
public interface CrmChannelInboundMapper extends BaseMapperX<CrmChannelInboundDO> {

    default CrmChannelInboundDO selectByInboundNo(String inboundNo) {
        return selectOne(CrmChannelInboundDO::getInboundNo, inboundNo);
    }

    default PageResult<CrmChannelInboundDO> selectPage(CrmChannelInboundPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmChannelInboundDO>()
                .likeIfPresent(CrmChannelInboundDO::getInboundNo, reqVO.getInboundNo())
                .eqIfPresent(CrmChannelInboundDO::getChannelId, reqVO.getChannelId())
                .likeIfPresent(CrmChannelInboundDO::getChannelName, reqVO.getChannelName())
                .eqIfPresent(CrmChannelInboundDO::getInboundType, reqVO.getInboundType())
                .eqIfPresent(CrmChannelInboundDO::getStatus, reqVO.getStatus())
                .likeIfPresent(CrmChannelInboundDO::getProductName, reqVO.getProductName())
                .betweenIfPresent(CrmChannelInboundDO::getInboundDate, reqVO.getInboundDate())
                .betweenIfPresent(CrmChannelInboundDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CrmChannelInboundDO::getId));
    }

    default List<CrmChannelInboundDO> selectListByChannelId(Long channelId) {
        return selectList(CrmChannelInboundDO::getChannelId, channelId);
    }

}
