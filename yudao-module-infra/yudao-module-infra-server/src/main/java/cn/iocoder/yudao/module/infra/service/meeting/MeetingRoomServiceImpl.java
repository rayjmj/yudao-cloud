package cn.iocoder.yudao.module.infra.service.meeting;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.meeting.vo.MeetingRoomSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.meeting.MeetingRoomDO;
import cn.iocoder.yudao.module.infra.dal.mysql.meeting.MeetingRoomMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.infra.enums.ErrorCodeConstants.MEETING_ROOM_NOT_EXISTS;

/**
 * 会议室 Service 实现类
 */
@Service
@Validated
public class MeetingRoomServiceImpl implements MeetingRoomService {

    @Resource
    private MeetingRoomMapper meetingRoomMapper;

    @Override
    public Long createMeetingRoom(MeetingRoomSaveReqVO createReqVO) {
        MeetingRoomDO room = BeanUtils.toBean(createReqVO, MeetingRoomDO.class);
        meetingRoomMapper.insert(room);
        return room.getId();
    }

    @Override
    public void updateMeetingRoom(MeetingRoomSaveReqVO updateReqVO) {
        validateMeetingRoomExists(updateReqVO.getId());
        MeetingRoomDO updateObj = BeanUtils.toBean(updateReqVO, MeetingRoomDO.class);
        meetingRoomMapper.updateById(updateObj);
    }

    @Override
    public void deleteMeetingRoom(Long id) {
        validateMeetingRoomExists(id);
        meetingRoomMapper.deleteById(id);
    }

    @Override
    public MeetingRoomDO getMeetingRoom(Long id) {
        return meetingRoomMapper.selectById(id);
    }

    @Override
    public PageResult<MeetingRoomDO> getMeetingRoomPage(MeetingRoomPageReqVO pageReqVO) {
        return meetingRoomMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MeetingRoomDO> getMeetingRoomSimpleList() {
        return meetingRoomMapper.selectListByStatus(1);
    }

    private void validateMeetingRoomExists(Long id) {
        if (meetingRoomMapper.selectById(id) == null) {
            throw exception(MEETING_ROOM_NOT_EXISTS);
        }
    }
}
