package cn.iocoder.yudao.module.erp.api.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.sale.dto.ErpSaleReturnCreateReqDTO;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleReturnService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class ErpSaleReturnApiImpl implements ErpSaleReturnApi {

    @Resource
    private ErpSaleReturnService saleReturnService;

    @Override
    public CommonResult<Long> createSaleReturnFromComplaint(ErpSaleReturnCreateReqDTO reqDTO) {
        Long returnId = saleReturnService.createSaleReturnFromComplaint(reqDTO);
        return success(returnId);
    }

}
