package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingAcademicEventDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingEventParticipantDO;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingAcademicEventMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingEventParticipantMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.ACADEMIC_EVENT_NOT_EXISTS;

@Service
@Validated
public class MarketingAcademicEventServiceImpl implements MarketingAcademicEventService {

    @Resource
    private MarketingAcademicEventMapper eventMapper;

    @Resource
    private MarketingEventParticipantMapper participantMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createEvent(MarketingAcademicEventSaveReqVO createReqVO) {
        MarketingAcademicEventDO event = BeanUtils.toBean(createReqVO, MarketingAcademicEventDO.class);
        eventMapper.insert(event);
        // 创建参会人员
        if (createReqVO.getParticipants() != null) {
            createReqVO.getParticipants().forEach(p -> {
                MarketingEventParticipantDO participant = new MarketingEventParticipantDO();
                participant.setEventId(event.getId());
                participant.setDoctorId(p.getDoctorId());
                participant.setInviteStatus(p.getInviteStatus());
                participant.setCheckInStatus(0);
                participant.setFollowUpCreated(false);
                participant.setRemark(p.getRemark());
                participantMapper.insert(participant);
            });
        }
        return event.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEvent(MarketingAcademicEventSaveReqVO updateReqVO) {
        validateEventExists(updateReqVO.getId());
        MarketingAcademicEventDO event = BeanUtils.toBean(updateReqVO, MarketingAcademicEventDO.class);
        eventMapper.updateById(event);
        // 重建参会人员
        if (updateReqVO.getParticipants() != null) {
            participantMapper.deleteByEventId(event.getId());
            updateReqVO.getParticipants().forEach(p -> {
                MarketingEventParticipantDO participant = new MarketingEventParticipantDO();
                participant.setEventId(event.getId());
                participant.setDoctorId(p.getDoctorId());
                participant.setInviteStatus(p.getInviteStatus());
                participant.setCheckInStatus(0);
                participant.setFollowUpCreated(false);
                participant.setRemark(p.getRemark());
                participantMapper.insert(participant);
            });
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEvent(Long id) {
        validateEventExists(id);
        eventMapper.deleteById(id);
        participantMapper.deleteByEventId(id);
    }

    @Override
    public MarketingAcademicEventDO getEvent(Long id) {
        return eventMapper.selectById(id);
    }

    @Override
    public PageResult<MarketingAcademicEventDO> getEventPage(MarketingAcademicEventPageReqVO pageReqVO) {
        return eventMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MarketingEventParticipantDO> getParticipantListByEventId(Long eventId) {
        return participantMapper.selectListByEventId(eventId);
    }

    private void validateEventExists(Long id) {
        if (eventMapper.selectById(id) == null) {
            throw exception(ACADEMIC_EVENT_NOT_EXISTS);
        }
    }

}
