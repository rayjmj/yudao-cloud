package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankStatementPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankStatementRespVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankStatementDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankReconcileService;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankStatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 银行流水")
@RestController
@RequestMapping("/erp/bank-statement")
@Validated
public class ErpBankStatementController {

    @Resource
    private ErpBankStatementService bankStatementService;
    @Resource
    private ErpBankReconcileService bankReconcileService;
    @Resource
    private ErpBankAccountService bankAccountService;

    @PostMapping("/fetch")
    @Operation(summary = "从银行拉取流水")
    @PreAuthorize("@ss.hasPermission('erp:bank-statement:fetch')")
    public CommonResult<Integer> fetchStatements(
            @RequestParam("bankAccountId") Long bankAccountId,
            @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return success(bankStatementService.fetchAndSaveStatements(bankAccountId, startDate, endDate));
    }

    @GetMapping("/get")
    @Operation(summary = "获得银行流水")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-statement:query')")
    public CommonResult<ErpBankStatementRespVO> getBankStatement(@RequestParam("id") Long id) {
        ErpBankStatementDO statement = bankStatementService.getBankStatement(id);
        return success(buildBankStatementRespVO(statement));
    }

    @GetMapping("/page")
    @Operation(summary = "获得银行流水分页")
    @PreAuthorize("@ss.hasPermission('erp:bank-statement:query')")
    public CommonResult<PageResult<ErpBankStatementRespVO>> getBankStatementPage(@Valid ErpBankStatementPageReqVO pageReqVO) {
        PageResult<ErpBankStatementDO> pageResult = bankStatementService.getBankStatementPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpBankStatementRespVO.class));
    }

    @PostMapping("/auto-reconcile")
    @Operation(summary = "自动对账")
    @Parameter(name = "bankAccountId", description = "银行账户编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-statement:reconcile')")
    public CommonResult<Integer> autoReconcile(@RequestParam("bankAccountId") Long bankAccountId) {
        return success(bankReconcileService.autoReconcile(bankAccountId));
    }

    @PostMapping("/manual-reconcile")
    @Operation(summary = "手动对账")
    @PreAuthorize("@ss.hasPermission('erp:bank-statement:reconcile')")
    public CommonResult<Boolean> manualReconcile(
            @RequestParam("statementId") Long statementId,
            @RequestParam("voucherType") String voucherType,
            @RequestParam("voucherId") Long voucherId) {
        bankReconcileService.manualReconcile(statementId, voucherType, voucherId);
        return success(true);
    }

    @PostMapping("/cancel-reconcile")
    @Operation(summary = "取消对账")
    @Parameter(name = "statementId", description = "流水编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-statement:reconcile')")
    public CommonResult<Boolean> cancelReconcile(@RequestParam("statementId") Long statementId) {
        bankReconcileService.cancelReconcile(statementId);
        return success(true);
    }

    private ErpBankStatementRespVO buildBankStatementRespVO(ErpBankStatementDO statement) {
        if (statement == null) {
            return null;
        }
        ErpBankStatementRespVO respVO = BeanUtils.toBean(statement, ErpBankStatementRespVO.class);
        ErpBankAccountDO bankAccount = bankAccountService.getBankAccount(statement.getBankAccountId());
        if (bankAccount != null) {
            respVO.setBankAccountNo(bankAccount.getBankAccountNo());
            respVO.setBankAccountName(bankAccount.getBankAccountName());
        }
        return respVO;
    }

}
