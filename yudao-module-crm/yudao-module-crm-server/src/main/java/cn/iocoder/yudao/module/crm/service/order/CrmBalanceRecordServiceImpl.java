package cn.iocoder.yudao.module.crm.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.balance.CrmBalanceRecordPageReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmBalanceRecordDO;
import cn.iocoder.yudao.module.crm.dal.mysql.order.CrmBalanceRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * CRM 余额流水 Service 实现类
 *
 * @author qoder
 */
@Service
@Validated
@Slf4j
public class CrmBalanceRecordServiceImpl implements CrmBalanceRecordService {

    @Resource
    private CrmBalanceRecordMapper balanceRecordMapper;

    @Override
    public CrmBalanceRecordDO getBalanceRecord(Long id) {
        return balanceRecordMapper.selectById(id);
    }

    @Override
    public List<CrmBalanceRecordDO> getBalanceRecordList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return List.of();
        }
        return balanceRecordMapper.selectBatchIds(ids);
    }

    @Override
    public PageResult<CrmBalanceRecordDO> getBalanceRecordPage(CrmBalanceRecordPageReqVO pageReqVO) {
        return balanceRecordMapper.selectPage(pageReqVO);
    }

    @Override
    public List<CrmBalanceRecordDO> getBalanceRecordListByCustomerId(Long customerId) {
        return balanceRecordMapper.selectListByCustomerId(customerId);
    }

}
