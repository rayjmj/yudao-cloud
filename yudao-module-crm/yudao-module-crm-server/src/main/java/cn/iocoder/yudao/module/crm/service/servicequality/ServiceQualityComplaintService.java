package cn.iocoder.yudao.module.crm.service.servicequality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceQualityComplaintDO;
import jakarta.validation.Valid;

public interface ServiceQualityComplaintService {

    Long createComplaint(@Valid ServiceQualityComplaintSaveReqVO createReqVO);

    void updateComplaint(@Valid ServiceQualityComplaintSaveReqVO updateReqVO);

    void deleteComplaint(Long id);

    ServiceQualityComplaintDO getComplaint(Long id);

    PageResult<ServiceQualityComplaintDO> getComplaintPage(ServiceQualityComplaintPageReqVO pageReqVO);

    /**
     * 更新投诉状态
     * 0-新建 → 1-调查中 → 2-处理中 → 3-待回访 → 4-已关闭
     *
     * @param id     投诉编号
     * @param status 目标状态
     */
    void updateComplaintStatus(Long id, Integer status);

}
