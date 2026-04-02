package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaCertificateDO;

public interface OaCertificateService {
    Long createCertificate(OaCertificateDO certificate);
    void updateCertificate(OaCertificateDO certificate);
    void deleteCertificate(Long id);
    OaCertificateDO getCertificate(Long id);
    PageResult<OaCertificateDO> getCertificatePage(Integer pageNo, Integer pageSize, String certificateName, Integer status);
}
