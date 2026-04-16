package cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 表 Mapper
 */
@Mapper
public interface AqTableMapper extends BaseMapperX<AqTableDO> {

    default List<AqTableDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(AqTableDO::getDatasourceId, datasourceId);
    }

    default List<AqTableDO> selectCheckedByDatasourceId(Long datasourceId) {
        return selectList(new LambdaQueryWrapperX<AqTableDO>()
                .eq(AqTableDO::getDatasourceId, datasourceId)
                .eq(AqTableDO::getChecked, true)
                .orderByAsc(AqTableDO::getTableName));
    }

    default void deleteByDatasourceId(Long datasourceId) {
        delete(AqTableDO::getDatasourceId, datasourceId);
    }

}
