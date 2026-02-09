package cn.iocoder.yudao.module.crm.controller.admin.order;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound.CrmChannelInboundPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.order.vo.inbound.CrmChannelInboundRespVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.order.CrmChannelInboundDO;
import cn.iocoder.yudao.module.crm.service.order.CrmChannelInboundService;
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

@Tag(name = "管理后台 - CRM 渠道入库")
@RestController
@RequestMapping("/crm/channel-inbound")
@Validated
public class CrmChannelInboundController {

    @Resource
    private CrmChannelInboundService channelInboundService;

    @GetMapping("/get")
    @Operation(summary = "获得渠道入库记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:channel-inbound:query')")
    public CommonResult<CrmChannelInboundRespVO> getChannelInbound(@RequestParam("id") Long id) {
        CrmChannelInboundDO channelInbound = channelInboundService.getChannelInbound(id);
        return success(BeanUtils.toBean(channelInbound, CrmChannelInboundRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得渠道入库记录分页")
    @PreAuthorize("@ss.hasPermission('crm:channel-inbound:query')")
    public CommonResult<PageResult<CrmChannelInboundRespVO>> getChannelInboundPage(@Valid CrmChannelInboundPageReqVO pageReqVO) {
        PageResult<CrmChannelInboundDO> pageResult = channelInboundService.getChannelInboundPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, CrmChannelInboundRespVO.class));
    }

    @GetMapping("/list-by-channel-id")
    @Operation(summary = "获得渠道的入库记录列表")
    @Parameter(name = "channelId", description = "渠道编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:channel-inbound:query')")
    public CommonResult<List<CrmChannelInboundRespVO>> getChannelInboundListByChannelId(@RequestParam("channelId") Long channelId) {
        List<CrmChannelInboundDO> list = channelInboundService.getChannelInboundListByChannelId(channelId);
        return success(BeanUtils.toBean(list, CrmChannelInboundRespVO.class));
    }

}
