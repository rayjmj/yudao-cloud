package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.glentry.ErpGlEntryRespVO;
import cn.iocoder.yudao.module.erp.service.finance.ErpGlEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 总账分录")
@RestController
@RequestMapping("/erp/gl-entry")
@Validated
public class ErpGlEntryController {

    @Resource
    private ErpGlEntryService glEntryService;

    @GetMapping("/page")
    @Operation(summary = "获得总账分录分页")
    @PreAuthorize("@ss.hasPermission('erp:gl-entry:query')")
    public CommonResult<PageResult<ErpGlEntryRespVO>> getGlEntryPage(@Valid ErpGlEntryPageReqVO pageReqVO) {
        return success(glEntryService.getGlEntryPage(pageReqVO));
    }

}
