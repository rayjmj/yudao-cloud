package cn.iocoder.yudao.module.system.api.meeting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.api.meeting.dto.MeetingCreateReqDTO;
import cn.iocoder.yudao.module.system.controller.admin.meeting.vo.MeetingCreateReqVO;
import cn.iocoder.yudao.module.system.service.meeting.MeetingService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class MeetingApiImpl implements MeetingApi {

    @Resource
    private MeetingService meetingService;

    @Override
    public CommonResult<Long> createMeeting(MeetingCreateReqDTO reqDTO, Long organizerId) {
        MeetingCreateReqVO reqVO = BeanUtils.toBean(reqDTO, MeetingCreateReqVO.class);
        if (reqDTO.getParticipants() != null) {
            reqVO.setParticipants(BeanUtils.toBean(reqDTO.getParticipants(), MeetingCreateReqVO.ParticipantVO.class));
        }
        Long meetingId = meetingService.createMeeting(reqVO, organizerId);
        return success(meetingId);
    }
}
