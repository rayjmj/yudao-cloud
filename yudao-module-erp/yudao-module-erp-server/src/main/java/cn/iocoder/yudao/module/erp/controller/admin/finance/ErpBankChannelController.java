package cn.iocoder.yudao.module.erp.controller.admin.finance;

import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelPageReqVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelRespVO;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.bank.ErpBankChannelSaveReqVO;
import cn.iocoder.yudao.module.erp.dal.dataobject.finance.ErpBankChannelDO;
import cn.iocoder.yudao.module.erp.service.finance.ErpBankChannelService;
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

@Tag(name = "管理后台 - ERP 银行渠道")
@RestController
@RequestMapping("/erp/bank-channel")
@Validated
public class ErpBankChannelController {

    @Resource
    private ErpBankChannelService bankChannelService;

    @PostMapping("/create")
    @Operation(summary = "创建银行渠道")
    @PreAuthorize("@ss.hasPermission('erp:bank-channel:create')")
    public CommonResult<Long> createBankChannel(@Valid @RequestBody ErpBankChannelSaveReqVO createReqVO) {
        return success(bankChannelService.createBankChannel(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新银行渠道")
    @PreAuthorize("@ss.hasPermission('erp:bank-channel:update')")
    public CommonResult<Boolean> updateBankChannel(@Valid @RequestBody ErpBankChannelSaveReqVO updateReqVO) {
        bankChannelService.updateBankChannel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除银行渠道")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-channel:delete')")
    public CommonResult<Boolean> deleteBankChannel(@RequestParam("id") Long id) {
        bankChannelService.deleteBankChannel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得银行渠道")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp:bank-channel:query')")
    public CommonResult<ErpBankChannelRespVO> getBankChannel(@RequestParam("id") Long id) {
        ErpBankChannelDO channel = bankChannelService.getBankChannel(id);
        return success(BeanUtils.toBean(channel, ErpBankChannelRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得银行渠道分页")
    @PreAuthorize("@ss.hasPermission('erp:bank-channel:query')")
    public CommonResult<PageResult<ErpBankChannelRespVO>> getBankChannelPage(@Valid ErpBankChannelPageReqVO pageReqVO) {
        PageResult<ErpBankChannelDO> pageResult = bankChannelService.getBankChannelPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpBankChannelRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得银行渠道精简列表")
    public CommonResult<List<ErpBankChannelRespVO>> getBankChannelSimpleList() {
        List<ErpBankChannelDO> list = bankChannelService.getBankChannelListByStatus(CommonStatusEnum.ENABLE.getStatus());
        return success(BeanUtils.toBean(list, ErpBankChannelRespVO.class));
    }

}
