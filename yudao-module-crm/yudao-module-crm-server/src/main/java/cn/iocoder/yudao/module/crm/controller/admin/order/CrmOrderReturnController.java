package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.returns.CrmOrderReturnSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmOrderReturnProductDO;
import cn.iocoder.yudao.module.crm.service.order.CrmOrderReturnService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - CRM 退货管理")
@RestController
@RequestMapping("/crm/order-return")
@Validated
public class CrmOrderReturnController {

    @Resource
    private CrmOrderReturnService orderReturnService;

    @PostMapping("/create")
    @Operation(summary = "创建退货单")
    @PreAuthorize("@ss.hasPermission('crm:order-return:create')")
    public CommonResult<Long> createOrderReturn(@Valid @RequestBody CrmOrderReturnSaveReqVO createReqVO) {
        return success(orderReturnService.createOrderReturn(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新退货单")
    @PreAuthorize("@ss.hasPermission('crm:order-return:update')")
    public CommonResult<Boolean> updateOrderReturn(@Valid @RequestBody CrmOrderReturnSaveReqVO updateReqVO) {
        orderReturnService.updateOrderReturn(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除退货单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order-return:delete')")
    public CommonResult<Boolean> deleteOrderReturn(@RequestParam("id") Long id) {
        orderReturnService.deleteOrderReturn(id);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交退货申请")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:order-return:update')")
    public CommonResult<Boolean> submitOrderReturn(@RequestParam("id") Long id) {
        orderReturnService.submitOrderReturn(id);
        return success(true);
    }

    @PutMapping("/audit")
    @Operation(summary = "审核退货单")
    @Parameters({
            @Parameter(name = "id", description = "编号", required = true),
            @Parameter(name = "status", description = "审核状态：4-通过 6-拒绝", required = true),
            @Parameter(name = "remark", description = "审核备注")
    })
    @PreAuthorize("@ss.hasPermission('crm:order-return:audit')")
    public CommonResult<Boolean> auditOrderReturn(@RequestParam("id") Long id,
                                                  @RequestParam("status") Integer status,
                                                  @RequestParam(value = "remark", required = false) String remark) {
        orderReturnService.auditOrderReturn(id, status, remark, getLoginUserId());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得退货单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:order-return:query')")
    public CommonResult<CrmOrderReturnRespVO> getOrderReturn(@RequestParam("id") Long id) {
        CrmOrderReturnDO orderReturn = orderReturnService.getOrderReturn(id);
        if (orderReturn == null) {
            return success(null);
        }
        // 拼接产品信息
        CrmOrderReturnRespVO respVO = BeanUtils.toBean(orderReturn, CrmOrderReturnRespVO.class);
        List<CrmOrderReturnProductDO> products = orderReturnService.getOrderReturnProductListByReturnId(id);
        if (CollUtil.isNotEmpty(products)) {
            respVO.setProducts(BeanUtils.toBean(products, CrmOrderReturnRespVO.Product.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得退货单分页")
    @PreAuthorize("@ss.hasPermission('crm:order-return:query')")
    public CommonResult<PageResult<CrmOrderReturnRespVO>> getOrderReturnPage(@Valid CrmOrderReturnPageReqVO pageReqVO) {
        PageResult<CrmOrderReturnDO> pageResult = orderReturnService.getOrderReturnPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmOrderReturnRespVO.class));
    }

}
