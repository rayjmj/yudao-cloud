package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceAdverseEventDO;
import cn.iocoder.yudao.module.crm.dal.mysql.compliance.ComplianceAdverseEventMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM 不良事件 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class ComplianceAdverseEventServiceImpl implements ComplianceAdverseEventService {

    @Resource
    private ComplianceAdverseEventMapper adverseEventMapper;

    @Override
    public Long createAdverseEvent(ComplianceAdverseEventSaveReqVO createReqVO) {
        // 校验事件编号唯一性
        validateEventNoDuplicate(null, createReqVO.getEventNo());

        // 插入
        ComplianceAdverseEventDO adverseEvent = BeanUtils.toBean(createReqVO, ComplianceAdverseEventDO.class);
        adverseEventMapper.insert(adverseEvent);
        return adverseEvent.getId();
    }

    @Override
    public void updateAdverseEvent(ComplianceAdverseEventSaveReqVO updateReqVO) {
        // 校验存在
        validateAdverseEventExists(updateReqVO.getId());
        // 校验事件编号唯一性
        validateEventNoDuplicate(updateReqVO.getId(), updateReqVO.getEventNo());

        // 更新
        ComplianceAdverseEventDO updateObj = BeanUtils.toBean(updateReqVO, ComplianceAdverseEventDO.class);
        adverseEventMapper.updateById(updateObj);
    }

    @Override
    public void deleteAdverseEvent(Long id) {
        // 校验存在
        validateAdverseEventExists(id);
        // 删除
        adverseEventMapper.deleteById(id);
    }

    @Override
    public ComplianceAdverseEventDO getAdverseEvent(Long id) {
        return adverseEventMapper.selectById(id);
    }

    @Override
    public PageResult<ComplianceAdverseEventDO> getAdverseEventPage(ComplianceAdverseEventPageReqVO pageReqVO) {
        return adverseEventMapper.selectPage(pageReqVO);
    }

    private ComplianceAdverseEventDO validateAdverseEventExists(Long id) {
        ComplianceAdverseEventDO adverseEvent = adverseEventMapper.selectById(id);
        if (adverseEvent == null) {
            throw exception(ADVERSE_EVENT_NOT_EXISTS);
        }
        return adverseEvent;
    }

    private void validateEventNoDuplicate(Long id, String eventNo) {
        if (eventNo == null) {
            return;
        }
        ComplianceAdverseEventDO adverseEvent = adverseEventMapper.selectByEventNo(eventNo);
        if (adverseEvent == null || adverseEvent.getId().equals(id)) {
            return;
        }
        throw exception(ADVERSE_EVENT_NO_DUPLICATE, eventNo);
    }

    @Override
    public void updateAdverseEventStatus(Long id, Integer status) {
        ComplianceAdverseEventDO adverseEvent = validateAdverseEventExists(id);
        ComplianceAdverseEventDO update = new ComplianceAdverseEventDO();
        update.setId(id);
        update.setStatus(status);
        adverseEventMapper.updateById(update);
    }

}
