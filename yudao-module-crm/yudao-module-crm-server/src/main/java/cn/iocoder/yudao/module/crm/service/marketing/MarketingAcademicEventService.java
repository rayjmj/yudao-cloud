package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingAcademicEventDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingEventParticipantDO;
import jakarta.validation.Valid;

import java.util.List;

public interface MarketingAcademicEventService {

    Long createEvent(@Valid MarketingAcademicEventSaveReqVO createReqVO);

    void updateEvent(@Valid MarketingAcademicEventSaveReqVO updateReqVO);

    void deleteEvent(Long id);

    MarketingAcademicEventDO getEvent(Long id);

    PageResult<MarketingAcademicEventDO> getEventPage(MarketingAcademicEventPageReqVO pageReqVO);

    List<MarketingEventParticipantDO> getParticipantListByEventId(Long eventId);

}
