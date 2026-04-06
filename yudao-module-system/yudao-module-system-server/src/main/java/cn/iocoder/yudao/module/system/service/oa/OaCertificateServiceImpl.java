package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaCertificateDO;
import cn.iocoder.yudao.module.system.dal.mysql.oa.OaCertificateMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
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

    @Override
    public void checkAndUpdateCertificateExpiry() {
        LocalDate today = LocalDate.now();
        // 查询所有状态为 0(正常) 或 1(即将到期) 的证照
        List<OaCertificateDO> certificates = certificateMapper.selectList(
                new LambdaQueryWrapperX<OaCertificateDO>()
                        .in(OaCertificateDO::getStatus, Arrays.asList(0, 1)));

        for (OaCertificateDO cert : certificates) {
            if (cert.getExpiryDate() == null) {
                continue;
            }
            if (cert.getExpiryDate().isBefore(today)) {
                // 已过期
                cert.setStatus(2);
                certificateMapper.updateById(cert);
                log.info("[checkAndUpdateCertificateExpiry] 证照 id={} name={} 已过期, expiryDate={}",
                        cert.getId(), cert.getName(), cert.getExpiryDate());
            } else if (cert.getStatus() == 0 && cert.getRemindDays() != null && cert.getRemindDays() > 0) {
                // 即将到期判断: expiryDate - remindDays <= today
                LocalDate remindDate = cert.getExpiryDate().minusDays(cert.getRemindDays());
                if (!remindDate.isAfter(today)) {
                    cert.setStatus(1);
                    certificateMapper.updateById(cert);
                    log.info("[checkAndUpdateCertificateExpiry] 证照 id={} name={} 即将到期, expiryDate={}, remindDays={}",
                            cert.getId(), cert.getName(), cert.getExpiryDate(), cert.getRemindDays());
                }
            }
        }
    }
}
