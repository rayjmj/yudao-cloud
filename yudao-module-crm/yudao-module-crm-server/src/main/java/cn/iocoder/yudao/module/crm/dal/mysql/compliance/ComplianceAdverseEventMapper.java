package cn.iocoder.yudao.module.crm.dal.mysql.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceAdverseEventDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * CRM 不良事件 Mapper
 *
 * @author yudao
 */
@Mapper
public interface ComplianceAdverseEventMapper extends BaseMapperX<ComplianceAdverseEventDO> {

    default ComplianceAdverseEventDO selectByEventNo(String eventNo) {
        return selectOne(ComplianceAdverseEventDO::getEventNo, eventNo);
    }

    default PageResult<ComplianceAdverseEventDO> selectPage(ComplianceAdverseEventPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ComplianceAdverseEventDO>()
                .eqIfPresent(ComplianceAdverseEventDO::getProductId, reqVO.getProductId())
                .eqIfPresent(ComplianceAdverseEventDO::getSeverity, reqVO.getSeverity())
                .eqIfPresent(ComplianceAdverseEventDO::getSourceType, reqVO.getSourceType())
                .likeIfPresent(ComplianceAdverseEventDO::getBatchNo, reqVO.getBatchNo())
                .likeIfPresent(ComplianceAdverseEventDO::getEventNo, reqVO.getEventNo())
                .orderByDesc(ComplianceAdverseEventDO::getId));
    }

}
