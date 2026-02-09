package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.balance.CrmBalanceRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.balance.CrmBalanceRecordRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmBalanceRecordDO;
import cn.iocoder.yudao.module.crm.service.order.CrmBalanceRecordService;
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

@Tag(name = "管理后台 - CRM 余额流水")
@RestController
@RequestMapping("/crm/balance-record")
@Validated
public class CrmBalanceRecordController {

    @Resource
    private CrmBalanceRecordService balanceRecordService;

    @GetMapping("/get")
    @Operation(summary = "获得余额流水")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:balance-record:query')")
    public CommonResult<CrmBalanceRecordRespVO> getBalanceRecord(@RequestParam("id") Long id) {
        CrmBalanceRecordDO balanceRecord = balanceRecordService.getBalanceRecord(id);
        return success(BeanUtils.toBean(balanceRecord, CrmBalanceRecordRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得余额流水分页")
    @PreAuthorize("@ss.hasPermission('crm:balance-record:query')")
    public CommonResult<PageResult<CrmBalanceRecordRespVO>> getBalanceRecordPage(@Valid CrmBalanceRecordPageReqVO pageReqVO) {
        PageResult<CrmBalanceRecordDO> pageResult = balanceRecordService.getBalanceRecordPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmBalanceRecordRespVO.class));
    }

    @GetMapping("/list-by-customer-id")
    @Operation(summary = "获得客户的余额流水列表")
    @Parameter(name = "customerId", description = "客户编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:balance-record:query')")
    public CommonResult<List<CrmBalanceRecordRespVO>> getBalanceRecordListByCustomerId(@RequestParam("customerId") Long customerId) {
        List<CrmBalanceRecordDO> list = balanceRecordService.getBalanceRecordListByCustomerId(customerId);
        return success(BeanUtils.toBean(list, CrmBalanceRecordRespVO.class));
    }

}
