package cn.iocoder.yudao.module.crm.service.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerProjectFilingPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerProjectFilingSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerProjectFilingDO;
import jakarta.validation.Valid;

public interface CrmDealerProjectFilingService {

    Long createFiling(@Valid CrmDealerProjectFilingSaveReqVO createReqVO);

    void updateFiling(@Valid CrmDealerProjectFilingSaveReqVO updateReqVO);

    void deleteFiling(Long id);

    CrmDealerProjectFilingDO getFiling(Long id);

    PageResult<CrmDealerProjectFilingDO> getFilingPage(CrmDealerProjectFilingPageReqVO pageReqVO);
}
