package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountListReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.chartofaccount.ErpChartOfAccountSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpChartOfAccountDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpChartOfAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 会计科目")
@RestController
@RequestMapping("/erp/chart-of-account")
@Validated
public class ErpChartOfAccountController {

    @Resource
    private ErpChartOfAccountService chartOfAccountService;

    @PostMapping("/create")
    @Operation(summary = "创建会计科目")
    @PreAuthorize("@ss.hasPermission('erp:chart-of-account:create')")
    public CommonResult<Long> createChartOfAccount(@Valid @RequestBody ErpChartOfAccountSaveReqVO createReqVO) {
        return success(chartOfAccountService.createChartOfAccount(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新会计科目")
    @PreAuthorize("@ss.hasPermission('erp:chart-of-account:update')")
    public CommonResult<Boolean> updateChartOfAccount(@Valid @RequestBody ErpChartOfAccountSaveReqVO updateReqVO) {
        chartOfAccountService.updateChartOfAccount(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会计科目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:chart-of-account:delete')")
    public CommonResult<Boolean> deleteChartOfAccount(@RequestParam("id") Long id) {
        chartOfAccountService.deleteChartOfAccount(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得会计科目")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp:chart-of-account:query')")
    public CommonResult<ErpChartOfAccountRespVO> getChartOfAccount(@RequestParam("id") Long id) {
        ErpChartOfAccountDO account = chartOfAccountService.getChartOfAccount(id);
        return success(BeanUtils.toBean(account, ErpChartOfAccountRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获得会计科目树形列表")
    @PreAuthorize("@ss.hasPermission('erp:chart-of-account:query')")
    public CommonResult<List<ErpChartOfAccountRespVO>> getChartOfAccountTree(@Valid ErpChartOfAccountListReqVO reqVO) {
        List<ErpChartOfAccountDO> list = chartOfAccountService.getChartOfAccountList(reqVO);
        List<ErpChartOfAccountRespVO> voList = BeanUtils.toBean(list, ErpChartOfAccountRespVO.class);
        // 构建树形结构
        return success(buildTree(voList));
    }

    @GetMapping("/list")
    @Operation(summary = "获得会计科目平铺列表")
    @PreAuthorize("@ss.hasPermission('erp:chart-of-account:query')")
    public CommonResult<List<ErpChartOfAccountRespVO>> getChartOfAccountList(@Valid ErpChartOfAccountListReqVO reqVO) {
        List<ErpChartOfAccountDO> list = chartOfAccountService.getChartOfAccountList(reqVO);
        return success(BeanUtils.toBean(list, ErpChartOfAccountRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得会计科目精简列表（可过账的叶子科目）")
    public CommonResult<List<ErpChartOfAccountRespVO>> getChartOfAccountSimpleList() {
        ErpChartOfAccountListReqVO reqVO = new ErpChartOfAccountListReqVO();
        reqVO.setStatus(0);
        List<ErpChartOfAccountDO> list = chartOfAccountService.getChartOfAccountList(reqVO);
        // 只返回叶子科目（非科目组）
        list = list.stream().filter(a -> !Boolean.TRUE.equals(a.getIsGroup())).toList();
        return success(BeanUtils.toBean(list, ErpChartOfAccountRespVO.class));
    }

    // ========== 工具方法 ==========

    private List<ErpChartOfAccountRespVO> buildTree(List<ErpChartOfAccountRespVO> list) {
        Map<Long, List<ErpChartOfAccountRespVO>> childrenMap = list.stream()
                .collect(Collectors.groupingBy(ErpChartOfAccountRespVO::getParentId));
        List<ErpChartOfAccountRespVO> roots = new ArrayList<>();
        for (ErpChartOfAccountRespVO vo : list) {
            vo.setChildren(childrenMap.get(vo.getId()));
            if (vo.getParentId() == null || vo.getParentId() == 0L) {
                roots.add(vo);
            }
        }
        return roots;
    }

}
