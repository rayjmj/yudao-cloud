package cn.iocoder.yudao.module.system.dal.mysql.oa;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaFixedAssetDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OaFixedAssetMapper extends BaseMapperX<OaFixedAssetDO> {
    default PageResult<OaFixedAssetDO> selectPage(Integer pageNo, Integer pageSize, String assetName, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<OaFixedAssetDO>()
                .likeIfPresent(OaFixedAssetDO::getAssetName, assetName)
                .eqIfPresent(OaFixedAssetDO::getStatus, status)
                .orderByDesc(OaFixedAssetDO::getId));
    }
}
