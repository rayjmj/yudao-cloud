package cn.iocoder.yudao.module.crm.dal.mysql.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceDealerQualificationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 经销商资质 Mapper
 *
 * @author yudao
 */
@Mapper
public interface ComplianceDealerQualificationMapper extends BaseMapperX<ComplianceDealerQualificationDO> {

    default PageResult<ComplianceDealerQualificationDO> selectPage(ComplianceDealerQualificationPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ComplianceDealerQualificationDO>()
                .eqIfPresent(ComplianceDealerQualificationDO::getDealerId, reqVO.getDealerId())
                .eqIfPresent(ComplianceDealerQualificationDO::getQualType, reqVO.getQualType())
                .eqIfPresent(ComplianceDealerQualificationDO::getStatus, reqVO.getStatus())
                .orderByDesc(ComplianceDealerQualificationDO::getId));
    }

    default List<ComplianceDealerQualificationDO> selectListByDealerId(Long dealerId) {
        return selectList(ComplianceDealerQualificationDO::getDealerId, dealerId);
    }

}
