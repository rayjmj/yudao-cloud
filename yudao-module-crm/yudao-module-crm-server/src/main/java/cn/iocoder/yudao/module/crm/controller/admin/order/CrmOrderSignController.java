package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.sign.CrmOrderSignSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderSignDO;
import cn.iocoder.yudao.module.crm.service.order.CrmOrderSignService;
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

@Tag(name = "管理后台 - CRM 订单签收")
@RestController
@RequestMapping("/crm/order-sign")
@Validated
public class CrmOrderSignController {

    @Resource
    private CrmOrderSignService orderSignService;

    @PostMapping("/create")
    @Operation(summary = "创建订单签收记录")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:create')")
    public CommonResult<Long> createOrderSign(@Valid @RequestBody CrmOrderSignSaveReqVO createReqVO) {
        return success(orderSignService.createOrderSign(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新订单签收记录")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:update')")
    public CommonResult<Boolean> updateOrderSign(@Valid @RequestBody CrmOrderSignSaveReqVO updateReqVO) {
        orderSignService.updateOrderSign(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除订单签收记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order-sign:delete')")
    public CommonResult<Boolean> deleteOrderSign(@RequestParam("id") Long id) {
        orderSignService.deleteOrderSign(id);
        return success(true);
    }

    @PutMapping("/confirm")
    @Operation(summary = "确认签收")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:update')")
    public CommonResult<Boolean> confirmSign(@RequestParam("id") Long id,
                                             @RequestParam(value = "signImages", required = false) String signImages,
                                             @RequestParam(value = "signRemark", required = false) String signRemark) {
        orderSignService.confirmSign(id, signImages, signRemark, getLoginUserId());
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "拒收")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:update')")
    public CommonResult<Boolean> rejectSign(@RequestParam("id") Long id,
                                            @RequestParam(value = "signRemark", required = false) String signRemark) {
        orderSignService.rejectSign(id, signRemark, getLoginUserId());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得订单签收记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:query')")
    public CommonResult<CrmOrderSignRespVO> getOrderSign(@RequestParam("id") Long id) {
        CrmOrderSignDO orderSign = orderSignService.getOrderSign(id);
        return success(BeanUtils.toBean(orderSign, CrmOrderSignRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得订单签收记录分页")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:query')")
    public CommonResult<PageResult<CrmOrderSignRespVO>> getOrderSignPage(@Valid CrmOrderSignPageReqVO pageReqVO) {
        PageResult<CrmOrderSignDO> pageResult = orderSignService.getOrderSignPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmOrderSignRespVO.class));
    }

    @GetMapping("/list-by-order-id")
    @Operation(summary = "获得订单的签收记录列表")
    @Parameter(name = "orderId", description = "订单编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order-sign:query')")
    public CommonResult<List<CrmOrderSignRespVO>> getOrderSignListByOrderId(@RequestParam("orderId") Long orderId) {
        List<CrmOrderSignDO> list = orderSignService.getOrderSignListByOrderId(orderId);
        return success(BeanUtils.toBean(list, CrmOrderSignRespVO.class));
    }

}
