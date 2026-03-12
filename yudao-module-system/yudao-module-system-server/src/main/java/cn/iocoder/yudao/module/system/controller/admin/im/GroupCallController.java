package cn.iocoder.yudao.module.system.controller.admin.im;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.GroupCallJoinReqVO;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.GroupCallStartReqVO;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.ImCallIdReqVO;
import cn.iocoder.yudao.module.system.controller.admin.im.vo.ImCallTokenRespVO;
import cn.iocoder.yudao.module.system.service.im.GroupCallService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 群聊通话")
@RestController
@RequestMapping("/system/im/group-call")
@Validated
public class GroupCallController {

    @Resource
    private GroupCallService groupCallService;

    @PostMapping("/start")
    @Operation(summary = "发起群通话")
    public CommonResult<ImCallTokenRespVO> start(@Valid @RequestBody GroupCallStartReqVO reqVO) {
        return success(groupCallService.startGroupCall(reqVO, getLoginUserId()));
    }

    @PostMapping("/join")
    @Operation(summary = "加入群通话")
    public CommonResult<ImCallTokenRespVO> join(@Valid @RequestBody GroupCallJoinReqVO reqVO) {
        return success(groupCallService.joinGroupCall(reqVO.getCallId(), getLoginUserId()));
    }

    @PostMapping("/leave")
    @Operation(summary = "离开群通话")
    public CommonResult<Boolean> leave(@Valid @RequestBody ImCallIdReqVO reqVO) {
        groupCallService.leaveGroupCall(reqVO.getCallId(), getLoginUserId());
        return success(true);
    }
}
