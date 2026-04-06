package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.*;
import cn.iocoder.yudao.module.system.dal.mysql.oa.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
@Slf4j
public class OaFixedAssetServiceImpl implements OaFixedAssetService {
    @Resource
    private OaFixedAssetMapper assetMapper;
    @Resource
    private OaFixedAssetRecordMapper recordMapper;

    @Override
    public Long createAsset(OaFixedAssetDO asset) {
        assetMapper.insert(asset);
        return asset.getId();
    }

    @Override
    public void updateAsset(OaFixedAssetDO asset) {
        if (assetMapper.selectById(asset.getId()) == null) throw exception(OA_FIXED_ASSET_NOT_EXISTS);
        assetMapper.updateById(asset);
    }

    @Override
    public void deleteAsset(Long id) {
        if (assetMapper.selectById(id) == null) throw exception(OA_FIXED_ASSET_NOT_EXISTS);
        assetMapper.deleteById(id);
    }

    @Override
    public OaFixedAssetDO getAsset(Long id) {
        return assetMapper.selectById(id);
    }

    @Override
    public PageResult<OaFixedAssetDO> getAssetPage(Integer pageNo, Integer pageSize, String assetName, Integer status) {
        return assetMapper.selectPage(pageNo, pageSize, assetName, status);
    }

    @Override
    public List<OaFixedAssetRecordDO> getAssetRecordList(Long assetId) {
        return recordMapper.selectListByAssetId(assetId);
    }

    @Override
    public void calculateDepreciation(Long assetId) {
        OaFixedAssetDO asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw exception(OA_FIXED_ASSET_NOT_EXISTS);
        }
        BigDecimal originalValue = asset.getOriginalValue();
        if (originalValue == null || originalValue.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[calculateDepreciation] 资产 id={} 原值为空或为零, 跳过折旧计算", assetId);
            return;
        }
        // 残值 = 原值 * 5%
        BigDecimal residualValue = originalValue.multiply(new BigDecimal("0.05"));
        // 使用年限
        Integer usefulLife = asset.getUsefulLife();
        if (usefulLife == null || usefulLife <= 0) {
            log.warn("[calculateDepreciation] 资产 id={} 使用年限为空或为零, 跳过折旧计算", assetId);
            return;
        }
        // 月折旧额 = (原值 - 残值) / (使用年限 * 12)
        BigDecimal totalMonths = new BigDecimal(usefulLife * 12);
        BigDecimal monthlyDepreciation = originalValue.subtract(residualValue)
                .divide(totalMonths, 2, RoundingMode.HALF_UP);
        // 扣减净值, 不低于 0
        BigDecimal currentNetValue = asset.getNetValue() != null ? asset.getNetValue() : originalValue;
        BigDecimal newNetValue = currentNetValue.subtract(monthlyDepreciation);
        if (newNetValue.compareTo(BigDecimal.ZERO) < 0) {
            newNetValue = BigDecimal.ZERO;
        }
        asset.setNetValue(newNetValue);
        assetMapper.updateById(asset);
        log.info("[calculateDepreciation] 资产 id={} 月折旧额={}, 净值 {} -> {}",
                assetId, monthlyDepreciation, currentNetValue, newNetValue);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferAsset(Long assetId, Long newCustodianId, String remark) {
        OaFixedAssetDO asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw exception(OA_FIXED_ASSET_NOT_EXISTS);
        }
        // 更新保管人
        asset.setCustodianId(newCustodianId);
        assetMapper.updateById(asset);
        // 创建领用记录 (operationType=1)
        OaFixedAssetRecordDO record = OaFixedAssetRecordDO.builder()
                .assetId(assetId)
                .operationType(1)
                .operatorId(newCustodianId)
                .operationDate(LocalDate.now())
                .remark(remark)
                .build();
        recordMapper.insert(record);
        log.info("[transferAsset] 资产 id={} 转移给新保管人 custodianId={}, 记录 id={}",
                assetId, newCustodianId, record.getId());
    }
}
