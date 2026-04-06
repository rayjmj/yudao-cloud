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

    /**
     * 计算并扣减固定资产月折旧
     * 直线折旧法: 月折旧额 = (原值 - 残值) / (使用年限 * 12)
     * 残值默认为原值的 5%
     * 净值不会低于 0
     *
     * @param assetId 资产编号
     */
    void calculateDepreciation(Long assetId);

    /**
     * 资产转移（领用）
     * 更新资产保管人，并创建一条领用记录 (operationType=1)
     *
     * @param assetId 资产编号
     * @param newCustodianId 新保管人编号
     * @param remark 备注
     */
    void transferAsset(Long assetId, Long newCustodianId, String remark);
}
