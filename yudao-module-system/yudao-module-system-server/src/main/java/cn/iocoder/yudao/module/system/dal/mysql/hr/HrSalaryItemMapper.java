package cn.iocoder.yudao.module.system.dal.mysql.hr;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrSalaryItemDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface HrSalaryItemMapper extends BaseMapperX<HrSalaryItemDO> {
    default List<HrSalaryItemDO> selectListByStructureId(Long structureId) {
        return selectList(HrSalaryItemDO::getStructureId, structureId);
    }
    default void deleteByStructureId(Long structureId) {
        delete(HrSalaryItemDO::getStructureId, structureId);
    }
}
