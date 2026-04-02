package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaCertificateDO;
import cn.iocoder.yudao.module.system.dal.mysql.oa.OaCertificateMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class OaCertificateServiceImpl implements OaCertificateService {
    @Resource
    private OaCertificateMapper certificateMapper;

    @Override
    public Long createCertificate(OaCertificateDO certificate) {
        certificateMapper.insert(certificate);
        return certificate.getId();
    }

    @Override
    public void updateCertificate(OaCertificateDO certificate) {
        if (certificateMapper.selectById(certificate.getId()) == null) throw exception(OA_CERTIFICATE_NOT_EXISTS);
        certificateMapper.updateById(certificate);
    }

    @Override
    public void deleteCertificate(Long id) {
        if (certificateMapper.selectById(id) == null) throw exception(OA_CERTIFICATE_NOT_EXISTS);
        certificateMapper.deleteById(id);
    }

    @Override
    public OaCertificateDO getCertificate(Long id) {
        return certificateMapper.selectById(id);
    }

    @Override
    public PageResult<OaCertificateDO> getCertificatePage(Integer pageNo, Integer pageSize, String certificateName, Integer status) {
        return certificateMapper.selectPage(pageNo, pageSize, certificateName, status);
    }
}
