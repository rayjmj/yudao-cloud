package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound.CrmPurchaseOutboundPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.outbound.CrmPurchaseOutboundRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmPurchaseOutboundDO;
import cn.iocoder.yudao.module.crm.service.order.CrmPurchaseOutboundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - CRM 采购出库")
@RestController
@RequestMapping("/crm/purchase-outbound")
@Validated
public class CrmPurchaseOutboundController {

    @Resource
    private CrmPurchaseOutboundService purchaseOutboundService;

    @GetMapping("/get")
    @Operation(summary = "获得采购出库记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:purchase-outbound:query')")
    public CommonResult<CrmPurchaseOutboundRespVO> getPurchaseOutbound(@RequestParam("id") Long id) {
        CrmPurchaseOutboundDO purchaseOutbound = purchaseOutboundService.getPurchaseOutbound(id);
        return success(BeanUtils.toBean(purchaseOutbound, CrmPurchaseOutboundRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得采购出库记录分页")
    @PreAuthorize("@ss.hasPermission('crm:purchase-outbound:query')")
    public CommonResult<PageResult<CrmPurchaseOutboundRespVO>> getPurchaseOutboundPage(@Valid CrmPurchaseOutboundPageReqVO pageReqVO) {
        PageResult<CrmPurchaseOutboundDO> pageResult = purchaseOutboundService.getPurchaseOutboundPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmPurchaseOutboundRespVO.class));
    }

    @GetMapping("/list-by-order-id")
    @Operation(summary = "获得订单的出库记录列表")
    @Parameter(name = "orderId", description = "订单编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:purchase-outbound:query')")
    public CommonResult<List<CrmPurchaseOutboundRespVO>> getPurchaseOutboundListByOrderId(@RequestParam("orderId") Long orderId) {
        List<CrmPurchaseOutboundDO> list = purchaseOutboundService.getPurchaseOutboundListByOrderId(orderId);
        return success(BeanUtils.toBean(list, CrmPurchaseOutboundRespVO.class));
    }

}
