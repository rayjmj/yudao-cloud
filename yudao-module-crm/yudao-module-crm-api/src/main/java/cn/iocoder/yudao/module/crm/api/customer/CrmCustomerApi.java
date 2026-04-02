package cn.iocoder.yudao.module.crm.api.customer;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.collection.CollectionUtils;
import cn.iocoder.yudao.module.crm.api.customer.dto.CrmCustomerRespDTO;
import cn.iocoder.yudao.module.crm.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - CRM 客户")
public interface CrmCustomerApi {

    String PREFIX = ApiConstants.PREFIX + "/customer";

    @GetMapping(PREFIX + "/get")
    @Operation(summary = "通过客户编号查询客户")
    @Parameter(name = "id", description = "客户编号", example = "1", required = true)
    CommonResult<CrmCustomerRespDTO> getCustomer(@RequestParam("id") Long id);

    @GetMapping(PREFIX + "/list")
    @Operation(summary = "通过客户编号列表查询客户")
    @Parameter(name = "ids", description = "客户编号列表", example = "1,2", required = true)
    CommonResult<List<CrmCustomerRespDTO>> getCustomerList(@RequestParam("ids") Collection<Long> ids);

    /**
     * 获得客户 Map
     *
     * @param ids 客户编号列表
     * @return 客户 Map
     */
    default Map<Long, CrmCustomerRespDTO> getCustomerMap(Collection<Long> ids) {
        List<CrmCustomerRespDTO> customers = getCustomerList(ids).getCheckedData();
        return CollectionUtils.convertMap(customers, CrmCustomerRespDTO::getId);
    }

    @GetMapping(PREFIX + "/validate-credit")
    @Operation(summary = "校验客户信用额度")
    CommonResult<Boolean> validateCustomerCredit(@RequestParam("customerId") Long customerId,
                                                  @RequestParam("amount") java.math.BigDecimal amount);

    @PostMapping(PREFIX + "/add-used-credit")
    @Operation(summary = "增加客户已用信用额度")
    CommonResult<Boolean> addUsedCredit(@RequestParam("customerId") Long customerId,
                                        @RequestParam("amount") java.math.BigDecimal amount);

    @PostMapping(PREFIX + "/deduct-used-credit")
    @Operation(summary = "减少客户已用信用额度")
    CommonResult<Boolean> deductUsedCredit(@RequestParam("customerId") Long customerId,
                                            @RequestParam("amount") java.math.BigDecimal amount);

}
