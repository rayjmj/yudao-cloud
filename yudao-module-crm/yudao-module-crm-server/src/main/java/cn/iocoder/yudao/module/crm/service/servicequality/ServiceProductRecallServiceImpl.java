package cn.iocoder.yudao.module.crm.service.servicequality;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceProductRecallSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceProductRecallDO;
import cn.iocoder.yudao.module.crm.dal.mysql.servicequality.ServiceProductRecallMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.PRODUCT_RECALL_NOT_EXISTS;

@Service
@Validated
public class ServiceProductRecallServiceImpl implements ServiceProductRecallService {

    @Resource
    private ServiceProductRecallMapper recallMapper;

    @Override
    public Long createRecall(ServiceProductRecallSaveReqVO createReqVO) {
        ServiceProductRecallDO recall = BeanUtils.toBean(createReqVO, ServiceProductRecallDO.class);
        recall.setRecallNo("RC" + System.currentTimeMillis());
        if (recall.getStatus() == null) {
            recall.setStatus(0);
        }
        if (recall.getNotifyStatus() == null) {
            recall.setNotifyStatus(0);
        }
        recall.setReturnRate(calculateReturnRate(recall));
        recallMapper.insert(recall);
        return recall.getId();
    }

    @Override
    public void updateRecall(ServiceProductRecallSaveReqVO updateReqVO) {
        validateRecallExists(updateReqVO.getId());
        ServiceProductRecallDO recall = BeanUtils.toBean(updateReqVO, ServiceProductRecallDO.class);
        recall.setReturnRate(calculateReturnRate(recall));
        recallMapper.updateById(recall);
    }

    @Override
    public void deleteRecall(Long id) {
        validateRecallExists(id);
        recallMapper.deleteById(id);
    }

    @Override
    public ServiceProductRecallDO getRecall(Long id) {
        return recallMapper.selectById(id);
    }

    @Override
    public PageResult<ServiceProductRecallDO> getRecallPage(ServiceProductRecallPageReqVO pageReqVO) {
        return recallMapper.selectPage(pageReqVO);
    }

    private void validateRecallExists(Long id) {
        if (recallMapper.selectById(id) == null) {
            throw exception(PRODUCT_RECALL_NOT_EXISTS);
        }
    }

    private BigDecimal calculateReturnRate(ServiceProductRecallDO recall) {
        if (recall.getRecallCount() == null || recall.getRecallCount() == 0) {
            return BigDecimal.ZERO;
        }
        int returned = recall.getReturnedCount() != null ? recall.getReturnedCount() : 0;
        return new BigDecimal(returned).multiply(new BigDecimal(100))
                .divide(new BigDecimal(recall.getRecallCount()), 2, RoundingMode.HALF_UP);
    }

    @Override
    public void updateRecallStatus(Long id, Integer status) {
        validateRecallExists(id);
        ServiceProductRecallDO update = new ServiceProductRecallDO();
        update.setId(id);
        update.setStatus(status);
        recallMapper.updateById(update);
    }

}
