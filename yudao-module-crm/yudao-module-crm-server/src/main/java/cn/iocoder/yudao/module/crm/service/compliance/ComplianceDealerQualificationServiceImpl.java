package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.dealerqualification.ComplianceDealerQualificationSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceDealerQualificationDO;
import cn.iocoder.yudao.module.crm.dal.mysql.compliance.ComplianceDealerQualificationMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 经销商资质 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class ComplianceDealerQualificationServiceImpl implements ComplianceDealerQualificationService {

    @Resource
    private ComplianceDealerQualificationMapper dealerQualificationMapper;

    @Override
    public Long createDealerQualification(ComplianceDealerQualificationSaveReqVO createReqVO) {
        // 插入
        ComplianceDealerQualificationDO qualification = BeanUtils.toBean(createReqVO, ComplianceDealerQualificationDO.class);
        dealerQualificationMapper.insert(qualification);
        return qualification.getId();
    }

    @Override
    public void updateDealerQualification(ComplianceDealerQualificationSaveReqVO updateReqVO) {
        // 校验存在
        validateDealerQualificationExists(updateReqVO.getId());

        // 更新
        ComplianceDealerQualificationDO updateObj = BeanUtils.toBean(updateReqVO, ComplianceDealerQualificationDO.class);
        dealerQualificationMapper.updateById(updateObj);
    }

    @Override
    public void deleteDealerQualification(Long id) {
        // 校验存在
        validateDealerQualificationExists(id);
        // 删除
        dealerQualificationMapper.deleteById(id);
    }

    @Override
    public ComplianceDealerQualificationDO getDealerQualification(Long id) {
        return dealerQualificationMapper.selectById(id);
    }

    @Override
    public PageResult<ComplianceDealerQualificationDO> getDealerQualificationPage(ComplianceDealerQualificationPageReqVO pageReqVO) {
        return dealerQualificationMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ComplianceDealerQualificationDO> getDealerQualificationListByDealerId(Long dealerId) {
        return dealerQualificationMapper.selectListByDealerId(dealerId);
    }

    private ComplianceDealerQualificationDO validateDealerQualificationExists(Long id) {
        ComplianceDealerQualificationDO qualification = dealerQualificationMapper.selectById(id);
        if (qualification == null) {
            throw exception(DEALER_QUALIFICATION_NOT_EXISTS);
        }
        return qualification;
    }

}
