package cn.iocoder.yudao.module.system.dal.mysql.dataease;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseOrgMappingDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface DataEaseOrgMappingMapper extends BaseMapperX<DataEaseOrgMappingDO> {

    default List<DataEaseOrgMappingDO> selectListByYudaoDeptIds(Collection<Long> deptIds) {
        if (deptIds == null || deptIds.isEmpty()) {
            return List.of();
        }
        return selectList(DataEaseOrgMappingDO::getYudaoDeptId, deptIds);
    }
}
