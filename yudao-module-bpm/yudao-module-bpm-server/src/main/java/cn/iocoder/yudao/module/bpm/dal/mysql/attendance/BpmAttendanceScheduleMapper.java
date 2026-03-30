package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceScheduleDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface BpmAttendanceScheduleMapper extends BaseMapperX<BpmAttendanceScheduleDO> {

    default BpmAttendanceScheduleDO selectByUserIdAndDate(Long userId, LocalDate date) {
        return selectOne(new LambdaQueryWrapperX<BpmAttendanceScheduleDO>()
                .eq(BpmAttendanceScheduleDO::getUserId, userId)
                .eq(BpmAttendanceScheduleDO::getScheduleDate, date));
    }

    default List<BpmAttendanceScheduleDO> selectWorkDayUsersByDate(LocalDate date) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceScheduleDO>()
                .eq(BpmAttendanceScheduleDO::getScheduleDate, date)
                .ne(BpmAttendanceScheduleDO::getShiftId, 0L)); // shiftId=0 表示休息
    }

    default List<BpmAttendanceScheduleDO> selectByGroupIdAndDateRange(Long groupId, LocalDate start, LocalDate end) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceScheduleDO>()
                .eq(BpmAttendanceScheduleDO::getGroupId, groupId)
                .ge(BpmAttendanceScheduleDO::getScheduleDate, start)
                .le(BpmAttendanceScheduleDO::getScheduleDate, end)
                .orderByAsc(BpmAttendanceScheduleDO::getScheduleDate));
    }

}
