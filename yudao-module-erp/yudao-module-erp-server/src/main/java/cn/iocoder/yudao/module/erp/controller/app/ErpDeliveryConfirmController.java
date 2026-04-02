package cn.iocoder.yudao.module.erp.controller.app;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.sale.ErpDeliveryConfirmationDO;
import cn.iocoder.yudao.module.erp.service.sale.ErpDeliveryConfirmationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * H5 签收确认接口（经销商使用，凭token访问，不需要登录）
 */
@Tag(name = "H5 - 签收确认")
@RestController
@RequestMapping("/app/delivery-confirm")
@Validated
public class ErpDeliveryConfirmController {

    @Resource
    private ErpDeliveryConfirmationService confirmationService;

    @GetMapping("/{token}")
    @Operation(summary = "获取待签收信息")
    @Parameter(name = "token", description = "签收令牌", required = true)
    public CommonResult<DeliveryConfirmInfoVO> getConfirmInfo(@PathVariable("token") String token) {
        ErpDeliveryConfirmationDO confirmation = confirmationService.getConfirmationByToken(token);
        if (confirmation == null) {
            return CommonResult.error(1_030_904_001, "签收令牌无效或已过期");
        }
        DeliveryConfirmInfoVO vo = new DeliveryConfirmInfoVO();
        vo.setConfirmationNo(confirmation.getConfirmationNo());
        vo.setSaleOutId(confirmation.getSaleOutId());
        vo.setCustomerId(confirmation.getCustomerId());
        vo.setStatus(confirmation.getStatus());
        vo.setCreditTermDays(confirmation.getCreditTermDays());
        return success(vo);
    }

    @PostMapping("/{token}")
    @Operation(summary = "经销商H5签收确认")
    public CommonResult<Boolean> confirm(@PathVariable("token") String token,
                                          @RequestBody ConfirmReqVO reqVO) {
        confirmationService.confirmByToken(token, reqVO.getSignerName(), reqVO.getSignerPhone(), reqVO.getPhotoUrls());
        return success(true);
    }

    @Data
    public static class DeliveryConfirmInfoVO {
        private String confirmationNo;
        private Long saleOutId;
        private Long customerId;
        private Integer status;
        private Integer creditTermDays;
    }

    @Data
    public static class ConfirmReqVO {
        private String signerName;
        private String signerPhone;
        private String photoUrls;
    }
}
