package cn.iocoder.yudao.module.crm.dal.mysql.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CrmDealerMapper extends BaseMapperX<CrmDealerDO> {

    default PageResult<CrmDealerDO> selectPage(CrmDealerPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmDealerDO>()
                .likeIfPresent(CrmDealerDO::getName, reqVO.getName())
                .eqIfPresent(CrmDealerDO::getLevel, reqVO.getLevel())
                .eqIfPresent(CrmDealerDO::getStatus, reqVO.getStatus())
                .orderByDesc(CrmDealerDO::getId));
    }
}
