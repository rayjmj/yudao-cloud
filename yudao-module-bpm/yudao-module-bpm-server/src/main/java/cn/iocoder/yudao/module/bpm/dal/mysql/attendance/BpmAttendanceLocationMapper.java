package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceLocationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BpmAttendanceLocationMapper extends BaseMapperX<BpmAttendanceLocationDO> {

    default List<BpmAttendanceLocationDO> selectByGroupId(Long groupId) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceLocationDO>()
                .eq(BpmAttendanceLocationDO::getGroupId, groupId)
                .orderByAsc(BpmAttendanceLocationDO::getId));
    }

}
