package cn.iocoder.yudao.module.crm.api.business;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.crm.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - CRM 商机自动创建")
public interface CrmBusinessApi {

    String PREFIX = ApiConstants.PREFIX + "/business";

    @PostMapping(PREFIX + "/create-from-attendance")
    @Operation(summary = "根据考勤打卡自动创建商机")
    CommonResult<Boolean> createBusinessFromAttendance(@RequestParam("userId") Long userId,
                                                       @RequestParam(value = "customerId", required = false) Long customerId,
                                                       @RequestParam("location") String location);
}
