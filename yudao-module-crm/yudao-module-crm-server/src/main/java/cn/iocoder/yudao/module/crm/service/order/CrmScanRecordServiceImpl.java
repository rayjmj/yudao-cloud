package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.scan.CrmScanRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmScanRecordDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmScanRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * CRM 扫码记录 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmScanRecordServiceImpl implements CrmScanRecordService {

    @Resource
    private CrmScanRecordMapper scanRecordMapper;

    @Override
    public CrmScanRecordDO getScanRecord(Long id) {
        return scanRecordMapper.selectById(id);
    }

    @Override
    public List<CrmScanRecordDO> getScanRecordList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return scanRecordMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmScanRecordDO> getScanRecordPage(CrmScanRecordPageReqVO pageReqVO) {
        return scanRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmScanRecordDO> getScanRecordListByProductId(Long productId) {
        return scanRecordMapper.selectListByProductId(productId);
    }

}
