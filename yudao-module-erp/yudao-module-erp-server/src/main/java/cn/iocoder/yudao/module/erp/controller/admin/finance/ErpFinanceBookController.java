package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpFinanceBookDO;
import cn.iocoder.yudao.module.erp.dal.mysql.finance.ErpFinanceBookMapper;
import cn.iocoder.yudao.module.erp.service.finance.ErpFinanceBookService;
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

@Tag(name = "管理后台 - ERP 账簿")
@RestController
@RequestMapping("/erp/finance-book")
@Validated
public class ErpFinanceBookController {

    @Resource
    private ErpFinanceBookService financeBookService;
    @Resource
    private ErpFinanceBookMapper financeBookMapper;

    @PostMapping("/create")
    @Operation(summary = "创建账簿")
    @PreAuthorize("@ss.hasPermission('erp:finance-book:create')")
    public CommonResult<Long> createFinanceBook(@Valid @RequestBody ErpFinanceBookDO createReq) {
        return success(financeBookService.createFinanceBook(createReq));
    }

    @PutMapping("/update")
    @Operation(summary = "更新账簿")
    @PreAuthorize("@ss.hasPermission('erp:finance-book:update')")
    public CommonResult<Boolean> updateFinanceBook(@Valid @RequestBody ErpFinanceBookDO updateReq) {
        financeBookService.updateFinanceBook(updateReq);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除账簿")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-book:delete')")
    public CommonResult<Boolean> deleteFinanceBook(@RequestParam("id") Long id) {
        financeBookService.deleteFinanceBook(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得账簿")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:finance-book:query')")
    public CommonResult<ErpFinanceBookDO> getFinanceBook(@RequestParam("id") Long id) {
        return success(financeBookService.getFinanceBook(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得账簿分页")
    @PreAuthorize("@ss.hasPermission('erp:finance-book:query')")
    public CommonResult<PageResult<ErpFinanceBookDO>> getFinanceBookPage(
            PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(financeBookMapper.selectPage(pageParam, name, status));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得已启用的账簿列表")
    public CommonResult<List<ErpFinanceBookDO>> getFinanceBookSimpleList() {
        return success(financeBookService.getSimpleList());
    }

}
