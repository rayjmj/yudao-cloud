package cn.iocoder.yudao.module.crm.service.servicequality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceProductRecallDO;
import jakarta.validation.Valid;

public interface ServiceProductRecallService {

    Long createRecall(@Valid ServiceProductRecallSaveReqVO createReqVO);

    void updateRecall(@Valid ServiceProductRecallSaveReqVO updateReqVO);

    void deleteRecall(Long id);

    ServiceProductRecallDO getRecall(Long id);

    PageResult<ServiceProductRecallDO> getRecallPage(ServiceProductRecallPageReqVO pageReqVO);

    /**
     * 更新召回审批状态（BPM 回调）
     */
    void updateRecallStatus(Long id, Integer status);

}
