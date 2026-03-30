package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankTransferSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankAccountDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferDO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankTransferItemDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankAccountService;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankChannelService;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankTransferService;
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

@Tag(name = "管理后台 - ERP 银行转账指令")
@RestController
@RequestMapping("/erp/bank-transfer")
@Validated
public class ErpBankTransferController {

    @Resource
    private ErpBankTransferService bankTransferService;
    @Resource
    private ErpBankChannelService bankChannelService;
    @Resource
    private ErpBankAccountService bankAccountService;

    @PostMapping("/create")
    @Operation(summary = "创建转账指令")
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:create')")
    public CommonResult<Long> createBankTransfer(@Valid @RequestBody ErpBankTransferSaveReqVO createReqVO) {
        return success(bankTransferService.createBankTransfer(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新转账指令")
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:update')")
    public CommonResult<Boolean> updateBankTransfer(@Valid @RequestBody ErpBankTransferSaveReqVO updateReqVO) {
        bankTransferService.updateBankTransfer(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除转账指令")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:delete')")
    public CommonResult<Boolean> deleteBankTransfer(@RequestParam("id") Long id) {
        bankTransferService.deleteBankTransfer(id);
        return success(true);
    }

    @PostMapping("/submit")
    @Operation(summary = "提交转账指令到银行")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:submit')")
    public CommonResult<Boolean> submitBankTransfer(@RequestParam("id") Long id) {
        bankTransferService.submitBankTransfer(id);
        return success(true);
    }

    @PostMapping("/refresh-status")
    @Operation(summary = "刷新转账状态")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:query')")
    public CommonResult<Boolean> refreshBankTransferStatus(@RequestParam("id") Long id) {
        bankTransferService.refreshBankTransferStatus(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得转账指令")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:query')")
    public CommonResult<ErpBankTransferRespVO> getBankTransfer(@RequestParam("id") Long id) {
        ErpBankTransferDO transfer = bankTransferService.getBankTransfer(id);
        return success(buildBankTransferRespVO(transfer));
    }

    @GetMapping("/page")
    @Operation(summary = "获得转账指令分页")
    @PreAuthorize("@ss.hasPermission('erp:bank-transfer:query')")
    public CommonResult<PageResult<ErpBankTransferRespVO>> getBankTransferPage(@Valid ErpBankTransferPageReqVO pageReqVO) {
        PageResult<ErpBankTransferDO> pageResult = bankTransferService.getBankTransferPage(pageReqVO);
        return success(buildBankTransferPageVO(pageResult));
    }

    private PageResult<ErpBankTransferRespVO> buildBankTransferPageVO(PageResult<ErpBankTransferDO> pageResult) {
        List<ErpBankTransferRespVO> list = pageResult.getList().stream()
                .map(this::buildBankTransferRespVO).toList();
        return new PageResult<>(list, pageResult.getTotal());
    }

    private ErpBankTransferRespVO buildBankTransferRespVO(ErpBankTransferDO transfer) {
        if (transfer == null) {
            return null;
        }
        ErpBankTransferRespVO respVO = BeanUtils.toBean(transfer, ErpBankTransferRespVO.class);
        // 填充渠道名称
        ErpBankChannelDO channel = bankChannelService.getBankChannel(transfer.getChannelId());
        if (channel != null) {
            respVO.setChannelName(channel.getName());
        }
        // 填充银行账号
        ErpBankAccountDO bankAccount = bankAccountService.getBankAccount(transfer.getBankAccountId());
        if (bankAccount != null) {
            respVO.setBankAccountNo(bankAccount.getBankAccountNo());
        }
        // 填充明细
        List<ErpBankTransferItemDO> items = bankTransferService.getBankTransferItemListByTransferId(transfer.getId());
        respVO.setItems(BeanUtils.toBean(items, ErpBankTransferRespVO.Item.class));
        return respVO;
    }

}
