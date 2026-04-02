package cn.iocoder.yudao.module.crm.dal.mysql.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoRecordDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MarketingDemoRecordMapper extends BaseMapperX<MarketingDemoRecordDO> {

    default PageResult<MarketingDemoRecordDO> selectPage(MarketingDemoRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MarketingDemoRecordDO>()
                .eqIfPresent(MarketingDemoRecordDO::getDemoStockId, reqVO.getDemoStockId())
                .eqIfPresent(MarketingDemoRecordDO::getCustomerId, reqVO.getCustomerId())
                .eqIfPresent(MarketingDemoRecordDO::getStatus, reqVO.getStatus())
                .orderByDesc(MarketingDemoRecordDO::getId));
    }

}
