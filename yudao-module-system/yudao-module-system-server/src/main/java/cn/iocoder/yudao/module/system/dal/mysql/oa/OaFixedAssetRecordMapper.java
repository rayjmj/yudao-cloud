package cn.iocoder.yudao.module.system.dal.mysql.oa;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaFixedAssetRecordDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface OaFixedAssetRecordMapper extends BaseMapperX<OaFixedAssetRecordDO> {
    default List<OaFixedAssetRecordDO> selectListByAssetId(Long assetId) {
        return selectList(OaFixedAssetRecordDO::getAssetId, assetId);
    }
}
