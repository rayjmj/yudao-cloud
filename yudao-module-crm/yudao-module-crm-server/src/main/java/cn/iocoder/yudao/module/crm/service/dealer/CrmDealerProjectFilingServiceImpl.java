package cn.iocoder.yudao.module.crm.service.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerProjectFilingPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerProjectFilingSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerProjectFilingDO;
import cn.iocoder.yudao.module.crm.dal.mysql.dealer.CrmDealerProjectFilingMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.DEALER_PROJECT_FILING_NOT_EXISTS;

@Service
@Validated
public class CrmDealerProjectFilingServiceImpl implements CrmDealerProjectFilingService {

    @Resource
    private CrmDealerProjectFilingMapper filingMapper;

    @Override
    public Long createFiling(CrmDealerProjectFilingSaveReqVO createReqVO) {
        CrmDealerProjectFilingDO filing = BeanUtils.toBean(createReqVO, CrmDealerProjectFilingDO.class);
        filingMapper.insert(filing);
        return filing.getId();
    }

    @Override
    public void updateFiling(CrmDealerProjectFilingSaveReqVO updateReqVO) {
        validateFilingExists(updateReqVO.getId());
        CrmDealerProjectFilingDO updateObj = BeanUtils.toBean(updateReqVO, CrmDealerProjectFilingDO.class);
        filingMapper.updateById(updateObj);
    }

    @Override
    public void deleteFiling(Long id) {
        validateFilingExists(id);
        filingMapper.deleteById(id);
    }

    private void validateFilingExists(Long id) {
        if (filingMapper.selectById(id) == null) {
            throw exception(DEALER_PROJECT_FILING_NOT_EXISTS);
        }
    }

    @Override
    public CrmDealerProjectFilingDO getFiling(Long id) {
        return filingMapper.selectById(id);
    }

    @Override
    public PageResult<CrmDealerProjectFilingDO> getFilingPage(CrmDealerProjectFilingPageReqVO pageReqVO) {
        return filingMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateFilingStatus(Long id, Integer status) {
        validateFilingExists(id);
        CrmDealerProjectFilingDO update = new CrmDealerProjectFilingDO();
        update.setId(id);
        update.setStatus(status);
        filingMapper.updateById(update);
    }
}
