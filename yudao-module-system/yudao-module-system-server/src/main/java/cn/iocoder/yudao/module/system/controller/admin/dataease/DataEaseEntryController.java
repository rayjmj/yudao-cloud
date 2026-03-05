package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEntryItemVO;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - DataEase 报表入口")
@RestController
@RequestMapping("/system/dataease/entry")
@Validated
public class DataEaseEntryController {

    @Resource
    private DataEaseEntryService dataEaseEntryService;

    @GetMapping("/list")
    @Operation(summary = "获取当前用户有权限的报表入口列表（App 端用，仅仪表板不含数字大屏）")
    @PreAuthorize("@ss.hasPermission('system:dataease:access')")
    public CommonResult<List<DataEaseEntryItemVO>> getEntryList() {
        Long userId = getLoginUserId();
        List<DataEaseEntryItemVO> list = dataEaseEntryService.getEntryList(userId);
        return success(list);
    }
}
