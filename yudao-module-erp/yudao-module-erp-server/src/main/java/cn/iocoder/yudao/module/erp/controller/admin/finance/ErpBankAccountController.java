package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountListReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankAccountSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpAccountDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankChannelService;
import cn.iocoder.yudao.module.erp.service.finance.ErpAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 银行账户")
@RestController
@RequestMapping("/erp/bank-account")
@Validated
public class ErpBankAccountController {

    @Resource
    private ErpBankAccountService bankAccountService;
    @Resource
    private ErpBankChannelService bankChannelService;
    @Resource
    private ErpAccountService accountService;

    @PostMapping("/create")
    @Operation(summary = "创建银行账户")
    @PreAuthorize("@ss.hasPermission('erp:bank-account:create')")
    public CommonResult<Long> createBankAccount(@Valid @RequestBody ErpBankAccountSaveReqVO createReqVO) {
        return success(bankAccountService.createBankAccount(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新银行账户")
    @PreAuthorize("@ss.hasPermission('erp:bank-account:update')")
    public CommonResult<Boolean> updateBankAccount(@Valid @RequestBody ErpBankAccountSaveReqVO updateReqVO) {
        bankAccountService.updateBankAccount(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除银行账户")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-account:delete')")
    public CommonResult<Boolean> deleteBankAccount(@RequestParam("id") Long id) {
        bankAccountService.deleteBankAccount(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得银行账户")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-account:query')")
    public CommonResult<ErpBankAccountRespVO> getBankAccount(@RequestParam("id") Long id) {
        ErpBankAccountDO bankAccount = bankAccountService.getBankAccount(id);
        return success(buildBankAccountRespVO(bankAccount));
    }

    @GetMapping("/page")
    @Operation(summary = "获得银行账户分页")
    @PreAuthorize("@ss.hasPermission('erp:bank-account:query')")
    public CommonResult<PageResult<ErpBankAccountRespVO>> getBankAccountPage(@Valid ErpBankAccountPageReqVO pageReqVO) {
        PageResult<ErpBankAccountDO> pageResult = bankAccountService.getBankAccountPage(pageReqVO);
        return success(new PageResult<>(
                pageResult.getList().stream().map(this::buildBankAccountRespVO).collect(Collectors.toList()),
                pageResult.getTotal()));
    }

    @GetMapping("/list")
    @Operation(summary = "获得银行账户列表")
    @PreAuthorize("@ss.hasPermission('erp:bank-account:query')")
    public CommonResult<List<ErpBankAccountRespVO>> getBankAccountList(@Valid ErpBankAccountListReqVO reqVO) {
        List<ErpBankAccountDO> list;
        if (reqVO.getChannelId() != null) {
            list = bankAccountService.getBankAccountListByChannelId(reqVO.getChannelId());
        } else {
            list = bankAccountService.getBankAccountListByStatus(reqVO.getStatus());
        }
        return success(list.stream().map(this::buildBankAccountRespVO).collect(Collectors.toList()));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得银行账户精简列表")
    public CommonResult<List<ErpBankAccountRespVO>> getBankAccountSimpleList() {
        List<ErpBankAccountDO> list = bankAccountService.getBankAccountListByStatus(CommonStatusEnum.ENABLE.getStatus());
        return success(list.stream().map(this::buildBankAccountRespVO).collect(Collectors.toList()));
    }

    private ErpBankAccountRespVO buildBankAccountRespVO(ErpBankAccountDO bankAccount) {
        if (bankAccount == null) {
            return null;
        }
        ErpBankAccountRespVO respVO = BeanUtils.toBean(bankAccount, ErpBankAccountRespVO.class);
        // 填充结算账户名称
        ErpAccountDO account = accountService.getAccount(bankAccount.getAccountId());
        if (account != null) {
            respVO.setAccountName(account.getName());
        }
        // 填充渠道名称
        ErpBankChannelDO channel = bankChannelService.getBankChannel(bankAccount.getChannelId());
        if (channel != null) {
            respVO.setChannelName(channel.getName());
        }
        return respVO;
    }

}
