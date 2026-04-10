package cn.iocoder.yudao.module.bpm.controller.admin.oa;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.oa.vo.BpmOaPaymentRequestRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.oa.vo.BpmOaPaymentRequestSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaPaymentRequestDO;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaPaymentRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - OA 付款申请")
@RestController
@RequestMapping("/bpm/oa/payment-request")
@Validated
public class BpmOaPaymentRequestController {

    @Resource
    private BpmOaPaymentRequestService paymentRequestService;

    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('bpm:oa-payment-request:create')")
    @Operation(summary = "创建付款申请")
    public CommonResult<Long> createPaymentRequest(@Valid @RequestBody BpmOaPaymentRequestSaveReqVO reqVO) {
        BpmOaPaymentRequestDO request = BeanUtils.toBean(reqVO, BpmOaPaymentRequestDO.class);
        return success(paymentRequestService.createPaymentRequest(request));
    }

    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('bpm:oa-payment-request:update')")
    @Operation(summary = "更新付款申请")
    public CommonResult<Boolean> updatePaymentRequest(@Valid @RequestBody BpmOaPaymentRequestSaveReqVO reqVO) {
        BpmOaPaymentRequestDO request = BeanUtils.toBean(reqVO, BpmOaPaymentRequestDO.class);
        paymentRequestService.updatePaymentRequest(request);
        return success(true);
    }

    @PostMapping("/submit")
    @PreAuthorize("@ss.hasPermission('bpm:oa-payment-request:create')")
    @Operation(summary = "提交付款申请审批")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> submitPaymentRequest(@RequestParam("id") Long id) {
        paymentRequestService.submitPaymentRequest(id, getLoginUserId());
        return success(true);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('bpm:oa-payment-request:delete')")
    @Operation(summary = "删除付款申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> deletePaymentRequest(@RequestParam("id") Long id) {
        paymentRequestService.deletePaymentRequest(id);
        return success(true);
    }

    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('bpm:oa-payment-request:query')")
    @Operation(summary = "获得付款申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<BpmOaPaymentRequestRespVO> getPaymentRequest(@RequestParam("id") Long id) {
        BpmOaPaymentRequestDO request = paymentRequestService.getPaymentRequest(id);
        return success(BeanUtils.toBean(request, BpmOaPaymentRequestRespVO.class));
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('bpm:oa-payment-request:query')")
    @Operation(summary = "获得付款申请分页")
    public CommonResult<PageResult<BpmOaPaymentRequestRespVO>> getPaymentRequestPage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        PageResult<BpmOaPaymentRequestDO> pageResult = paymentRequestService.getPaymentRequestPage(pageNo, pageSize, getLoginUserId(), status);
        return success(BeanUtils.toBean(pageResult, BpmOaPaymentRequestRespVO.class));
    }
}
