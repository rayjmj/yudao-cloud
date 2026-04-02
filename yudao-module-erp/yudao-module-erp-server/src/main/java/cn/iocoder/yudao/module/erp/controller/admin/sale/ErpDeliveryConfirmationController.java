package cn.iocoder.yudao.module.erp.controller.admin.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.sale.vo.delivery.ErpDeliveryConfirmationRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpDeliveryConfirmationDO;
import cn.iocoder.yudao.module.erp.service.sale.ErpDeliveryConfirmationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 签收确认")
@RestController
@RequestMapping("/erp/delivery-confirmation")
@Validated
public class ErpDeliveryConfirmationController {

    @Resource
    private ErpDeliveryConfirmationService confirmationService;

    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('erp:delivery-confirmation:create')")
    @Operation(summary = "创建签收确认记录")
    public CommonResult<Long> createConfirmation(@RequestParam("saleOutId") Long saleOutId,
                                                  @RequestParam("customerId") Long customerId,
                                                  @RequestParam(value = "creditTermDays", required = false) Integer creditTermDays) {
        return success(confirmationService.createConfirmation(saleOutId, customerId, creditTermDays));
    }

    @PostMapping("/confirm-by-sales")
    @PreAuthorize("@ss.hasPermission('erp:delivery-confirmation:update')")
    @Operation(summary = "销售代确认签收")
    public CommonResult<Boolean> confirmBySales(@RequestParam("id") Long id,
                                                 @RequestParam("signerName") String signerName) {
        confirmationService.confirmBySales(id, signerName);
        return success(true);
    }

    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('erp:delivery-confirmation:query')")
    @Operation(summary = "获得签收确认")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<ErpDeliveryConfirmationRespVO> getConfirmation(@RequestParam("id") Long id) {
        ErpDeliveryConfirmationDO confirmation = confirmationService.getConfirmation(id);
        return success(BeanUtils.toBean(confirmation, ErpDeliveryConfirmationRespVO.class));
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('erp:delivery-confirmation:query')")
    @Operation(summary = "获得签收确认分页")
    public CommonResult<PageResult<ErpDeliveryConfirmationRespVO>> getConfirmationPage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        PageResult<ErpDeliveryConfirmationDO> pageResult = confirmationService.getConfirmationPage(pageParam, customerId, status);
        return success(BeanUtils.toBean(pageResult, ErpDeliveryConfirmationRespVO.class));
    }
}
