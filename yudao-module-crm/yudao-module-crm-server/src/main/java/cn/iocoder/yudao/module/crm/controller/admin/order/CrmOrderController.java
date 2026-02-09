package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.order.CrmOrderSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderProductDO;
import cn.iocoder.yudao.module.crm.service.order.CrmOrderService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - CRM 订单")
@RestController
@RequestMapping("/crm/order")
@Validated
public class CrmOrderController {

    @Resource
    private CrmOrderService orderService;

    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    @PreAuthorize("@ss.hasPermission('crm:order:create')")
    public CommonResult<Long> createOrder(@Valid @RequestBody CrmOrderSaveReqVO createReqVO) {
        return success(orderService.createOrder(createReqVO, getLoginUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新订单")
    @PreAuthorize("@ss.hasPermission('crm:order:update')")
    public CommonResult<Boolean> updateOrder(@Valid @RequestBody CrmOrderSaveReqVO updateReqVO) {
        orderService.updateOrder(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除订单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order:delete')")
    public CommonResult<Boolean> deleteOrder(@RequestParam("id") Long id) {
        orderService.deleteOrder(id);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交订单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order:update')")
    public CommonResult<Boolean> submitOrder(@RequestParam("id") Long id) {
        orderService.submitOrder(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/audit")
    @Operation(summary = "审核订单")
    @PreAuthorize("@ss.hasPermission('crm:order:update')")
    public CommonResult<Boolean> auditOrder(@RequestParam("id") Long id,
                                            @RequestParam("status") Integer status) {
        orderService.auditOrder(id, status, getLoginUserId());
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "取消订单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order:update')")
    public CommonResult<Boolean> cancelOrder(@RequestParam("id") Long id) {
        orderService.cancelOrder(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得订单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order:query')")
    public CommonResult<CrmOrderRespVO> getOrder(@RequestParam("id") Long id) {
        CrmOrderDO order = orderService.getOrder(id);
        if (order == null) {
            return success(null);
        }
        // 获取产品列表
        List<CrmOrderProductDO> products = orderService.getOrderProductListByOrderId(id);
        // 组装响应
        CrmOrderRespVO respVO = BeanUtils.toBean(order, CrmOrderRespVO.class);
        respVO.setProducts(BeanUtils.toBean(products, CrmOrderRespVO.Product.class));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得订单分页")
    @PreAuthorize("@ss.hasPermission('crm:order:query')")
    public CommonResult<PageResult<CrmOrderRespVO>> getOrderPage(@Valid CrmOrderPageReqVO pageReqVO) {
        PageResult<CrmOrderDO> pageResult = orderService.getOrderPage(pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        // 获取负责人信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(pageResult.getList(), CrmOrderDO::getOwnerUserId));
        // 组装响应
        List<CrmOrderRespVO> respList = convertList(pageResult.getList(), order -> {
            CrmOrderRespVO respVO = BeanUtils.toBean(order, CrmOrderRespVO.class);
            // 设置负责人名称
            AdminUserRespDTO user = userMap.get(order.getOwnerUserId());
            if (user != null) {
                respVO.setOwnerUserName(user.getNickname());
            }
            return respVO;
        });
        return success(new PageResult<>(respList, pageResult.getTotal()));
    }

    @GetMapping("/list-by-customer-id")
    @Operation(summary = "获得客户的订单列表")
    @Parameter(name = "customerId", description = "客户编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order:query')")
    public CommonResult<List<CrmOrderRespVO>> getOrderListByCustomerId(@RequestParam("customerId") Long customerId) {
        List<CrmOrderDO> list = orderService.getOrderListByCustomerId(customerId);
        return success(BeanUtils.toBean(list, CrmOrderRespVO.class));
    }

}
