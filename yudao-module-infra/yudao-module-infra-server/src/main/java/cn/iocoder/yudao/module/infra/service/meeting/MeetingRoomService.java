package cn.iocoder.yudao.module.infra.service.meeting;

import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingRoomDO;
import cn.iocoder.yudao.framework.common.pojo.PageResult;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 会议室 Service 接口
 */
public interface MeetingRoomService {

    Long createMeetingRoom(@Valid MeetingRoomSaveReqVO createReqVO);

    void updateMeetingRoom(@Valid MeetingRoomSaveReqVO updateReqVO);

    void deleteMeetingRoom(Long id);

    MeetingRoomDO getMeetingRoom(Long id);

    PageResult<MeetingRoomDO> getMeetingRoomPage(MeetingRoomPageReqVO pageReqVO);

    /** 精简列表（下拉/App 列表，仅启用状态） */
    List<MeetingRoomDO> getMeetingRoomSimpleList();
}
