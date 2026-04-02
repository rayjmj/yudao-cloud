package cn.iocoder.yudao.module.erp.service.finance;

import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountingDimensionValueDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpAccountingDimensionMapper;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpAccountingDimensionValueMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erp.enums.ErrorCodeConstants.*;

/**
 * ERP 会计维度 Service 实现
 */
@Service
@Validated
public class ErpAccountingDimensionServiceImpl implements ErpAccountingDimensionService {

    @Resource
    private ErpAccountingDimensionMapper dimensionMapper;
    @Resource
    private ErpAccountingDimensionValueMapper dimensionValueMapper;

    @Override
    public Long createDimension(ErpAccountingDimensionDO createReq) {
        dimensionMapper.insert(createReq);
        return createReq.getId();
    }

    @Override
    public void updateDimension(ErpAccountingDimensionDO updateReq) {
        validateDimensionExists(updateReq.getId());
        dimensionMapper.updateById(updateReq);
    }

    @Override
    public void deleteDimension(Long id) {
        validateDimensionExists(id);
        dimensionMapper.deleteById(id);
    }

    @Override
    public ErpAccountingDimensionDO getDimension(Long id) {
        return dimensionMapper.selectById(id);
    }

    @Override
    public List<ErpAccountingDimensionDO> getSimpleList() {
        return dimensionMapper.selectSimpleList();
    }

    @Override
    public Long createDimensionValue(ErpAccountingDimensionValueDO createReq) {
        dimensionValueMapper.insert(createReq);
        return createReq.getId();
    }

    @Override
    public void updateDimensionValue(ErpAccountingDimensionValueDO updateReq) {
        validateDimensionValueExists(updateReq.getId());
        dimensionValueMapper.updateById(updateReq);
    }

    @Override
    public void deleteDimensionValue(Long id) {
        validateDimensionValueExists(id);
        dimensionValueMapper.deleteById(id);
    }

    @Override
    public List<ErpAccountingDimensionValueDO> getDimensionValueList(Long dimensionId) {
        return dimensionValueMapper.selectListByDimensionId(dimensionId);
    }

    private void validateDimensionExists(Long id) {
        if (id == null || dimensionMapper.selectById(id) == null) {
            throw exception(ACCOUNTING_DIMENSION_NOT_EXISTS);
        }
    }

    private void validateDimensionValueExists(Long id) {
        if (id == null || dimensionValueMapper.selectById(id) == null) {
            throw exception(ACCOUNTING_DIMENSION_VALUE_NOT_EXISTS);
        }
    }

}
