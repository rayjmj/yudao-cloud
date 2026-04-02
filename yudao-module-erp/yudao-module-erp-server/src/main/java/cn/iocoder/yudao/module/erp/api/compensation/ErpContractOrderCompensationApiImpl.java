package cn.iocoder.yudao.module.erp.api.compensation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.service.sale.ErpContractOrderCompensationService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class ErpContractOrderCompensationApiImpl implements ErpContractOrderCompensationApi {

    @Resource
    private ErpContractOrderCompensationService compensationService;

    @Override
    public CommonResult<Long> createCompensation(Long contractId, String errorMsg) {
        Long id = compensationService.createCompensation(contractId, null, errorMsg);
        return success(id);
    }

}
