package cn.iocoder.yudao.module.system.api.meeting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.api.meeting.dto.MeetingCreateReqDTO;
import cn.iocoder.yudao.module.system.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - 在线会议")
public interface MeetingApi {

    String PREFIX = ApiConstants.PREFIX + "/meeting";

    @PostMapping(PREFIX + "/create")
    @Operation(summary = "创建在线会议")
    CommonResult<Long> createMeeting(@Valid @RequestBody MeetingCreateReqDTO reqDTO,
                                     @Parameter(description = "组织者用户ID", required = true)
                                     @RequestParam("organizerId") Long organizerId);
}
