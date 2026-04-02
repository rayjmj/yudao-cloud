package cn.iocoder.yudao.module.crm.dal.mysql.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingTrainingPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingTrainingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingTrainingMapper extends BaseMapperX<MarketingTrainingDO> {

    default PageResult<MarketingTrainingDO> selectPage(MarketingTrainingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MarketingTrainingDO>()
                .likeIfPresent(MarketingTrainingDO::getName, reqVO.getName())
                .eqIfPresent(MarketingTrainingDO::getTrainingType, reqVO.getTrainingType())
                .orderByDesc(MarketingTrainingDO::getId));
    }

}
