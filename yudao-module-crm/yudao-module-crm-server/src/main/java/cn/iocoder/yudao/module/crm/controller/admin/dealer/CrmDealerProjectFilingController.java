package cn.iocoder.yudao.module.crm.controller.admin.dealer;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.*;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerProjectFilingDO;
import cn.iocoder.yudao.module.crm.service.dealer.CrmDealerProjectFilingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 项目报备")
@RestController
@RequestMapping("/crm/dealer-filing")
@Validated
public class CrmDealerProjectFilingController {

    @Resource
    private CrmDealerProjectFilingService filingService;

    @PostMapping("/create")
    @Operation(summary = "创建项目报备")
    @PreAuthorize("@ss.hasPermission('crm:dealer-filing:create')")
    public CommonResult<Long> createFiling(@Valid @RequestBody CrmDealerProjectFilingSaveReqVO createReqVO) {
        return success(filingService.createFiling(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新项目报备")
    @PreAuthorize("@ss.hasPermission('crm:dealer-filing:update')")
    public CommonResult<Boolean> updateFiling(@Valid @RequestBody CrmDealerProjectFilingSaveReqVO updateReqVO) {
        filingService.updateFiling(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除项目报备")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:dealer-filing:delete')")
    public CommonResult<Boolean> deleteFiling(@RequestParam("id") Long id) {
        filingService.deleteFiling(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得项目报备")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:dealer-filing:query')")
    public CommonResult<CrmDealerProjectFilingRespVO> getFiling(@RequestParam("id") Long id) {
        CrmDealerProjectFilingDO filing = filingService.getFiling(id);
        return success(BeanUtils.toBean(filing, CrmDealerProjectFilingRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得项目报备分页")
    @PreAuthorize("@ss.hasPermission('crm:dealer-filing:query')")
    public CommonResult<PageResult<CrmDealerProjectFilingRespVO>> getFilingPage(@Valid CrmDealerProjectFilingPageReqVO pageReqVO) {
        PageResult<CrmDealerProjectFilingDO> pageResult = filingService.getFilingPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmDealerProjectFilingRespVO.class));
    }
}
