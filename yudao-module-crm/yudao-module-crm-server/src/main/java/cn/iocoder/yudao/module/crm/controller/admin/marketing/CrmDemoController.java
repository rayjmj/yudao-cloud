package cn.iocoder.yudao.module.crm.controller.admin.marketing;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoRecordSaveReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingDemoStockSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoRecordDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingDemoStockDO;
import cn.iocoder.yudao.module.crm.service.marketing.MarketingDemoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 试戴片/样品管理")
@RestController
@RequestMapping("/crm/demo")
public class CrmDemoController {

    @Resource
    private MarketingDemoService demoService;

    // ===== 试戴片库存 =====

    @PostMapping("/stock/create")
    @Operation(summary = "创建试戴片库存")
    @PreAuthorize("@ss.hasPermission('crm:demo-stock:create')")
    public CommonResult<Long> createDemoStock(@Valid @RequestBody MarketingDemoStockSaveReqVO createReqVO) {
        return success(demoService.createDemoStock(createReqVO));
    }

    @PutMapping("/stock/update")
    @Operation(summary = "更新试戴片库存")
    @PreAuthorize("@ss.hasPermission('crm:demo-stock:update')")
    public CommonResult<Boolean> updateDemoStock(@Valid @RequestBody MarketingDemoStockSaveReqVO updateReqVO) {
        demoService.updateDemoStock(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/stock/delete")
    @Operation(summary = "删除试戴片库存")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:demo-stock:delete')")
    public CommonResult<Boolean> deleteDemoStock(@RequestParam("id") Long id) {
        demoService.deleteDemoStock(id);
        return success(true);
    }

    @GetMapping("/stock/get")
    @Operation(summary = "获得试戴片库存")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:demo-stock:query')")
    public CommonResult<MarketingDemoStockDO> getDemoStock(@RequestParam("id") Long id) {
        return success(demoService.getDemoStock(id));
    }

    @GetMapping("/stock/page")
    @Operation(summary = "获得试戴片库存分页")
    @PreAuthorize("@ss.hasPermission('crm:demo-stock:query')")
    public CommonResult<PageResult<MarketingDemoStockDO>> getDemoStockPage(@Valid MarketingDemoStockPageReqVO pageReqVO) {
        return success(demoService.getDemoStockPage(pageReqVO));
    }

    // ===== 铺货记录 =====

    @PostMapping("/record/create")
    @Operation(summary = "创建铺货记录")
    @PreAuthorize("@ss.hasPermission('crm:demo-record:create')")
    public CommonResult<Long> createDemoRecord(@Valid @RequestBody MarketingDemoRecordSaveReqVO createReqVO) {
        return success(demoService.createDemoRecord(createReqVO));
    }

    @PutMapping("/record/update")
    @Operation(summary = "更新铺货记录")
    @PreAuthorize("@ss.hasPermission('crm:demo-record:update')")
    public CommonResult<Boolean> updateDemoRecord(@Valid @RequestBody MarketingDemoRecordSaveReqVO updateReqVO) {
        demoService.updateDemoRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/record/delete")
    @Operation(summary = "删除铺货记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:demo-record:delete')")
    public CommonResult<Boolean> deleteDemoRecord(@RequestParam("id") Long id) {
        demoService.deleteDemoRecord(id);
        return success(true);
    }

    @GetMapping("/record/get")
    @Operation(summary = "获得铺货记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:demo-record:query')")
    public CommonResult<MarketingDemoRecordDO> getDemoRecord(@RequestParam("id") Long id) {
        return success(demoService.getDemoRecord(id));
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得铺货记录分页")
    @PreAuthorize("@ss.hasPermission('crm:demo-record:query')")
    public CommonResult<PageResult<MarketingDemoRecordDO>> getDemoRecordPage(@Valid MarketingDemoRecordPageReqVO pageReqVO) {
        return success(demoService.getDemoRecordPage(pageReqVO));
    }

}
