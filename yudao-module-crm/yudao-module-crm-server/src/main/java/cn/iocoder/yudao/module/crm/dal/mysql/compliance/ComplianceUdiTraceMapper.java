package cn.iocoder.yudao.module.crm.dal.mysql.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTracePageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceUdiTraceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM UDI 追溯 Mapper
 *
 * @author yudao
 */
@Mapper
public interface ComplianceUdiTraceMapper extends BaseMapperX<ComplianceUdiTraceDO> {

    default ComplianceUdiTraceDO selectByUdiCode(String udiCode) {
        return selectOne(ComplianceUdiTraceDO::getUdiCode, udiCode);
    }

    default PageResult<ComplianceUdiTraceDO> selectPage(ComplianceUdiTracePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ComplianceUdiTraceDO>()
                .eqIfPresent(ComplianceUdiTraceDO::getProductId, reqVO.getProductId())
                .likeIfPresent(ComplianceUdiTraceDO::getUdiCode, reqVO.getUdiCode())
                .likeIfPresent(ComplianceUdiTraceDO::getBatchNo, reqVO.getBatchNo())
                .eqIfPresent(ComplianceUdiTraceDO::getTraceStatus, reqVO.getTraceStatus())
                .eqIfPresent(ComplianceUdiTraceDO::getCustomerId, reqVO.getCustomerId())
                .orderByDesc(ComplianceUdiTraceDO::getId));
    }

    default List<ComplianceUdiTraceDO> selectListByBatchNo(String batchNo) {
        return selectList(ComplianceUdiTraceDO::getBatchNo, batchNo);
    }

}
