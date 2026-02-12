package cn.iocoder.yudao.module.infra.controller.admin.meeting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingRoomDO;
import cn.iocoder.yudao.module.infra.service.meeting.MeetingRoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 会议室")
@RestController
@RequestMapping("/meeting-room")
@Validated
public class MeetingRoomController {

    @Resource
    private MeetingRoomService meetingRoomService;

    @PostMapping("/create")
    @Operation(summary = "创建会议室")
    @PreAuthorize("@ss.hasPermission('hr:meeting-room:create')")
    public CommonResult<Long> createMeetingRoom(@Valid @RequestBody MeetingRoomSaveReqVO createReqVO) {
        return success(meetingRoomService.createMeetingRoom(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新会议室")
    @PreAuthorize("@ss.hasPermission('hr:meeting-room:update')")
    public CommonResult<Boolean> updateMeetingRoom(@Valid @RequestBody MeetingRoomSaveReqVO updateReqVO) {
        meetingRoomService.updateMeetingRoom(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会议室")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:meeting-room:delete')")
    public CommonResult<Boolean> deleteMeetingRoom(@RequestParam("id") Long id) {
        meetingRoomService.deleteMeetingRoom(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会议室")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:meeting-room:query')")
    public CommonResult<MeetingRoomRespVO> getMeetingRoom(@RequestParam("id") Long id) {
        MeetingRoomDO room = meetingRoomService.getMeetingRoom(id);
        return success(BeanUtils.toBean(room, MeetingRoomRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得会议室分页")
    @PreAuthorize("@ss.hasPermission('hr:meeting-room:query')")
    public CommonResult<PageResult<MeetingRoomRespVO>> getMeetingRoomPage(@Valid MeetingRoomPageReqVO pageReqVO) {
        PageResult<MeetingRoomDO> pageResult = meetingRoomService.getMeetingRoomPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MeetingRoomRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得会议室精简列表（下拉/App 列表）")
    public CommonResult<List<MeetingRoomRespVO>> getMeetingRoomSimpleList() {
        List<MeetingRoomDO> list = meetingRoomService.getMeetingRoomSimpleList();
        return success(BeanUtils.toBean(list, MeetingRoomRespVO.class));
    }
}
