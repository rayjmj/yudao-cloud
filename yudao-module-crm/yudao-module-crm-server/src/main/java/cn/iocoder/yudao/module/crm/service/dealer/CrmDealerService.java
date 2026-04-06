package cn.iocoder.yudao.module.crm.service.dealer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerDO;
import jakarta.validation.Valid;

public interface CrmDealerService {

    Long createDealer(@Valid CrmDealerSaveReqVO createReqVO);

    void updateDealer(@Valid CrmDealerSaveReqVO updateReqVO);

    void deleteDealer(Long id);

    CrmDealerDO getDealer(Long id);

    PageResult<CrmDealerDO> getDealerPage(CrmDealerPageReqVO pageReqVO);

    /**
     * 更新经销商准入状态
     * 0-申请中 → 1-已准入 → 2-已冻结 → 3-已淘汰
     *
     * @param id     经销商编号
     * @param status 目标状态
     */
    void updateDealerStatus(Long id, Integer status);
}
