package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaPaymentRequestDO;

public interface BpmOaPaymentRequestService {
    Long createPaymentRequest(BpmOaPaymentRequestDO request);
    void updatePaymentRequest(BpmOaPaymentRequestDO request);
    void deletePaymentRequest(Long id);
    BpmOaPaymentRequestDO getPaymentRequest(Long id);
    PageResult<BpmOaPaymentRequestDO> getPaymentRequestPage(Integer pageNo, Integer pageSize, Long userId, Integer status);
}
