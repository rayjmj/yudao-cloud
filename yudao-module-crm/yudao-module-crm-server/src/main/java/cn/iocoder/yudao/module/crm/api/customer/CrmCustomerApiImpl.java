package cn.iocoder.yudao.module.crm.api.customer;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.api.customer.dto.CrmCustomerRespDTO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import cn.iocoder.yudao.module.crm.dal.mysql.customer.CrmCustomerMapper;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController // 提供 RESTful API 接口，给 Feign 调用
@Validated
public class CrmCustomerApiImpl implements CrmCustomerApi {

    @Resource
    @Lazy
    private CrmCustomerService customerService;
    @Resource
    private CrmCustomerMapper customerMapper;

    @Override
    public CommonResult<CrmCustomerRespDTO> getCustomer(Long id) {
        CrmCustomerDO customer = customerService.getCustomer(id);
        return success(BeanUtils.toBean(customer, CrmCustomerRespDTO.class));
    }

    @Override
    public CommonResult<List<CrmCustomerRespDTO>> getCustomerList(Collection<Long> ids) {
        List<CrmCustomerDO> customers = customerService.getCustomerList(ids);
        return success(BeanUtils.toBean(customers, CrmCustomerRespDTO.class));
    }

    @Override
    public CommonResult<Boolean> validateCustomerCredit(Long customerId, BigDecimal amount) {
        CrmCustomerDO customer = customerService.getCustomer(customerId);
        if (customer == null || customer.getCreditLimit() == null) {
            return success(true); // 未设置信用额度，不限制
        }
        BigDecimal usedCredit = customer.getUsedCredit() != null ? customer.getUsedCredit() : BigDecimal.ZERO;
        boolean valid = usedCredit.add(amount).compareTo(customer.getCreditLimit()) <= 0;
        return success(valid);
    }

    @Override
    public CommonResult<Boolean> addUsedCredit(Long customerId, BigDecimal amount) {
        customerMapper.addUsedCreditAtomic(customerId, amount);
        return success(true);
    }

    @Override
    public CommonResult<Boolean> deductUsedCredit(Long customerId, BigDecimal amount) {
        customerMapper.deductUsedCreditAtomic(customerId, amount);
        return success(true);
    }

}
