package cn.iocoder.yudao.module.bpm.dal.mysql.attendance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceRecordPageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface BpmAttendanceRecordMapper extends BaseMapperX<BpmAttendanceRecordDO> {

    default PageResult<BpmAttendanceRecordDO> selectPage(BpmAttendanceRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmAttendanceRecordDO>()
                .eqIfPresent(BpmAttendanceRecordDO::getUserId, reqVO.getUserId())
                .eqIfPresent(BpmAttendanceRecordDO::getStatus, reqVO.getStatus())
                .eqIfPresent(BpmAttendanceRecordDO::getType, reqVO.getType())
                .geIfPresent(BpmAttendanceRecordDO::getAttendanceDate, reqVO.getAttendanceDateStart())
                .leIfPresent(BpmAttendanceRecordDO::getAttendanceDate, reqVO.getAttendanceDateEnd())
                .orderByDesc(BpmAttendanceRecordDO::getCheckTime));
    }

    default PageResult<BpmAttendanceRecordDO> selectMyPage(Long userId, BpmAttendanceRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmAttendanceRecordDO>()
                .eq(BpmAttendanceRecordDO::getUserId, userId)
                .geIfPresent(BpmAttendanceRecordDO::getAttendanceDate, reqVO.getAttendanceDateStart())
                .leIfPresent(BpmAttendanceRecordDO::getAttendanceDate, reqVO.getAttendanceDateEnd())
                .orderByDesc(BpmAttendanceRecordDO::getCheckTime));
    }

    default List<BpmAttendanceRecordDO> selectByUserIdAndDate(Long userId, LocalDate date) {
        return selectList(new LambdaQueryWrapperX<BpmAttendanceRecordDO>()
                .eq(BpmAttendanceRecordDO::getUserId, userId)
                .eq(BpmAttendanceRecordDO::getAttendanceDate, date)
                .orderByAsc(BpmAttendanceRecordDO::getCheckTime));
    }

}
