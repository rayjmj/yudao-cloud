package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceRegistrationCertDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * CRM 注册证管理 Service 接口
 *
 * @author yudao
 */
public interface ComplianceRegistrationCertService {

    /**
     * 创建注册证
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createRegistrationCert(@Valid ComplianceRegistrationCertSaveReqVO createReqVO);

    /**
     * 更新注册证
     *
     * @param updateReqVO 更新信息
     */
    void updateRegistrationCert(@Valid ComplianceRegistrationCertSaveReqVO updateReqVO);

    /**
     * 删除注册证
     *
     * @param id 编号
     */
    void deleteRegistrationCert(Long id);

    /**
     * 获得注册证
     *
     * @param id 编号
     * @return 注册证
     */
    ComplianceRegistrationCertDO getRegistrationCert(Long id);

    /**
     * 获得注册证分页
     *
     * @param pageReqVO 分页查询
     * @return 注册证分页
     */
    PageResult<ComplianceRegistrationCertDO> getRegistrationCertPage(ComplianceRegistrationCertPageReqVO pageReqVO);

    /**
     * 获得产品关联的注册证列表
     *
     * @param productId 产品编号
     * @return 注册证列表
     */
    List<ComplianceRegistrationCertDO> getRegistrationCertListByProductId(Long productId);

}
