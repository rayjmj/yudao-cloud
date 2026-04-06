package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent.ComplianceAdverseEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceAdverseEventDO;
import jakarta.validation.Valid;

/**
 * CRM 不良事件 Service 接口
 *
 * @author yudao
 */
public interface ComplianceAdverseEventService {

    /**
     * 创建不良事件
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createAdverseEvent(@Valid ComplianceAdverseEventSaveReqVO createReqVO);

    /**
     * 更新不良事件
     *
     * @param updateReqVO 更新信息
     */
    void updateAdverseEvent(@Valid ComplianceAdverseEventSaveReqVO updateReqVO);

    /**
     * 删除不良事件
     *
     * @param id 编号
     */
    void deleteAdverseEvent(Long id);

    /**
     * 获得不良事件
     *
     * @param id 编号
     * @return 不良事件
     */
    ComplianceAdverseEventDO getAdverseEvent(Long id);

    /**
     * 获得不良事件分页
     *
     * @param pageReqVO 分页查询
     * @return 不良事件分页
     */
    PageResult<ComplianceAdverseEventDO> getAdverseEventPage(ComplianceAdverseEventPageReqVO pageReqVO);

    /**
     * 更新不良事件审批状态（BPM 回调）
     */
    void updateAdverseEventStatus(Long id, Integer status);

}
