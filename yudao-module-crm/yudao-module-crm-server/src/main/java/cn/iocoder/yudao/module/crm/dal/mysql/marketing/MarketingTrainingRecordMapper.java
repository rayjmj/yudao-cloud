package cn.iocoder.yudao.module.crm.dal.mysql.marketing;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface MarketingTrainingRecordMapper extends BaseMapperX<MarketingTrainingRecordDO> {

    default List<MarketingTrainingRecordDO> selectListByTrainingId(Long trainingId) {
        return selectList(new LambdaQueryWrapperX<MarketingTrainingRecordDO>()
                .eq(MarketingTrainingRecordDO::getTrainingId, trainingId)
                .orderByDesc(MarketingTrainingRecordDO::getId));
    }

    default void deleteByTrainingId(Long trainingId) {
        delete(new LambdaQueryWrapperX<MarketingTrainingRecordDO>()
                .eq(MarketingTrainingRecordDO::getTrainingId, trainingId));
    }

}
