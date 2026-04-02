package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.*;
import cn.iocoder.yudao.module.system.dal.mysql.oa.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import java.util.List;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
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
}
