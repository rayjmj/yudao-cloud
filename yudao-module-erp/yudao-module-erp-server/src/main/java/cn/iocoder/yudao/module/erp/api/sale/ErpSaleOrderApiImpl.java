package cn.iocoder.yudao.module.erp.api.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.api.sale.dto.ErpSaleOrderCreateReqDTO;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.order.ErpSaleOrderSaveReqVO;
import cn.iocoder.yudao.module.erp.service.sale.ErpSaleOrderService;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@RestController
@Validated
public class ErpSaleOrderApiImpl implements ErpSaleOrderApi {

    @Resource
    private ErpSaleOrderService saleOrderService;

    @Override
    public CommonResult<Long> createSaleOrder(ErpSaleOrderCreateReqDTO createReqDTO) {
        // 1. DTO → SaveReqVO
        ErpSaleOrderSaveReqVO saveReqVO = new ErpSaleOrderSaveReqVO();
        saveReqVO.setCustomerId(createReqDTO.getCustomerId());
        saveReqVO.setOrderTime(createReqDTO.getOrderTime() != null ? createReqDTO.getOrderTime() : LocalDateTime.now());
        saveReqVO.setSaleUserId(createReqDTO.getSaleUserId());
        saveReqVO.setDiscountPercent(BigDecimal.valueOf(100)); // 默认无折扣
        saveReqVO.setRemark(createReqDTO.getRemark());
        saveReqVO.setContractId(createReqDTO.getContractId());
        saveReqVO.setSourceType(createReqDTO.getSourceType() != null ? createReqDTO.getSourceType() : 2); // 默认合同自动

        // 2. 转换产品明细
        List<ErpSaleOrderSaveReqVO.Item> items = createReqDTO.getItems().stream().map(dtoItem -> {
            ErpSaleOrderSaveReqVO.Item item = new ErpSaleOrderSaveReqVO.Item();
            item.setProductId(dtoItem.getProductId());
            item.setProductUnitId(dtoItem.getProductUnitId());
            item.setCount(dtoItem.getCount());
            item.setProductPrice(dtoItem.getProductPrice());
            item.setTaxPercent(dtoItem.getTaxPercent());
            item.setRemark(dtoItem.getRemark());
            return item;
        }).collect(Collectors.toList());
        saveReqVO.setItems(items);

        // 3. 创建销售订单
        Long orderId = saleOrderService.createSaleOrder(saveReqVO);
        return success(orderId);
    }

}
