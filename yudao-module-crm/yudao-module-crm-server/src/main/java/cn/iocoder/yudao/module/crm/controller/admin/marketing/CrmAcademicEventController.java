package cn.iocoder.yudao.module.crm.controller.admin.marketing;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.marketing.vo.MarketingAcademicEventSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingAcademicEventDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.marketing.MarketingEventParticipantDO;
import cn.iocoder.yudao.module.crm.service.marketing.MarketingAcademicEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 学术活动")
@RestController
@RequestMapping("/crm/academic-event")
public class CrmAcademicEventController {

    @Resource
    private MarketingAcademicEventService eventService;

    @PostMapping("/create")
    @Operation(summary = "创建学术活动")
    @PreAuthorize("@ss.hasPermission('crm:academic-event:create')")
    public CommonResult<Long> createEvent(@Valid @RequestBody MarketingAcademicEventSaveReqVO createReqVO) {
        return success(eventService.createEvent(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新学术活动")
    @PreAuthorize("@ss.hasPermission('crm:academic-event:update')")
    public CommonResult<Boolean> updateEvent(@Valid @RequestBody MarketingAcademicEventSaveReqVO updateReqVO) {
        eventService.updateEvent(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除学术活动")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:academic-event:delete')")
    public CommonResult<Boolean> deleteEvent(@RequestParam("id") Long id) {
        eventService.deleteEvent(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得学术活动")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:academic-event:query')")
    public CommonResult<MarketingAcademicEventRespVO> getEvent(@RequestParam("id") Long id) {
        MarketingAcademicEventDO event = eventService.getEvent(id);
        MarketingAcademicEventRespVO respVO = BeanUtils.toBean(event, MarketingAcademicEventRespVO.class);
        if (respVO != null) {
            List<MarketingEventParticipantDO> participants = eventService.getParticipantListByEventId(id);
            respVO.setParticipants(BeanUtils.toBean(participants, MarketingAcademicEventRespVO.ParticipantVO.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得学术活动分页")
    @PreAuthorize("@ss.hasPermission('crm:academic-event:query')")
    public CommonResult<PageResult<MarketingAcademicEventRespVO>> getEventPage(@Valid MarketingAcademicEventPageReqVO pageReqVO) {
        PageResult<MarketingAcademicEventDO> pageResult = eventService.getEventPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, MarketingAcademicEventRespVO.class));
    }

}
