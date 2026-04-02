package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceRegistrationCertDO;
import cn.iocoder.yudao.module.crm.dal.mysql.compliance.ComplianceRegistrationCertMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 注册证管理 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class ComplianceRegistrationCertServiceImpl implements ComplianceRegistrationCertService {

    @Resource
    private ComplianceRegistrationCertMapper registrationCertMapper;

    @Override
    public Long createRegistrationCert(ComplianceRegistrationCertSaveReqVO createReqVO) {
        // 校验注册证编号唯一性
        validateCertNoDuplicate(null, createReqVO.getCertNo());

        // 插入
        ComplianceRegistrationCertDO cert = BeanUtils.toBean(createReqVO, ComplianceRegistrationCertDO.class);
        registrationCertMapper.insert(cert);
        return cert.getId();
    }

    @Override
    public void updateRegistrationCert(ComplianceRegistrationCertSaveReqVO updateReqVO) {
        // 校验存在
        validateRegistrationCertExists(updateReqVO.getId());
        // 校验注册证编号唯一性
        validateCertNoDuplicate(updateReqVO.getId(), updateReqVO.getCertNo());

        // 更新
        ComplianceRegistrationCertDO updateObj = BeanUtils.toBean(updateReqVO, ComplianceRegistrationCertDO.class);
        registrationCertMapper.updateById(updateObj);
    }

    @Override
    public void deleteRegistrationCert(Long id) {
        // 校验存在
        validateRegistrationCertExists(id);
        // 删除
        registrationCertMapper.deleteById(id);
    }

    @Override
    public ComplianceRegistrationCertDO getRegistrationCert(Long id) {
        return registrationCertMapper.selectById(id);
    }

    @Override
    public PageResult<ComplianceRegistrationCertDO> getRegistrationCertPage(ComplianceRegistrationCertPageReqVO pageReqVO) {
        return registrationCertMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ComplianceRegistrationCertDO> getRegistrationCertListByProductId(Long productId) {
        return registrationCertMapper.selectByProductId(productId);
    }

    private ComplianceRegistrationCertDO validateRegistrationCertExists(Long id) {
        ComplianceRegistrationCertDO cert = registrationCertMapper.selectById(id);
        if (cert == null) {
            throw exception(REGISTRATION_CERT_NOT_EXISTS);
        }
        return cert;
    }

    private void validateCertNoDuplicate(Long id, String certNo) {
        if (certNo == null) {
            return;
        }
        ComplianceRegistrationCertDO cert = registrationCertMapper.selectByCertNo(certNo);
        if (cert == null || cert.getId().equals(id)) {
            return;
        }
        throw exception(REGISTRATION_CERT_NO_DUPLICATE, certNo);
    }

}
