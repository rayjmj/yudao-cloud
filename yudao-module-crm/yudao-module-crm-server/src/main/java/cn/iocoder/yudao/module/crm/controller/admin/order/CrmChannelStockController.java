package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock.CrmChannelStockPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.stock.CrmChannelStockRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelStockDO;
import cn.iocoder.yudao.module.crm.service.order.CrmChannelStockService;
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

@Tag(name = "管理后台 - CRM 渠道库存")
@RestController
@RequestMapping("/crm/channel-stock")
@Validated
public class CrmChannelStockController {

    @Resource
    private CrmChannelStockService channelStockService;

    @GetMapping("/get")
    @Operation(summary = "获得渠道库存")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:channel-stock:query')")
    public CommonResult<CrmChannelStockRespVO> getChannelStock(@RequestParam("id") Long id) {
        CrmChannelStockDO channelStock = channelStockService.getChannelStock(id);
        return success(BeanUtils.toBean(channelStock, CrmChannelStockRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得渠道库存分页")
    @PreAuthorize("@ss.hasPermission('crm:channel-stock:query')")
    public CommonResult<PageResult<CrmChannelStockRespVO>> getChannelStockPage(@Valid CrmChannelStockPageReqVO pageReqVO) {
        PageResult<CrmChannelStockDO> pageResult = channelStockService.getChannelStockPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmChannelStockRespVO.class));
    }

    @GetMapping("/list-by-channel-id")
    @Operation(summary = "获得渠道的库存列表")
    @Parameter(name = "channelId", description = "渠道编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:channel-stock:query')")
    public CommonResult<List<CrmChannelStockRespVO>> getChannelStockListByChannelId(@RequestParam("channelId") Long channelId) {
        List<CrmChannelStockDO> list = channelStockService.getChannelStockListByChannelId(channelId);
        return success(BeanUtils.toBean(list, CrmChannelStockRespVO.class));
    }

}
