package cn.iocoder.yudao.module.bpm.controller.admin.attendance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.attendance.vo.*;
import cn.iocoder.yudao.module.bpm.dal.dataobject.attendance.BpmAttendanceRecordDO;
import cn.iocoder.yudao.module.bpm.service.attendance.BpmAttendanceRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 考勤打卡")
@RestController
@RequestMapping("/attendance/record")
@Validated
public class BpmAttendanceRecordController {

    @Resource
    private BpmAttendanceRecordService attendanceRecordService;

    @PostMapping("/check-in")
    @Operation(summary = "打卡（上班/下班/外出）")
    public CommonResult<BpmAttendanceCheckInRespVO> checkIn(@Valid @RequestBody BpmAttendanceCheckInReqVO reqVO) {
        return success(attendanceRecordService.checkIn(getLoginUserId(), reqVO));
    }

    @GetMapping("/today")
    @Operation(summary = "获取今日打卡状态")
    public CommonResult<BpmAttendanceTodayRespVO> getTodayAttendance() {
        return success(attendanceRecordService.getTodayAttendance(getLoginUserId()));
    }

    @GetMapping("/my-page")
    @Operation(summary = "我的打卡记录分页")
    public CommonResult<PageResult<BpmAttendanceRecordRespVO>> getMyRecordPage(@Valid BpmAttendanceRecordPageReqVO reqVO) {
        PageResult<BpmAttendanceRecordDO> pageResult = attendanceRecordService.getMyRecordPage(getLoginUserId(), reqVO);
        return success(BeanUtils.toBean(pageResult, BpmAttendanceRecordRespVO.class));
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('attendance:record:query')")
    @Operation(summary = "管理端打卡记录分页")
    public CommonResult<PageResult<BpmAttendanceRecordRespVO>> getRecordPage(@Valid BpmAttendanceRecordPageReqVO reqVO) {
        PageResult<BpmAttendanceRecordDO> pageResult = attendanceRecordService.getRecordPage(reqVO);
        return success(BeanUtils.toBean(pageResult, BpmAttendanceRecordRespVO.class));
    }

    @GetMapping("/export")
    @Operation(summary = "导出打卡记录 Excel")
    @PreAuthorize("@ss.hasPermission('attendance:record:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRecordExcel(@Valid BpmAttendanceRecordPageReqVO reqVO,
                                  HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<BpmAttendanceRecordDO> list = attendanceRecordService.getRecordPage(reqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "打卡记录.xls", "数据",
                BpmAttendanceRecordRespVO.class,
                BeanUtils.toBean(list, BpmAttendanceRecordRespVO.class));
    }

}
