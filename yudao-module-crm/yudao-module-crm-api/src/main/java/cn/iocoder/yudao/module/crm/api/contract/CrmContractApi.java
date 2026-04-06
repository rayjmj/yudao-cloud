package cn.iocoder.yudao.module.crm.api.contract;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.api.contract.dto.CrmContractRespDTO;
import cn.iocoder.yudao.module.crm.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import cn.iocoder.yudao.module.crm.api.contract.dto.CrmContractProductRespDTO;

import java.util.Collection;
import java.util.List;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - CRM 合同")
public interface CrmContractApi {

    String PREFIX = ApiConstants.PREFIX + "/contract";

    @GetMapping(PREFIX + "/get")
    @Operation(summary = "通过合同编号查询合同")
    @Parameter(name = "id", description = "合同编号", example = "1", required = true)
    CommonResult<CrmContractRespDTO> getContract(@RequestParam("id") Long id);

    @GetMapping(PREFIX + "/list")
    @Operation(summary = "通过合同编号列表查询合同")
    @Parameter(name = "ids", description = "合同编号列表", example = "1,2", required = true)
    CommonResult<List<CrmContractRespDTO>> getContractList(@RequestParam("ids") Collection<Long> ids);

    @GetMapping(PREFIX + "/product-list")
    @Operation(summary = "获取合同产品明细列表")
    @Parameter(name = "contractId", description = "合同编号", example = "1", required = true)
    CommonResult<List<CrmContractProductRespDTO>> getContractProductList(@RequestParam("contractId") Long contractId);

}
