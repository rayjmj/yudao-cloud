package cn.iocoder.yudao.module.aiquotient.dal.mysql.view;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.view.AqViewDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AqViewMapper extends BaseMapperX<AqViewDO> {

    default List<AqViewDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqViewDO>()
                .eq(AqViewDO::getDatasourceId, datasourceId)
                .eq(AqViewDO::getStatus, 0)
                .orderByAsc(AqViewDO::getId));
    }

    default PageResult<AqViewDO> selectPage(Long datasourceId, cn.iocoder.yudao.framework.common.pojo.PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<AqViewDO>()
                .eqIfPresent(AqViewDO::getDatasourceId, datasourceId)
                .orderByDesc(AqViewDO::getId));
    }

}
