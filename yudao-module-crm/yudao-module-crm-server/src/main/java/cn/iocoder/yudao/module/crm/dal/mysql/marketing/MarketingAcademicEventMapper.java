package cn.iocoder.yudao.module.crm.dal.mysql.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingAcademicEventDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingAcademicEventMapper extends BaseMapperX<MarketingAcademicEventDO> {

    default PageResult<MarketingAcademicEventDO> selectPage(MarketingAcademicEventPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MarketingAcademicEventDO>()
                .likeIfPresent(MarketingAcademicEventDO::getName, reqVO.getName())
                .eqIfPresent(MarketingAcademicEventDO::getEventType, reqVO.getEventType())
                .eqIfPresent(MarketingAcademicEventDO::getStatus, reqVO.getStatus())
                .orderByDesc(MarketingAcademicEventDO::getId));
    }

}
