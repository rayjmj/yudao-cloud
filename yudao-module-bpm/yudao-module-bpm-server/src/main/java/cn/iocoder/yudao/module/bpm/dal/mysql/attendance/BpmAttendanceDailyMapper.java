package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceDailyPageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceDailyDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface BpmAttendanceDailyMapper extends BaseMapperX<BpmAttendanceDailyDO> {

    default PageResult<BpmAttendanceDailyDO> selectPage(BpmAttendanceDailyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmAttendanceDailyDO>()
                .eqIfPresent(BpmAttendanceDailyDO::getUserId, reqVO.getUserId())
                .eqIfPresent(BpmAttendanceDailyDO::getResult, reqVO.getResult())
                .geIfPresent(BpmAttendanceDailyDO::getAttendanceDate, reqVO.getAttendanceDateStart())
                .leIfPresent(BpmAttendanceDailyDO::getAttendanceDate, reqVO.getAttendanceDateEnd())
                .orderByDesc(BpmAttendanceDailyDO::getAttendanceDate));
    }

    default List<BpmAttendanceDailyDO> selectByUserIdAndMonth(Long userId, LocalDate monthStart, LocalDate monthEnd) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceDailyDO>()
                .eq(BpmAttendanceDailyDO::getUserId, userId)
                .ge(BpmAttendanceDailyDO::getAttendanceDate, monthStart)
                .le(BpmAttendanceDailyDO::getAttendanceDate, monthEnd));
    }

    default BpmAttendanceDailyDO selectByUserIdAndDate(Long userId, LocalDate date) {
        return selectOne(new LambdaQueryWrapperX<BpmAttendanceDailyDO>()
                .eq(BpmAttendanceDailyDO::getUserId, userId)
                .eq(BpmAttendanceDailyDO::getAttendanceDate, date));
    }

    default List<BpmAttendanceDailyDO> selectByDateRange(LocalDate start, LocalDate end) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceDailyDO>()
                .ge(BpmAttendanceDailyDO::getAttendanceDate, start)
                .le(BpmAttendanceDailyDO::getAttendanceDate, end)
                .orderByAsc(BpmAttendanceDailyDO::getUserId)
                .orderByAsc(BpmAttendanceDailyDO::getAttendanceDate));
    }

}
