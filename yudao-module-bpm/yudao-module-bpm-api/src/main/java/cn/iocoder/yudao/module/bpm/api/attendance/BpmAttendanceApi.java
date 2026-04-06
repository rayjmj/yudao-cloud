package cn.iocoder.yudao.module.bpm.api.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.bpm.api.attendance.dto.BpmAttendanceMonthlySummaryDTO;
import cn.iocoder.yudao.module.bpm.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - 考勤")
public interface BpmAttendanceApi {

    String PREFIX = ApiConstants.PREFIX + "/attendance";

    @GetMapping(PREFIX + "/monthly-summary")
    @Operation(summary = "获取员工月度考勤汇总")
    CommonResult<BpmAttendanceMonthlySummaryDTO> getMonthlySummary(
            @RequestParam("userId") Long userId,
            @RequestParam("month") String month);

}
