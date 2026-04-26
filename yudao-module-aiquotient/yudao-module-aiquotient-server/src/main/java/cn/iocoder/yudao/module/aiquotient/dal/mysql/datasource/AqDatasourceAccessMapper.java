package cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceAccessDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AqDatasourceAccessMapper extends BaseMapperX<AqDatasourceAccessDO> {

    default List<AqDatasourceAccessDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqDatasourceAccessDO>()
                .eq(AqDatasourceAccessDO::getDatasourceId, datasourceId));
    }

    default void deleteByDatasourceId(Long datasourceId) {
        delete(AqDatasourceAccessDO::getDatasourceId, datasourceId);
    }

}
