package cn.iocoder.yudao.module.crm.api.contract;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.api.contract.dto.CrmContractProductRespDTO;
import cn.iocoder.yudao.module.crm.api.contract.dto.CrmContractRespDTO;
import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.contract.CrmContractProductDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.product.CrmProductDO;
import cn.iocoder.yudao.module.crm.service.contract.CrmContractService;
import cn.iocoder.yudao.module.crm.service.product.CrmProductService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

@RestController
@Validated
public class CrmContractApiImpl implements CrmContractApi {

    @Resource
    @Lazy
    private CrmContractService contractService;
    @Resource
    private CrmProductService productService;

    @Override
    public CommonResult<CrmContractRespDTO> getContract(Long id) {
        CrmContractDO contract = contractService.getContract(id);
        return success(BeanUtils.toBean(contract, CrmContractRespDTO.class));
    }

    @Override
    public CommonResult<List<CrmContractRespDTO>> getContractList(Collection<Long> ids) {
        List<CrmContractDO> contracts = contractService.getContractList(ids);
        return success(BeanUtils.toBean(contracts, CrmContractRespDTO.class));
    }

    @Override
    public CommonResult<List<CrmContractProductRespDTO>> getContractProductList(Long contractId) {
        List<CrmContractProductDO> products = contractService.getContractProductListByContractId(contractId);
        List<CrmContractProductRespDTO> result = BeanUtils.toBean(products, CrmContractProductRespDTO.class);
        // 填充 erpProductId（DO 中没有此字段，需通过 CrmProductService 获取）
        if (result != null && !result.isEmpty()) {
            Map<Long, CrmProductDO> productMap = productService.getProductMap(
                    convertSet(products, CrmContractProductDO::getProductId));
            result.forEach(item -> {
                CrmProductDO product = productMap.get(item.getProductId());
                if (product != null) {
                    item.setErpProductId(product.getErpProductId());
                }
            });
        }
        return success(result);
    }

}
