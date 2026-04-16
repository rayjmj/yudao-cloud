package cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqFieldDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 字段 Mapper
 */
@Mapper
public interface AqFieldMapper extends BaseMapperX<AqFieldDO> {

    default List<AqFieldDO> selectListByTableId(Long tableId) {
        return selectList(AqFieldDO::getTableId, tableId);
    }

    default List<AqFieldDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(AqFieldDO::getDatasourceId, datasourceId);
    }

    default List<AqFieldDO> selectCheckedByTableId(Long tableId) {
        return selectList(new LambdaQueryWrapperX<AqFieldDO>()
                .eq(AqFieldDO::getTableId, tableId)
                .eq(AqFieldDO::getChecked, true)
                .orderByAsc(AqFieldDO::getFieldName));
    }

    default void deleteByDatasourceId(Long datasourceId) {
        delete(AqFieldDO::getDatasourceId, datasourceId);
    }

    default void deleteByTableId(Long tableId) {
        delete(AqFieldDO::getTableId, tableId);
    }

}
