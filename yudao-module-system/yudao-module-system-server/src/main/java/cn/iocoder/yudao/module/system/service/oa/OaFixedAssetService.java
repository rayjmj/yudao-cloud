package cn.iocoder.yudao.module.system.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.*;
import java.util.List;

public interface OaFixedAssetService {
    Long createAsset(OaFixedAssetDO asset);
    void updateAsset(OaFixedAssetDO asset);
    void deleteAsset(Long id);
    OaFixedAssetDO getAsset(Long id);
    PageResult<OaFixedAssetDO> getAssetPage(Integer pageNo, Integer pageSize, String assetName, Integer status);
    List<OaFixedAssetRecordDO> getAssetRecordList(Long assetId);
}
