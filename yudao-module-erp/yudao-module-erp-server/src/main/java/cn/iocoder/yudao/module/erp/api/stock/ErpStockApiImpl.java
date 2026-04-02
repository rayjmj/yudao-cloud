package cn.iocoder.yudao.module.erp.api.stock;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.stock.dto.ErpStockRespDTO;
import cn.iocoder.yudao.module.erp.dal.dataobject.stock.ErpStockDO;
import cn.iocoder.yudao.module.erp.service.stock.ErpStockService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class ErpStockApiImpl implements ErpStockApi {

    @Resource
    private ErpStockService stockService;

    @Override
    public CommonResult<BigDecimal> getStockCount(Long productId) {
        return success(stockService.getStockCount(productId));
    }

    @Override
    public CommonResult<List<ErpStockRespDTO>> getStockListByProduct(Long productId) {
        List<ErpStockDO> stockList = stockService.getStockListByProductId(productId);
        List<ErpStockRespDTO> dtoList = stockList.stream().map(stock -> {
            ErpStockRespDTO dto = new ErpStockRespDTO();
            dto.setId(stock.getId());
            dto.setProductId(stock.getProductId());
            dto.setWarehouseId(stock.getWarehouseId());
            dto.setCount(stock.getCount());
            return dto;
        }).collect(Collectors.toList());
        return success(dtoList);
    }

}
