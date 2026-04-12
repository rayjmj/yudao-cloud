package cn.iocoder.yudao.module.infra.service.meeting;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingListByRoomRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingOccupiedSlotRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingWeekCountRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingBookingDO;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * 会议室预约 Service 接口
 */
public interface MeetingBookingService {

    Long createBooking(@Valid MeetingBookingSaveReqVO createReqVO, Long bookerId);

    void updateBooking(@Valid MeetingBookingSaveReqVO updateReqVO);

    void cancelBooking(Long id);

    /** 签到：将已预约且处在会议时间内、且为本人的预约标记为已签到 */
    void signInBooking(Long id, Long userId);

    MeetingBookingDO getBooking(Long id);

    PageResult<MeetingBookingDO> getBookingPage(MeetingBookingPageReqVO pageReqVO);

    /** 按会议室+日期查询该日预约列表（用于展示预订状态与时间） */
    List<MeetingBookingListByRoomRespVO> listByRoomAndDate(Long roomId, LocalDate date);

    /** 返回该会议室该日已占用时段（用于 available-slots，前端计算可选时段或禁用时间） */
    List<MeetingBookingOccupiedSlotRespVO> getOccupiedSlots(Long roomId, LocalDate date);

    /**
     * 工作台：当前用户本周（周一至周日）各日开始的会议场次数
     */
    MeetingBookingWeekCountRespVO getMyWeekMeetingCounts(Long userId);
}
