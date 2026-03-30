package cn.iocoder.yudao.module.erp.service.finance;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpCostCenterDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpCostCenterMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

@Service
@Validated
public class ErpCostCenterServiceImpl implements ErpCostCenterService {

    @Resource
    private ErpCostCenterMapper costCenterMapper;

    @Override
    public Long createCostCenter(ErpCostCenterDO costCenter) {
        if (StrUtil.isNotBlank(costCenter.getCode())) {
            ErpCostCenterDO existing = costCenterMapper.selectByCode(costCenter.getCode());
            if (existing != null) {
                throw exception(COST_CENTER_CODE_DUPLICATE, costCenter.getCode());
            }
        }
        if (costCenter.getStatus() == null) costCenter.setStatus(0);
        if (costCenter.getSort() == null) costCenter.setSort(0);
        if (costCenter.getParentId() == null) costCenter.setParentId(0L);
        costCenterMapper.insert(costCenter);
        return costCenter.getId();
    }

    @Override
    public void updateCostCenter(ErpCostCenterDO costCenter) {
        if (costCenterMapper.selectById(costCenter.getId()) == null) {
            throw exception(COST_CENTER_NOT_EXISTS);
        }
        if (StrUtil.isNotBlank(costCenter.getCode())) {
            ErpCostCenterDO existing = costCenterMapper.selectByCode(costCenter.getCode());
            if (existing != null && !existing.getId().equals(costCenter.getId())) {
                throw exception(COST_CENTER_CODE_DUPLICATE, costCenter.getCode());
            }
        }
        costCenterMapper.updateById(costCenter);
    }

    @Override
    public void deleteCostCenter(Long id) {
        if (costCenterMapper.selectById(id) == null) {
            throw exception(COST_CENTER_NOT_EXISTS);
        }
        if (costCenterMapper.selectCountByParentId(id) > 0) {
            throw exception(COST_CENTER_HAS_CHILDREN);
        }
        costCenterMapper.deleteById(id);
    }

    @Override
    public ErpCostCenterDO getCostCenter(Long id) {
        return costCenterMapper.selectById(id);
    }

    @Override
    public List<ErpCostCenterDO> getCostCenterList(Integer status) {
        return costCenterMapper.selectListByStatus(status);
    }

    @Override
    public List<ErpCostCenterDO> getCostCenterSimpleList() {
        return costCenterMapper.selectListByStatus(0);
    }

}
