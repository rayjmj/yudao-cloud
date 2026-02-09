package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.BpmAttendanceCorrectionCreateReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceCorrectionDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceCorrectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 补卡申请")
@RestController
@RequestMapping("/attendance/correction")
@Validated
public class BpmAttendanceCorrectionController {

    @Resource
    private BpmAttendanceCorrectionService correctionService;

    @PostMapping("/create")
    @Operation(summary = "发起补卡申请")
    public CommonResult<Long> createCorrection(@Valid @RequestBody BpmAttendanceCorrectionCreateReqVO reqVO) {
        return success(correctionService.createCorrection(getLoginUserId(), reqVO));
    }

    @GetMapping("/my-page")
    @Operation(summary = "我的补卡申请列表")
    public CommonResult<PageResult<BpmAttendanceCorrectionDO>> getMyCorrectionPage(@Valid PageParam pageParam) {
        return success(correctionService.getMyCorrectionPage(getLoginUserId(), pageParam));
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('attendance:correction:query')")
    @Operation(summary = "管理端补卡申请列表")
    public CommonResult<PageResult<BpmAttendanceCorrectionDO>> getCorrectionPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(correctionService.getCorrectionPage(pageParam, status));
    }

}
