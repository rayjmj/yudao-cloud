package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.prepayment.CrmOrderPrepaymentSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderPrepaymentDO;
import cn.iocoder.yudao.module.crm.service.order.CrmOrderPrepaymentService;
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
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - CRM 预付款管理")
@RestController
@RequestMapping("/crm/order-prepayment")
@Validated
public class CrmOrderPrepaymentController {

    @Resource
    private CrmOrderPrepaymentService orderPrepaymentService;

    @PostMapping("/create")
    @Operation(summary = "创建预付款记录")
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:create')")
    public CommonResult<Long> createOrderPrepayment(@Valid @RequestBody CrmOrderPrepaymentSaveReqVO createReqVO) {
        return success(orderPrepaymentService.createOrderPrepayment(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新预付款记录")
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:update')")
    public CommonResult<Boolean> updateOrderPrepayment(@Valid @RequestBody CrmOrderPrepaymentSaveReqVO updateReqVO) {
        orderPrepaymentService.updateOrderPrepayment(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除预付款记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:delete')")
    public CommonResult<Boolean> deleteOrderPrepayment(@RequestParam("id") Long id) {
        orderPrepaymentService.deleteOrderPrepayment(id);
        return success(true);
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认预付款")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:update')")
    public CommonResult<Boolean> confirmPrepayment(@RequestParam("id") Long id) {
        orderPrepaymentService.confirmPrepayment(id, getLoginUserId());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得预付款记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:query')")
    public CommonResult<CrmOrderPrepaymentRespVO> getOrderPrepayment(@RequestParam("id") Long id) {
        CrmOrderPrepaymentDO orderPrepayment = orderPrepaymentService.getOrderPrepayment(id);
        return success(BeanUtils.toBean(orderPrepayment, CrmOrderPrepaymentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得预付款记录分页")
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:query')")
    public CommonResult<PageResult<CrmOrderPrepaymentRespVO>> getOrderPrepaymentPage(@Valid CrmOrderPrepaymentPageReqVO pageReqVO) {
        PageResult<CrmOrderPrepaymentDO> pageResult = orderPrepaymentService.getOrderPrepaymentPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmOrderPrepaymentRespVO.class));
    }

    @GetMapping("/list-by-customer-id")
    @Operation(summary = "获得客户的预付款记录列表")
    @Parameter(name = "customerId", description = "客户编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order-prepayment:query')")
    public CommonResult<List<CrmOrderPrepaymentRespVO>> getOrderPrepaymentListByCustomerId(@RequestParam("customerId") Long customerId) {
        List<CrmOrderPrepaymentDO> list = orderPrepaymentService.getOrderPrepaymentListByCustomerId(customerId);
        return success(BeanUtils.toBean(list, CrmOrderPrepaymentRespVO.class));
    }

}
