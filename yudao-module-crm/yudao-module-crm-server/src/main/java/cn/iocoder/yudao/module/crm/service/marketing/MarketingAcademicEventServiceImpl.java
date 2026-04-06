package cn.iocoder.yudao.module.crm.service.marketing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingAcademicEventDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingEventParticipantDO;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingAcademicEventMapper;
import cn.iocoder.yudao.module.crm.dal.mysql.marketing.MarketingEventParticipantMapper;
import cn.iocoder.yudao.module.erp.api.finance.ErpOaFinanceApi;
import cn.iocoder.yudao.module.erp.api.finance.dto.ErpIntegratedJournalCreateReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.ACADEMIC_EVENT_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class MarketingAcademicEventServiceImpl implements MarketingAcademicEventService {

    @Resource
    private MarketingAcademicEventMapper eventMapper;

    @Resource
    private MarketingEventParticipantMapper participantMapper;

    @Resource
    private ErpOaFinanceApi erpOaFinanceApi;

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

    @Override
    public void updateEventStatus(Long id, Integer status) {
        MarketingAcademicEventDO event = eventMapper.selectById(id);
        if (event == null) {
            throw exception(ACADEMIC_EVENT_NOT_EXISTS);
        }
        MarketingAcademicEventDO updateObj = new MarketingAcademicEventDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        eventMapper.updateById(updateObj);

        // 活动结束(status=2)且有实际费用时，生成 ERP 费用凭证
        if (status == 2 && event.getJournalEntryId() == null) {
            postEventCostJournalIfPossible(event);
        }
    }

    /**
     * 营销活动结束后生成 ERP 费用凭证
     */
    private void postEventCostJournalIfPossible(MarketingAcademicEventDO event) {
        if (event.getAccountId() == null) {
            log.warn("[postEventCostJournalIfPossible][eventId({}) 未设置费用科目 accountId，跳过 ERP 凭证]", event.getId());
            return;
        }
        BigDecimal amount = event.getActualCost() != null ? event.getActualCost() : event.getBudgetAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("[postEventCostJournalIfPossible][eventId({}) 费用金额无效，跳过 ERP 凭证]", event.getId());
            return;
        }
        try {
            ErpIntegratedJournalCreateReqDTO dto = new ErpIntegratedJournalCreateReqDTO();
            dto.setSourceType("CRM_MARKETING_EVENT");
            dto.setSourceId(event.getId());
            dto.setPostingDate(event.getEndTime() != null ? event.getEndTime().toLocalDate() : LocalDate.now());
            dto.setDebitAccountId(event.getAccountId());
            dto.setAmount(amount);
            dto.setRemark("营销活动费用-" + event.getName());
            Long journalId = erpOaFinanceApi.createIntegratedJournal(dto).getCheckedData();
            eventMapper.updateById(MarketingAcademicEventDO.builder().id(event.getId()).journalEntryId(journalId).build());
            log.info("[postEventCostJournalIfPossible][eventId({}) 成功生成 ERP 凭证 journalId={}]", event.getId(), journalId);
        } catch (Exception e) {
            log.error("[postEventCostJournalIfPossible][eventId({}) 生成 ERP 凭证失败]", event.getId(), e);
        }
    }

}
