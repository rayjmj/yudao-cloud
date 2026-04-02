package cn.iocoder.yudao.module.crm.dal.mysql.marketing;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingEventParticipantDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MarketingEventParticipantMapper extends BaseMapperX<MarketingEventParticipantDO> {

    default List<MarketingEventParticipantDO> selectListByEventId(Long eventId) {
        return selectList(new LambdaQueryWrapperX<MarketingEventParticipantDO>()
                .eq(MarketingEventParticipantDO::getEventId, eventId)
                .orderByDesc(MarketingEventParticipantDO::getId));
    }

    default void deleteByEventId(Long eventId) {
        delete(new LambdaQueryWrapperX<MarketingEventParticipantDO>()
                .eq(MarketingEventParticipantDO::getEventId, eventId));
    }

}
