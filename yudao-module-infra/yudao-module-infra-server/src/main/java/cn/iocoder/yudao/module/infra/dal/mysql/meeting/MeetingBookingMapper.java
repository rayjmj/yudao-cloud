package cn.iocoder.yudao.module.infra.dal.mysql.meeting;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingBookingDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会议室预约记录 Mapper
 */
@Mapper
public interface MeetingBookingMapper extends BaseMapperX<MeetingBookingDO> {

    default PageResult<MeetingBookingDO> selectPage(MeetingBookingPageReqVO reqVO) {
        LambdaQueryWrapperX<MeetingBookingDO> q = new LambdaQueryWrapperX<MeetingBookingDO>()
                .eqIfPresent(MeetingBookingDO::getRoomId, reqVO.getRoomId())
                .eqIfPresent(MeetingBookingDO::getBookerId, reqVO.getBookerId())
                .eqIfPresent(MeetingBookingDO::getStatus, reqVO.getStatus())
                .orderByDesc(MeetingBookingDO::getId);
        if (reqVO.getStartTime() != null && reqVO.getEndTime() != null) {
            q.lt(MeetingBookingDO::getStartTime, reqVO.getEndTime()).gt(MeetingBookingDO::getEndTime, reqVO.getStartTime());
        }
        return selectPage(reqVO, q);
    }

    /** 查询同一会议室在时间段内有效的预约（用于冲突检测，左闭右开 [start,end) ） */
    default List<MeetingBookingDO> selectEffectiveByRoomIdAndTime(Long roomId, LocalDateTime start, LocalDateTime end, Long excludeId) {
        LambdaQueryWrapper<MeetingBookingDO> q = new LambdaQueryWrapperX<MeetingBookingDO>()
                .eq(MeetingBookingDO::getRoomId, roomId)
                .in(MeetingBookingDO::getStatus, MeetingBookingDO.STATUS_BOOKED, MeetingBookingDO.STATUS_SIGNED)
                .lt(MeetingBookingDO::getStartTime, end)
                .gt(MeetingBookingDO::getEndTime, start);
        if (excludeId != null) {
            q.ne(MeetingBookingDO::getId, excludeId);
        }
        return selectList(q);
    }

    /** 按会议室+日期查询该日所有有效预约（用于 list-by-room 展示） */
    default List<MeetingBookingDO> selectByRoomIdAndDate(Long roomId, LocalDateTime dayStart, LocalDateTime dayEnd) {
        return selectList(new LambdaQueryWrapperX<MeetingBookingDO>()
                .eq(MeetingBookingDO::getRoomId, roomId)
                .in(MeetingBookingDO::getStatus, MeetingBookingDO.STATUS_BOOKED, MeetingBookingDO.STATUS_SIGNED, MeetingBookingDO.STATUS_ENDED)
                .lt(MeetingBookingDO::getStartTime, dayEnd)
                .gt(MeetingBookingDO::getEndTime, dayStart)
                .orderByAsc(MeetingBookingDO::getStartTime));
    }

    /** 查询即将开始的会议（用于会议提醒推送，startTime 在 [from, to) 之间，状态为已预约/已签到） */
    default List<MeetingBookingDO> selectListStartingBetween(LocalDateTime from, LocalDateTime to) {
        return selectList(new LambdaQueryWrapperX<MeetingBookingDO>()
                .in(MeetingBookingDO::getStatus, MeetingBookingDO.STATUS_BOOKED, MeetingBookingDO.STATUS_SIGNED)
                .ge(MeetingBookingDO::getStartTime, from)
                .lt(MeetingBookingDO::getStartTime, to)
                .orderByAsc(MeetingBookingDO::getStartTime));
    }

    /**
     * 本人预约、与 [weekStart, weekEnd) 时间段有交集的有效会议（不含已取消），用于工作台本周场次统计
     */
    default List<MeetingBookingDO> selectMyOverlappingWeek(Long bookerId, LocalDateTime weekStart, LocalDateTime weekEnd) {
        return selectList(new LambdaQueryWrapperX<MeetingBookingDO>()
                .eq(MeetingBookingDO::getBookerId, bookerId)
                .in(MeetingBookingDO::getStatus,
                        MeetingBookingDO.STATUS_BOOKED,
                        MeetingBookingDO.STATUS_SIGNED,
                        MeetingBookingDO.STATUS_ENDED)
                .lt(MeetingBookingDO::getStartTime, weekEnd)
                .gt(MeetingBookingDO::getEndTime, weekStart));
    }

    /** 将已过期的「已预约」自动标记为「已结束」（查询时懒更新） */
    default int updateExpiredToEnded(LocalDateTime now) {
        return update(new LambdaUpdateWrapper<MeetingBookingDO>()
                .eq(MeetingBookingDO::getStatus, MeetingBookingDO.STATUS_BOOKED)
                .lt(MeetingBookingDO::getEndTime, now)
                .set(MeetingBookingDO::getStatus, MeetingBookingDO.STATUS_ENDED));
    }
}
