package cn.iocoder.yudao.module.infra.controller.admin.meeting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingListByRoomRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingOccupiedSlotRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingBookingSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingBookingDO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingRoomDO;
import cn.iocoder.yudao.module.infra.service.meeting.MeetingBookingService;
import cn.iocoder.yudao.module.infra.service.meeting.MeetingRoomService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 会议室预约")
@RestController
@RequestMapping("/meeting-booking")
@Validated
public class MeetingBookingController {

    @Resource
    private MeetingBookingService meetingBookingService;
    @Resource
    private MeetingRoomService meetingRoomService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建预约（含冲突校验）")
    public CommonResult<Long> createBooking(@Valid @RequestBody MeetingBookingSaveReqVO createReqVO) {
        System.out.println("=========================================");
        System.out.println("【会议预约创建-Controller】接收到请求");
        System.out.println("roomId: " + createReqVO.getRoomId());
        System.out.println("title: " + createReqVO.getTitle());
        System.out.println("startTime: " + createReqVO.getStartTime());
        System.out.println("endTime: " + createReqVO.getEndTime());
        System.out.println("startTime 类型: " + (createReqVO.getStartTime() != null ? createReqVO.getStartTime().getClass().getName() : "null"));
        System.out.println("=========================================");
        
        Long bookerId = getLoginUserId();
        return success(meetingBookingService.createBooking(createReqVO, bookerId));
    }

    @PutMapping("/update")
    @Operation(summary = "修改预约（含冲突校验）")
    @PreAuthorize("@ss.hasPermission('hr:meeting-booking:query')")
    public CommonResult<Boolean> updateBooking(@Valid @RequestBody MeetingBookingSaveReqVO updateReqVO) {
        meetingBookingService.updateBooking(updateReqVO);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消预约")
    @Parameter(name = "id", description = "预约编号", required = true)
    public CommonResult<Boolean> cancelBooking(@RequestParam("id") Long id) {
        meetingBookingService.cancelBooking(id);
        return success(true);
    }

    @PutMapping("/sign-in")
    @Operation(summary = "签到（仅限本人在会议时间内操作）")
    @Parameter(name = "id", description = "预约编号", required = true)
    public CommonResult<Boolean> signInBooking(@RequestParam("id") Long id) {
        meetingBookingService.signInBooking(id, getLoginUserId());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得预约详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:meeting-booking:query')")
    public CommonResult<MeetingBookingRespVO> getBooking(@RequestParam("id") Long id) {
        MeetingBookingDO booking = meetingBookingService.getBooking(id);
        MeetingBookingRespVO vo = BeanUtils.toBean(booking, MeetingBookingRespVO.class);
        fillRoomAndBookerName(vo, booking);
        return success(vo);
    }

    @GetMapping("/page")
    @Operation(summary = "获得预约分页（全部）")
    @PreAuthorize("@ss.hasPermission('hr:meeting-booking:query')")
    public CommonResult<PageResult<MeetingBookingRespVO>> getBookingPage(@Valid MeetingBookingPageReqVO pageReqVO) {
        PageResult<MeetingBookingDO> pageResult = meetingBookingService.getBookingPage(pageReqVO);
        PageResult<MeetingBookingRespVO> voPage = BeanUtils.toBean(pageResult, MeetingBookingRespVO.class);
        voPage.getList().forEach(vo -> {
            MeetingBookingDO d = pageResult.getList().stream().filter(x -> x.getId().equals(vo.getId())).findFirst().orElse(null);
            if (d != null) fillRoomAndBookerName(vo, d);
        });
        return success(voPage);
    }

    @GetMapping("/my-page")
    @Operation(summary = "我的预约分页")
    public CommonResult<PageResult<MeetingBookingRespVO>> getMyBookingPage(@Valid MeetingBookingPageReqVO pageReqVO) {
        pageReqVO.setBookerId(getLoginUserId());
        PageResult<MeetingBookingDO> pageResult = meetingBookingService.getBookingPage(pageReqVO);
        PageResult<MeetingBookingRespVO> voPage = BeanUtils.toBean(pageResult, MeetingBookingRespVO.class);
        for (int i = 0; i < pageResult.getList().size(); i++) {
            fillRoomAndBookerName(voPage.getList().get(i), pageResult.getList().get(i));
        }
        return success(voPage);
    }

    @GetMapping("/list-by-room")
    @Operation(summary = "按会议室+日期查询预订列表（展示预订状态与时间）")
    @Parameter(name = "roomId", description = "会议室ID", required = true)
    @Parameter(name = "date", description = "日期 yyyy-MM-dd，默认当天")
    public CommonResult<List<MeetingBookingListByRoomRespVO>> listByRoomAndDate(
            @RequestParam("roomId") Long roomId,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        return success(meetingBookingService.listByRoomAndDate(roomId, date));
    }

    @GetMapping("/available-slots")
    @Operation(summary = "可选时段：返回该会议室该日已占用时段，前端可据此计算可选时段或禁用时间选择")
    @Parameter(name = "roomId", description = "会议室ID", required = true)
    @Parameter(name = "date", description = "日期 yyyy-MM-dd，默认当天")
    public CommonResult<List<MeetingBookingOccupiedSlotRespVO>> getAvailableSlots(
            @RequestParam("roomId") Long roomId,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        return success(meetingBookingService.getOccupiedSlots(roomId, date));
    }

    private void fillRoomAndBookerName(MeetingBookingRespVO vo, MeetingBookingDO d) {
        if (d.getRoomId() != null) {
            MeetingRoomDO room = meetingRoomService.getMeetingRoom(d.getRoomId());
            if (room != null) vo.setRoomName(room.getName());
        }
        if (d.getBookerId() != null) {
            AdminUserRespDTO user = adminUserApi.getUser(d.getBookerId()).getCheckedData();
            if (user != null) vo.setBookerName(user.getNickname());
        }
    }
}
