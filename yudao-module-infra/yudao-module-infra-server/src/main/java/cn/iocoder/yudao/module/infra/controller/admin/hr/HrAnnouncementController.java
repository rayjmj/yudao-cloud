package cn.iocoder.yudao.module.infra.controller.admin.hr;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementPageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementRespVO;
import cn.iocoder.yudao.module.infra.controller.admin.hr.vo.HrAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.hr.HrAnnouncementDO;
import cn.iocoder.yudao.module.infra.service.hr.HrAnnouncementService;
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

@Tag(name = "管理后台 - HR 公告")
@RestController
@RequestMapping("/hr/announcement")
@Validated
public class HrAnnouncementController {

    @Resource
    private HrAnnouncementService hrAnnouncementService;

    @PostMapping("/create")
    @Operation(summary = "创建公告")
    @PreAuthorize("@ss.hasPermission('hr:announcement:create')")
    public CommonResult<Long> createAnnouncement(@Valid @RequestBody HrAnnouncementSaveReqVO createReqVO) {
        return success(hrAnnouncementService.createAnnouncement(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新公告")
    @PreAuthorize("@ss.hasPermission('hr:announcement:update')")
    public CommonResult<Boolean> updateAnnouncement(@Valid @RequestBody HrAnnouncementSaveReqVO updateReqVO) {
        hrAnnouncementService.updateAnnouncement(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除公告")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:announcement:delete')")
    public CommonResult<Boolean> deleteAnnouncement(@RequestParam("id") Long id) {
        hrAnnouncementService.deleteAnnouncement(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除公告")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('hr:announcement:delete')")
    public CommonResult<Boolean> deleteAnnouncementList(@RequestParam("ids") List<Long> ids) {
        hrAnnouncementService.deleteAnnouncementList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得公告")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('hr:announcement:query')")
    public CommonResult<HrAnnouncementRespVO> getAnnouncement(@RequestParam("id") Long id) {
        HrAnnouncementDO announcement = hrAnnouncementService.getAnnouncement(id);
        return success(BeanUtils.toBean(announcement, HrAnnouncementRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得公告分页")
    @PreAuthorize("@ss.hasPermission('hr:announcement:query')")
    public CommonResult<PageResult<HrAnnouncementRespVO>> getAnnouncementPage(@Valid HrAnnouncementPageReqVO pageReqVO) {
        PageResult<HrAnnouncementDO> pageResult = hrAnnouncementService.getAnnouncementPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, HrAnnouncementRespVO.class));
    }

    @GetMapping("/page-open")
    @Operation(summary = "获得公告分页（仅开启状态，供 App 端使用）")
    @PreAuthorize("@ss.hasPermission('hr:announcement:query')")
    public CommonResult<PageResult<HrAnnouncementRespVO>> getAnnouncementPageOpen(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title) {
        HrAnnouncementPageReqVO req = new HrAnnouncementPageReqVO();
        req.setPageNo(pageNo);
        req.setPageSize(pageSize);
        req.setTitle(title);
        req.setStatus(1);
        PageResult<HrAnnouncementDO> pageResult = hrAnnouncementService.getAnnouncementPage(req);
        return success(BeanUtils.toBean(pageResult, HrAnnouncementRespVO.class));
    }
}
