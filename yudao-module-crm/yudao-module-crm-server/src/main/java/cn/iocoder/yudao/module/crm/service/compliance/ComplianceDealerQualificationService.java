package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceDealerQualificationDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * CRM 经销商资质 Service 接口
 *
 * @author yudao
 */
public interface ComplianceDealerQualificationService {

    /**
     * 创建经销商资质
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDealerQualification(@Valid ComplianceDealerQualificationSaveReqVO createReqVO);

    /**
     * 更新经销商资质
     *
     * @param updateReqVO 更新信息
     */
    void updateDealerQualification(@Valid ComplianceDealerQualificationSaveReqVO updateReqVO);

    /**
     * 删除经销商资质
     *
     * @param id 编号
     */
    void deleteDealerQualification(Long id);

    /**
     * 获得经销商资质
     *
     * @param id 编号
     * @return 经销商资质
     */
    ComplianceDealerQualificationDO getDealerQualification(Long id);

    /**
     * 获得经销商资质分页
     *
     * @param pageReqVO 分页查询
     * @return 经销商资质分页
     */
    PageResult<ComplianceDealerQualificationDO> getDealerQualificationPage(ComplianceDealerQualificationPageReqVO pageReqVO);

    /**
     * 获得经销商的资质列表
     *
     * @param dealerId 经销商编号
     * @return 经销商资质列表
     */
    List<ComplianceDealerQualificationDO> getDealerQualificationListByDealerId(Long dealerId);

}
