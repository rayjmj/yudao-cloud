package cn.iocoder.yudao.module.system.dal.mysql.dataease;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseRoleMappingDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

@Mapper
public interface DataEaseRoleMappingMapper extends BaseMapperX<DataEaseRoleMappingDO> {

    default List<DataEaseRoleMappingDO> selectListByYudaoRoleIds(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return List.of();
        }
        return selectList(DataEaseRoleMappingDO::getYudaoRoleId, roleIds);
    }
}
