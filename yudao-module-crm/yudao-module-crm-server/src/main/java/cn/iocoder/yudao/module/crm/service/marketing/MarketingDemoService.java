package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockSaveReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoStockDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoRecordDO;
import jakarta.validation.Valid;

public interface MarketingDemoService {

    Long createDemoStock(@Valid MarketingDemoStockSaveReqVO createReqVO);

    void updateDemoStock(@Valid MarketingDemoStockSaveReqVO updateReqVO);

    void deleteDemoStock(Long id);

    MarketingDemoStockDO getDemoStock(Long id);

    PageResult<MarketingDemoStockDO> getDemoStockPage(MarketingDemoStockPageReqVO pageReqVO);

    Long createDemoRecord(@Valid MarketingDemoRecordSaveReqVO createReqVO);

    void updateDemoRecord(@Valid MarketingDemoRecordSaveReqVO updateReqVO);

    void deleteDemoRecord(Long id);

    MarketingDemoRecordDO getDemoRecord(Long id);

    PageResult<MarketingDemoRecordDO> getDemoRecordPage(MarketingDemoRecordPageReqVO pageReqVO);

}
