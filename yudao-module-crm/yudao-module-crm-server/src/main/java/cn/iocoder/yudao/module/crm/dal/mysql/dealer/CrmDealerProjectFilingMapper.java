package cn.iocoder.yudao.module.crm.dal.mysql.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerProjectFilingPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerProjectFilingDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CrmDealerProjectFilingMapper extends BaseMapperX<CrmDealerProjectFilingDO> {

    default PageResult<CrmDealerProjectFilingDO> selectPage(CrmDealerProjectFilingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CrmDealerProjectFilingDO>()
                .eqIfPresent(CrmDealerProjectFilingDO::getDealerId, reqVO.getDealerId())
                .eqIfPresent(CrmDealerProjectFilingDO::getStatus, reqVO.getStatus())
                .orderByDesc(CrmDealerProjectFilingDO::getId));
    }
}
