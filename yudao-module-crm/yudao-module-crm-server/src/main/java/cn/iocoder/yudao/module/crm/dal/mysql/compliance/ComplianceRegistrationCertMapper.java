package cn.iocoder.yudao.module.crm.dal.mysql.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceRegistrationCertDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * CRM 注册证管理 Mapper
 *
 * @author yudao
 */
@Mapper
public interface ComplianceRegistrationCertMapper extends BaseMapperX<ComplianceRegistrationCertDO> {

    default ComplianceRegistrationCertDO selectByCertNo(String certNo) {
        return selectOne(ComplianceRegistrationCertDO::getCertNo, certNo);
    }

    default PageResult<ComplianceRegistrationCertDO> selectPage(ComplianceRegistrationCertPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ComplianceRegistrationCertDO>()
                .eqIfPresent(ComplianceRegistrationCertDO::getProductId, reqVO.getProductId())
                .likeIfPresent(ComplianceRegistrationCertDO::getCertNo, reqVO.getCertNo())
                .eqIfPresent(ComplianceRegistrationCertDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ComplianceRegistrationCertDO::getDeviceClass, reqVO.getDeviceClass())
                .orderByDesc(ComplianceRegistrationCertDO::getId));
    }

    default List<ComplianceRegistrationCertDO> selectByProductId(Long productId) {
        return selectList(ComplianceRegistrationCertDO::getProductId, productId);
    }

}
