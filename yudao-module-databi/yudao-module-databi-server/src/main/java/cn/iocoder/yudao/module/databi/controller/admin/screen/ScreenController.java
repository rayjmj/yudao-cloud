package cn.iocoder.yudao.module.databi.controller.admin.screen;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.screen.vo.ScreenComponentSaveReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.screen.vo.ScreenPageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.screen.vo.ScreenRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.screen.vo.ScreenSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenComponentDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenDO;
import cn.iocoder.yudao.module.databi.service.screen.ScreenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 大屏")
@RestController
@RequestMapping("/databi/screen")
@Validated
public class ScreenController {

    @Resource
    private ScreenService screenService;

    @PostMapping("/create")
    @Operation(summary = "创建大屏")
    @PreAuthorize("@ss.hasPermission('databi:screen:create')")
    public CommonResult<Long> createScreen(@Valid @RequestBody ScreenSaveReqVO createReqVO) {
        return success(screenService.createScreen(BeanUtils.toBean(createReqVO, ScreenDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新大屏")
    @PreAuthorize("@ss.hasPermission('databi:screen:update')")
    public CommonResult<Boolean> updateScreen(@Valid @RequestBody ScreenSaveReqVO updateReqVO) {
        screenService.updateScreen(BeanUtils.toBean(updateReqVO, ScreenDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除大屏")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:screen:delete')")
    public CommonResult<Boolean> deleteScreen(@RequestParam("id") Long id) {
        screenService.deleteScreen(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得大屏")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:screen:query')")
    public CommonResult<ScreenRespVO> getScreen(@RequestParam("id") Long id) {
        ScreenDO screen = screenService.getScreen(id);
        return success(BeanUtils.toBean(screen, ScreenRespVO.class));
    }

    @GetMapping("/detail")
    @Operation(summary = "获得大屏详情（含组件）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:screen:query')")
    public CommonResult<Map<String, Object>> getScreenDetail(@RequestParam("id") Long id) {
        return success(screenService.getDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得大屏分页")
    @PreAuthorize("@ss.hasPermission('databi:screen:query')")
    public CommonResult<PageResult<ScreenRespVO>> getScreenPage(@Valid ScreenPageReqVO pageReqVO) {
        PageResult<ScreenDO> pageResult = screenService.getScreenPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ScreenRespVO.class));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布大屏")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:screen:update')")
    public CommonResult<Boolean> publish(@RequestParam("id") Long id) {
        screenService.publish(id, true);
        return success(true);
    }

    @PostMapping("/revert")
    @Operation(summary = "撤销发布大屏")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:screen:update')")
    public CommonResult<Boolean> revert(@RequestParam("id") Long id) {
        screenService.revert(id);
        return success(true);
    }

    @PostMapping("/component/save-batch")
    @Operation(summary = "批量保存大屏组件")
    @PreAuthorize("@ss.hasPermission('databi:screen:update')")
    public CommonResult<Boolean> saveComponentsBatch(@RequestParam("screenId") Long screenId,
                                                     @Valid @RequestBody List<ScreenComponentSaveReqVO> components) {
        screenService.saveComponentsBatch(screenId, BeanUtils.toBean(components, ScreenComponentDO.class));
        return success(true);
    }

    @GetMapping("/component/list")
    @Operation(summary = "获得大屏组件列表")
    @Parameter(name = "screenId", description = "大屏编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:screen:query')")
    public CommonResult<List<ScreenComponentDO>> getComponentList(@RequestParam("screenId") Long screenId) {
        return success(screenService.getComponents(screenId));
    }

}
