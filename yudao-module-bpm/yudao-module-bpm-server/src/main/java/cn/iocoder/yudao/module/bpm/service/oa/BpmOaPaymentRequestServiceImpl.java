package cn.iocoder.yudao.module.bpm.service.oa;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaPaymentRequestDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.oa.BpmOaPaymentRequestMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.*;

@Service
@Validated
public class BpmOaPaymentRequestServiceImpl implements BpmOaPaymentRequestService {
    @Resource
    private BpmOaPaymentRequestMapper paymentRequestMapper;

    @Override
    public Long createPaymentRequest(BpmOaPaymentRequestDO request) {
        paymentRequestMapper.insert(request);
        return request.getId();
    }

    @Override
    public void updatePaymentRequest(BpmOaPaymentRequestDO request) {
        if (paymentRequestMapper.selectById(request.getId()) == null) throw exception(OA_PAYMENT_REQUEST_NOT_EXISTS);
        paymentRequestMapper.updateById(request);
    }

    @Override
    public void deletePaymentRequest(Long id) {
        if (paymentRequestMapper.selectById(id) == null) throw exception(OA_PAYMENT_REQUEST_NOT_EXISTS);
        paymentRequestMapper.deleteById(id);
    }

    @Override
    public BpmOaPaymentRequestDO getPaymentRequest(Long id) {
        return paymentRequestMapper.selectById(id);
    }

    @Override
    public PageResult<BpmOaPaymentRequestDO> getPaymentRequestPage(Integer pageNo, Integer pageSize, Long userId, Integer status) {
        return paymentRequestMapper.selectPage(pageNo, pageSize, userId, status);
    }
}
