package cn.iocoder.yudao.module.crm.controller.admin.dealer;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.*;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerDO;
import cn.iocoder.yudao.module.crm.service.dealer.CrmDealerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 经销商")
@RestController
@RequestMapping("/crm/dealer")
@Validated
public class CrmDealerController {

    @Resource
    private CrmDealerService dealerService;

    @PostMapping("/create")
    @Operation(summary = "创建经销商")
    @PreAuthorize("@ss.hasPermission('crm:dealer:create')")
    public CommonResult<Long> createDealer(@Valid @RequestBody CrmDealerSaveReqVO createReqVO) {
        return success(dealerService.createDealer(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新经销商")
    @PreAuthorize("@ss.hasPermission('crm:dealer:update')")
    public CommonResult<Boolean> updateDealer(@Valid @RequestBody CrmDealerSaveReqVO updateReqVO) {
        dealerService.updateDealer(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除经销商")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:dealer:delete')")
    public CommonResult<Boolean> deleteDealer(@RequestParam("id") Long id) {
        dealerService.deleteDealer(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得经销商")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:dealer:query')")
    public CommonResult<CrmDealerRespVO> getDealer(@RequestParam("id") Long id) {
        CrmDealerDO dealer = dealerService.getDealer(id);
        return success(BeanUtils.toBean(dealer, CrmDealerRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得经销商分页")
    @PreAuthorize("@ss.hasPermission('crm:dealer:query')")
    public CommonResult<PageResult<CrmDealerRespVO>> getDealerPage(@Valid CrmDealerPageReqVO pageReqVO) {
        PageResult<CrmDealerDO> pageResult = dealerService.getDealerPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmDealerRespVO.class));
    }
}
