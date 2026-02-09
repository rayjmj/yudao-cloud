package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceShiftDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BpmAttendanceShiftMapper extends BaseMapperX<BpmAttendanceShiftDO> {

    default List<BpmAttendanceShiftDO> selectByGroupId(Long groupId) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceShiftDO>()
                .eq(BpmAttendanceShiftDO::getGroupId, groupId)
                .orderByAsc(BpmAttendanceShiftDO::getId));
    }

}
