package cn.iocoder.yudao.module.aiquotient.dal.mysql.datasource;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqTableRelationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 智能问数 表关系 Mapper
 */
@Mapper
public interface AqTableRelationMapper extends BaseMapperX<AqTableRelationDO> {

    default List<AqTableRelationDO> selectListByDatasourceId(Long datasourceId) {
        return selectList(AqTableRelationDO::getDatasourceId, datasourceId);
    }

    default void deleteByDatasourceId(Long datasourceId) {
        delete(AqTableRelationDO::getDatasourceId, datasourceId);
    }

}
