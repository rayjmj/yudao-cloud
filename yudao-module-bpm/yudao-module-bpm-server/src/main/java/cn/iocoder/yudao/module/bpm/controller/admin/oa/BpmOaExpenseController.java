package cn.iocoder.yudao.module.bpm.controller.admin.oa;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.oa.vo.BpmOaExpenseRespVO;
import cn.iocoder.yudao.module.bpm.controller.admin.oa.vo.BpmOaExpenseSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseDO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.oa.BpmOaExpenseItemDO;
import cn.iocoder.yudao.module.bpm.service.oa.BpmOaExpenseService;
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
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - OA 费用报销")
@RestController
@RequestMapping("/bpm/oa/expense")
@Validated
public class BpmOaExpenseController {

    @Resource
    private BpmOaExpenseService expenseService;

    @PostMapping("/create")
    @PreAuthorize("@ss.hasPermission('bpm:oa-expense:create')")
    @Operation(summary = "创建费用报销")
    public CommonResult<Long> createExpense(@Valid @RequestBody BpmOaExpenseSaveReqVO reqVO) {
        BpmOaExpenseDO expense = BeanUtils.toBean(reqVO, BpmOaExpenseDO.class);
        List<BpmOaExpenseItemDO> items = BeanUtils.toBean(reqVO.getItems(), BpmOaExpenseItemDO.class);
        return success(expenseService.createExpense(getLoginUserId(), expense, items));
    }

    @PutMapping("/update")
    @PreAuthorize("@ss.hasPermission('bpm:oa-expense:update')")
    @Operation(summary = "更新费用报销")
    public CommonResult<Boolean> updateExpense(@Valid @RequestBody BpmOaExpenseSaveReqVO reqVO) {
        BpmOaExpenseDO expense = BeanUtils.toBean(reqVO, BpmOaExpenseDO.class);
        List<BpmOaExpenseItemDO> items = BeanUtils.toBean(reqVO.getItems(), BpmOaExpenseItemDO.class);
        expenseService.updateExpense(expense, items);
        return success(true);
    }

    @PostMapping("/submit")
    @PreAuthorize("@ss.hasPermission('bpm:oa-expense:create')")
    @Operation(summary = "提交费用报销审批")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> submitExpense(@RequestParam("id") Long id) {
        expenseService.submitExpense(id, getLoginUserId());
        return success(true);
    }

    @DeleteMapping("/delete")
    @PreAuthorize("@ss.hasPermission('bpm:oa-expense:delete')")
    @Operation(summary = "删除费用报销")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<Boolean> deleteExpense(@RequestParam("id") Long id) {
        expenseService.deleteExpense(id);
        return success(true);
    }

    @GetMapping("/get")
    @PreAuthorize("@ss.hasPermission('bpm:oa-expense:query')")
    @Operation(summary = "获得费用报销")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<BpmOaExpenseRespVO> getExpense(@RequestParam("id") Long id) {
        BpmOaExpenseDO expense = expenseService.getExpense(id);
        BpmOaExpenseRespVO respVO = BeanUtils.toBean(expense, BpmOaExpenseRespVO.class);
        if (respVO != null) {
            List<BpmOaExpenseItemDO> items = expenseService.getExpenseItemList(id);
            respVO.setItems(BeanUtils.toBean(items, BpmOaExpenseRespVO.Item.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermission('bpm:oa-expense:query')")
    @Operation(summary = "获得费用报销分页")
    public CommonResult<PageResult<BpmOaExpenseRespVO>> getExpensePage(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        PageResult<BpmOaExpenseDO> pageResult = expenseService.getExpensePage(pageNo, pageSize, getLoginUserId(), status);
        return success(BeanUtils.toBean(pageResult, BpmOaExpenseRespVO.class));
    }
}
