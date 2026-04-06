package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaCertificateDO;

public interface OaCertificateService {
    Long createCertificate(OaCertificateDO certificate);
    void updateCertificate(OaCertificateDO certificate);
    void deleteCertificate(Long id);
    OaCertificateDO getCertificate(Long id);
    PageResult<OaCertificateDO> getCertificatePage(Integer pageNo, Integer pageSize, String certificateName, Integer status);

    /**
     * 检查并更新证照到期状态
     * 扫描所有状态为 0(正常) 或 1(即将到期) 的证照：
     * - 已过期 (expiryDate < 今天) -> status = 2
     * - 即将到期 (expiryDate - remindDays <= 今天 且 status == 0) -> status = 1
     */
    void checkAndUpdateCertificateExpiry();
}
