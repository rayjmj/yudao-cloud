package cn.iocoder.yudao.module.infra.service.meeting;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingListByRoomRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingOccupiedSlotRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingWeekCountRespVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingBookingDO;
import cn.iocoder.yudao.module.infra.dal.mysql.meeting.MeetingBookingMapper;
import cn.iocoder.yudao.module.infra.service.meeting.MeetingRoomService;
import cn.iocoder.yudao.module.system.api.meeting.MeetingApi;
import cn.iocoder.yudao.module.system.api.meeting.dto.MeetingCreateReqDTO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.MEETING_BOOKING_CONFLICT;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.MEETING_BOOKING_NOT_EXISTS;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.MEETING_BOOKING_CANCEL_NOT_ALLOWED;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.MEETING_BOOKING_SIGN_IN_NOT_ALLOWED;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.MEETING_ROOM_NOT_EXISTS;

/**
 * 会议室预约 Service 实现类（含冲突校验）
 */
@Service
@Validated
@Slf4j
public class MeetingBookingServiceImpl implements MeetingBookingService {

    @Resource
    private MeetingBookingMapper meetingBookingMapper;
    @Resource
    private MeetingRoomService meetingRoomService;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private MeetingApi meetingApi;

    @Override
    public Long createBooking(MeetingBookingSaveReqVO createReqVO, Long bookerId) {
        log.info("【会议预约创建-Service】接收 VO: roomId={}, title={}, startTime={}, endTime={}, startTime类型={}", 
                createReqVO.getRoomId(), createReqVO.getTitle(), 
                createReqVO.getStartTime(), createReqVO.getEndTime(),
                createReqVO.getStartTime() != null ? createReqVO.getStartTime().getClass().getName() : "null");
        
        meetingRoomService.getMeetingRoom(createReqVO.getRoomId());
        validateTimeConflict(createReqVO.getRoomId(), createReqVO.getStartTime(), createReqVO.getEndTime(), null);
        MeetingBookingDO booking = BeanUtils.toBean(createReqVO, MeetingBookingDO.class);
        
        log.info("【会议预约创建-Service】BeanUtils 转换后 DO: startTime={}, endTime={}", 
                booking.getStartTime(), booking.getEndTime());
        
        booking.setBookerId(bookerId);
        booking.setStatus(MeetingBookingDO.STATUS_BOOKED);
        if (booking.getRepeatType() == null) {
            booking.setRepeatType(0);
        }
        
        meetingBookingMapper.insert(booking);

        // 同步创建线上会议（勾选 syncCreateOnline 时）
        if (Boolean.TRUE.equals(createReqVO.getSyncCreateOnline())) {
            try {
                MeetingCreateReqDTO meetingReq = new MeetingCreateReqDTO();
                meetingReq.setTitle(createReqVO.getTitle());
                meetingReq.setStartTime(createReqVO.getStartTime());
                meetingReq.setEndTime(createReqVO.getEndTime());
                meetingReq.setParticipants(null); // 仅组织者，不选参会人
                meetingReq.setExtra("{\"meetingBookingId\":" + booking.getId() + "}");
                Long meetingId = meetingApi.createMeeting(meetingReq, bookerId).getCheckedData();
                MeetingBookingDO update = new MeetingBookingDO();
                update.setId(booking.getId());
                update.setMeetingId(meetingId);
                meetingBookingMapper.updateById(update);
                booking.setMeetingId(meetingId);
                log.info("[MeetingBooking] sync created online meeting id={} for booking id={}", meetingId, booking.getId());
            } catch (Exception e) {
                log.warn("[MeetingBooking] sync create online meeting failed for booking id={}", booking.getId(), e);
            }
        }

        // 保存后立即查询验证
        MeetingBookingDO saved = meetingBookingMapper.selectById(booking.getId());
        log.info("【会议预约创建-Service】保存后查询 DB: id={}, startTime={}, endTime={}", 
                saved.getId(), saved.getStartTime(), saved.getEndTime());
        
        return booking.getId();
    }

    @Override
    public void updateBooking(MeetingBookingSaveReqVO updateReqVO) {
        MeetingBookingDO existing = meetingBookingMapper.selectById(updateReqVO.getId());
        if (existing == null) {
            throw exception(MEETING_BOOKING_NOT_EXISTS);
        }
        meetingRoomService.getMeetingRoom(updateReqVO.getRoomId());
        validateTimeConflict(updateReqVO.getRoomId(), updateReqVO.getStartTime(), updateReqVO.getEndTime(), updateReqVO.getId());
        MeetingBookingDO updateObj = BeanUtils.toBean(updateReqVO, MeetingBookingDO.class);
        meetingBookingMapper.updateById(updateObj);
    }

    @Override
    public void cancelBooking(Long id) {
        MeetingBookingDO booking = meetingBookingMapper.selectById(id);
        if (booking == null) {
            throw exception(MEETING_BOOKING_NOT_EXISTS);
        }
        // 仅「已预约」且未过结束时间可取消
        if (!Objects.equals(booking.getStatus(), MeetingBookingDO.STATUS_BOOKED)) {
            throw exception(MEETING_BOOKING_CANCEL_NOT_ALLOWED);
        }
        if (!LocalDateTime.now().isBefore(booking.getEndTime())) {
            throw exception(MEETING_BOOKING_CANCEL_NOT_ALLOWED);
        }
        MeetingBookingDO update = new MeetingBookingDO();
        update.setId(id);
        update.setStatus(MeetingBookingDO.STATUS_CANCELLED);
        meetingBookingMapper.updateById(update);
    }

    @Override
    public void signInBooking(Long id, Long userId) {
        MeetingBookingDO booking = meetingBookingMapper.selectById(id);
        if (booking == null) {
            throw exception(MEETING_BOOKING_NOT_EXISTS);
        }
        if (!userId.equals(booking.getBookerId())) {
            throw exception(MEETING_BOOKING_SIGN_IN_NOT_ALLOWED);
        }
        if (!Objects.equals(booking.getStatus(), MeetingBookingDO.STATUS_BOOKED)) {
            throw exception(MEETING_BOOKING_SIGN_IN_NOT_ALLOWED);
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(booking.getStartTime()) || !now.isBefore(booking.getEndTime())) {
            throw exception(MEETING_BOOKING_SIGN_IN_NOT_ALLOWED);
        }
        MeetingBookingDO update = new MeetingBookingDO();
        update.setId(id);
        update.setStatus(MeetingBookingDO.STATUS_SIGNED);
        meetingBookingMapper.updateById(update);
    }

    @Override
    public MeetingBookingDO getBooking(Long id) {
        return meetingBookingMapper.selectById(id);
    }

    @Override
    public PageResult<MeetingBookingDO> getBookingPage(MeetingBookingPageReqVO pageReqVO) {
        // 查询前懒更新：将已过期的「已预约」自动标记为「已结束」
        meetingBookingMapper.updateExpiredToEnded(LocalDateTime.now());
        return meetingBookingMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MeetingBookingListByRoomRespVO> listByRoomAndDate(Long roomId, LocalDate date) {
        if (roomId == null || date == null) {
            return Collections.emptyList();
        }
        meetingBookingMapper.updateExpiredToEnded(LocalDateTime.now());
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<MeetingBookingDO> list = meetingBookingMapper.selectByRoomIdAndDate(roomId, dayStart, dayEnd);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        List<MeetingBookingListByRoomRespVO> result = BeanUtils.toBean(list, MeetingBookingListByRoomRespVO.class);
        List<Long> bookerIds = list.stream().map(MeetingBookingDO::getBookerId).distinct().collect(Collectors.toList());
        Map<Long, String> nicknameMap = getBookerNicknameMap(bookerIds);
        for (int i = 0; i < list.size(); i++) {
            result.get(i).setBookerName(nicknameMap.getOrDefault(list.get(i).getBookerId(), ""));
        }
        return result;
    }

    @Override
    public List<MeetingBookingOccupiedSlotRespVO> getOccupiedSlots(Long roomId, LocalDate date) {
        if (roomId == null || date == null) {
            return Collections.emptyList();
        }
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
        List<MeetingBookingDO> list = meetingBookingMapper.selectByRoomIdAndDate(roomId, dayStart, dayEnd);
        return list.stream()
                .map(b -> {
                    MeetingBookingOccupiedSlotRespVO vo = new MeetingBookingOccupiedSlotRespVO();
                    vo.setStartTime(b.getStartTime());
                    vo.setEndTime(b.getEndTime());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public MeetingBookingWeekCountRespVO getMyWeekMeetingCounts(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        LocalDateTime weekStart = monday.atStartOfDay();
        LocalDateTime weekEnd = monday.plusWeeks(1).atStartOfDay();
        List<MeetingBookingDO> list = meetingBookingMapper.selectMyOverlappingWeek(userId, weekStart, weekEnd);
        int[] counts = new int[7];
        for (MeetingBookingDO b : list) {
            if (b.getStartTime() == null) {
                continue;
            }
            LocalDate d = b.getStartTime().toLocalDate();
            if (d.isBefore(monday) || d.isAfter(sunday)) {
                continue;
            }
            int idx = d.getDayOfWeek().getValue() - 1;
            counts[idx]++;
        }
        List<Integer> out = new ArrayList<>(7);
        for (int c : counts) {
            out.add(c);
        }
        return new MeetingBookingWeekCountRespVO(out);
    }

    private void validateTimeConflict(Long roomId, LocalDateTime start, LocalDateTime end, Long excludeId) {
        if (start == null || end == null || !end.isAfter(start)) {
            return;
        }
        List<MeetingBookingDO> conflicts = meetingBookingMapper.selectEffectiveByRoomIdAndTime(roomId, start, end, excludeId);
        if (!conflicts.isEmpty()) {
            throw exception(MEETING_BOOKING_CONFLICT);
        }
    }

    private Map<Long, String> getBookerNicknameMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<AdminUserRespDTO> users = adminUserApi.getUserList(userIds).getCheckedData();
        if (users == null) {
            return Collections.emptyMap();
        }
        return users.stream().collect(Collectors.toMap(AdminUserRespDTO::getId, u -> u.getNickname() != null ? u.getNickname() : "", (a, b) -> a));
    }
}
