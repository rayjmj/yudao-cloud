package cn.iocoder.yudao.module.crm.controller.admin.dealer;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicyPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicyRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.dealer.vo.CrmDealerPricePolicySaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.dealer.CrmDealerPricePolicyDO;
import cn.iocoder.yudao.module.crm.service.dealer.CrmDealerPricePolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

@Tag(name = "管理后台 - CRM 经销商价格政策")
@RestController
@RequestMapping("/crm/dealer-price-policy")
@Validated
public class CrmDealerPricePolicyController {

    @Resource
    private CrmDealerPricePolicyService dealerPricePolicyService;

    @PostMapping("/create")
    @Operation(summary = "创建经销商价格政策")
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:create')")
    public CommonResult<Long> createDealerPricePolicy(@Valid @RequestBody CrmDealerPricePolicySaveReqVO createReqVO) {
        return success(dealerPricePolicyService.createDealerPricePolicy(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新经销商价格政策")
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:update')")
    public CommonResult<Boolean> updateDealerPricePolicy(@Valid @RequestBody CrmDealerPricePolicySaveReqVO updateReqVO) {
        dealerPricePolicyService.updateDealerPricePolicy(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除经销商价格政策")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:delete')")
    public CommonResult<Boolean> deleteDealerPricePolicy(@RequestParam("id") Long id) {
        dealerPricePolicyService.deleteDealerPricePolicy(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得经销商价格政策")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:query')")
    public CommonResult<CrmDealerPricePolicyRespVO> getDealerPricePolicy(@RequestParam("id") Long id) {
        CrmDealerPricePolicyDO pricePolicy = dealerPricePolicyService.getDealerPricePolicy(id);
        return success(BeanUtils.toBean(pricePolicy, CrmDealerPricePolicyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得经销商价格政策分页")
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:query')")
    public CommonResult<PageResult<CrmDealerPricePolicyRespVO>> getDealerPricePolicyPage(
            @Valid CrmDealerPricePolicyPageReqVO pageVO) {
        PageResult<CrmDealerPricePolicyDO> pageResult = dealerPricePolicyService.getDealerPricePolicyPage(pageVO);
        return success(BeanUtils.toBean(pageResult, CrmDealerPricePolicyRespVO.class));
    }

    @GetMapping("/list-by-dealer")
    @Operation(summary = "获得指定经销商的价格政策列表")
    @Parameter(name = "dealerId", description = "经销商编号", required = true, example = "200")
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:query')")
    public CommonResult<List<CrmDealerPricePolicyRespVO>> getDealerPricePolicyListByDealerId(
            @RequestParam("dealerId") Long dealerId) {
        List<CrmDealerPricePolicyDO> list = dealerPricePolicyService.getDealerPricePolicyListByDealerId(dealerId);
        return success(BeanUtils.toBean(list, CrmDealerPricePolicyRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出经销商价格政策 Excel")
    @PreAuthorize("@ss.hasPermission('crm:dealer-price-policy:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDealerPricePolicyExcel(@Valid CrmDealerPricePolicyPageReqVO exportReqVO,
                                             HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<CrmDealerPricePolicyDO> list = dealerPricePolicyService.getDealerPricePolicyPage(exportReqVO).getList();
        ExcelUtils.write(response, "经销商价格政策.xls", "数据", CrmDealerPricePolicyRespVO.class,
                BeanUtils.toBean(list, CrmDealerPricePolicyRespVO.class));
    }

}
