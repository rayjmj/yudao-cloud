package cn.iocoder.yudao.module.crm.api.receivable;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.api.receivable.dto.CrmReceivableRespDTO;
import cn.iocoder.yudao.module.crm.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - CRM 回款")
public interface CrmReceivableApi {

    String PREFIX = ApiConstants.PREFIX + "/receivable";

    @GetMapping(PREFIX + "/get")
    @Operation(summary = "通过回款编号查询回款")
    @Parameter(name = "id", description = "回款编号", example = "1", required = true)
    CommonResult<CrmReceivableRespDTO> getReceivable(@RequestParam("id") Long id);

    @GetMapping(PREFIX + "/list")
    @Operation(summary = "通过回款编号列表查询回款")
    @Parameter(name = "ids", description = "回款编号列表", example = "1,2", required = true)
    CommonResult<List<CrmReceivableRespDTO>> getReceivableList(@RequestParam("ids") Collection<Long> ids);

    @PutMapping(PREFIX + "/update-erp-status")
    @Operation(summary = "更新回款的ERP收款状态（ERP审核通过后回调）")
    CommonResult<Boolean> updateReceivableErpStatus(@RequestParam("id") Long id,
                                                     @RequestParam("erpReceiptId") Long erpReceiptId);

}
