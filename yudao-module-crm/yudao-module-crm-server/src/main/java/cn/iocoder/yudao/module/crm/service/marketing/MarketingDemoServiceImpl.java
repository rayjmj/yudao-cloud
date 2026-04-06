package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordSaveReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoRecordDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoStockDO;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingDemoRecordMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingDemoStockMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.DEMO_STOCK_NOT_EXISTS;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.DEMO_RECORD_NOT_EXISTS;

@Service
@Validated
public class MarketingDemoServiceImpl implements MarketingDemoService {

    @Resource
    private MarketingDemoStockMapper demoStockMapper;

    @Resource
    private MarketingDemoRecordMapper demoRecordMapper;

    @Override
    public Long createDemoStock(MarketingDemoStockSaveReqVO createReqVO) {
        MarketingDemoStockDO stock = BeanUtils.toBean(createReqVO, MarketingDemoStockDO.class);
        demoStockMapper.insert(stock);
        return stock.getId();
    }

    @Override
    public void updateDemoStock(MarketingDemoStockSaveReqVO updateReqVO) {
        if (demoStockMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(DEMO_STOCK_NOT_EXISTS);
        }
        MarketingDemoStockDO stock = BeanUtils.toBean(updateReqVO, MarketingDemoStockDO.class);
        demoStockMapper.updateById(stock);
    }

    @Override
    public void deleteDemoStock(Long id) {
        if (demoStockMapper.selectById(id) == null) {
            throw exception(DEMO_STOCK_NOT_EXISTS);
        }
        demoStockMapper.deleteById(id);
    }

    @Override
    public MarketingDemoStockDO getDemoStock(Long id) {
        return demoStockMapper.selectById(id);
    }

    @Override
    public PageResult<MarketingDemoStockDO> getDemoStockPage(MarketingDemoStockPageReqVO pageReqVO) {
        return demoStockMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDemoRecord(MarketingDemoRecordSaveReqVO createReqVO) {
        MarketingDemoRecordDO record = BeanUtils.toBean(createReqVO, MarketingDemoRecordDO.class);
        demoRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateDemoRecord(MarketingDemoRecordSaveReqVO updateReqVO) {
        if (demoRecordMapper.selectById(updateReqVO.getId()) == null) {
            throw exception(DEMO_RECORD_NOT_EXISTS);
        }
        MarketingDemoRecordDO record = BeanUtils.toBean(updateReqVO, MarketingDemoRecordDO.class);
        demoRecordMapper.updateById(record);
    }

    @Override
    public void deleteDemoRecord(Long id) {
        if (demoRecordMapper.selectById(id) == null) {
            throw exception(DEMO_RECORD_NOT_EXISTS);
        }
        demoRecordMapper.deleteById(id);
    }

    @Override
    public MarketingDemoRecordDO getDemoRecord(Long id) {
        return demoRecordMapper.selectById(id);
    }

    @Override
    public PageResult<MarketingDemoRecordDO> getDemoRecordPage(MarketingDemoRecordPageReqVO pageReqVO) {
        return demoRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateDemoRecordStatus(Long id, Integer status) {
        if (demoRecordMapper.selectById(id) == null) {
            throw exception(DEMO_RECORD_NOT_EXISTS);
        }
        MarketingDemoRecordDO updateObj = new MarketingDemoRecordDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        demoRecordMapper.updateById(updateObj);
    }

}
