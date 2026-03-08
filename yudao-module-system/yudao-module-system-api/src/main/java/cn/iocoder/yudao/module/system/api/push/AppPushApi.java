package cn.iocoder.yudao.module.system.api.push;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendReqDTO;
import cn.iocoder.yudao.module.system.api.push.dto.AppPushSendToAllReqDTO;
import cn.iocoder.yudao.module.system.enums.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

@FeignClient(name = ApiConstants.NAME)
@Tag(name = "RPC 服务 - App 推送")
public interface AppPushApi {

    String PREFIX = ApiConstants.PREFIX + "/push";

    @PostMapping(PREFIX + "/send-to-admin")
    @Operation(summary = "发送推送给 Admin 用户（如审批通知）")
    CommonResult<Boolean> sendPushToAdmin(@Valid @RequestBody AppPushSendReqDTO reqDTO);

    @PostMapping(PREFIX + "/send-to-all-admins")
    @Operation(summary = "发送推送给全体 Admin 用户（如公告、新闻）")
    CommonResult<Integer> sendPushToAllAdmins(@Valid @RequestBody AppPushSendToAllReqDTO reqDTO);

}
