package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.fiscalyear.ErpFiscalYearSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalPeriodDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFiscalYearDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpFiscalYearService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 会计年度")
@RestController
@RequestMapping("/erp/fiscal-year")
@Validated
public class ErpFiscalYearController {

    @Resource
    private ErpFiscalYearService fiscalYearService;

    @PostMapping("/create")
    @Operation(summary = "创建会计年度")
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:create')")
    public CommonResult<Long> createFiscalYear(@Valid @RequestBody ErpFiscalYearSaveReqVO createReqVO) {
        return success(fiscalYearService.createFiscalYear(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新会计年度")
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:update')")
    public CommonResult<Boolean> updateFiscalYear(@Valid @RequestBody ErpFiscalYearSaveReqVO updateReqVO) {
        fiscalYearService.updateFiscalYear(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会计年度")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:delete')")
    public CommonResult<Boolean> deleteFiscalYear(@RequestParam("id") Long id) {
        fiscalYearService.deleteFiscalYear(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会计年度")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:query')")
    public CommonResult<ErpFiscalYearRespVO> getFiscalYear(@RequestParam("id") Long id) {
        ErpFiscalYearDO fiscalYear = fiscalYearService.getFiscalYear(id);
        if (fiscalYear == null) {
            return success(null);
        }
        ErpFiscalYearRespVO respVO = BeanUtils.toBean(fiscalYear, ErpFiscalYearRespVO.class);
        // 查询会计期间
        List<ErpFiscalPeriodDO> periods = fiscalYearService.getFiscalPeriodListByYearId(id);
        respVO.setPeriods(BeanUtils.toBean(periods, ErpFiscalYearRespVO.Period.class));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得会计年度分页")
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:query')")
    public CommonResult<PageResult<ErpFiscalYearRespVO>> getFiscalYearPage(@Valid ErpFiscalYearPageReqVO pageReqVO) {
        PageResult<ErpFiscalYearDO> pageResult = fiscalYearService.getFiscalYearPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpFiscalYearRespVO.class));
    }

    @PutMapping("/update-closed")
    @Operation(summary = "关闭/打开会计年度")
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:update')")
    public CommonResult<Boolean> updateFiscalYearClosed(@RequestParam("id") Long id,
                                                        @RequestParam("closed") Boolean closed) {
        fiscalYearService.updateFiscalYearClosed(id, closed);
        return success(true);
    }

    @PutMapping("/update-period-closed")
    @Operation(summary = "关闭/打开会计期间")
    @PreAuthorize("@ss.hasPermission('erp:fiscal-year:update')")
    public CommonResult<Boolean> updateFiscalPeriodClosed(@RequestParam("periodId") Long periodId,
                                                          @RequestParam("closed") Boolean closed) {
        fiscalYearService.updateFiscalPeriodClosed(periodId, closed);
        return success(true);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得会计年度精简列表")
    public CommonResult<List<ErpFiscalYearRespVO>> getFiscalYearSimpleList() {
        List<ErpFiscalYearDO> list = fiscalYearService.getFiscalYearSimpleList();
        return success(BeanUtils.toBean(list, ErpFiscalYearRespVO.class));
    }

    @GetMapping("/period-list")
    @Operation(summary = "获得会计期间列表")
    @Parameter(name = "fiscalYearId", description = "会计年度编号", required = true)
    public CommonResult<List<ErpFiscalYearRespVO.Period>> getFiscalPeriodList(@RequestParam("fiscalYearId") Long fiscalYearId) {
        List<ErpFiscalPeriodDO> periods = fiscalYearService.getFiscalPeriodListByYearId(fiscalYearId);
        return success(BeanUtils.toBean(periods, ErpFiscalYearRespVO.Period.class));
    }

}
