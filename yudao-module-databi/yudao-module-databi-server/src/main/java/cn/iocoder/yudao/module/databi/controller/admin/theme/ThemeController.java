package cn.iocoder.yudao.module.databi.controller.admin.theme;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.theme.vo.ThemeRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.theme.vo.ThemeSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.theme.ThemeDO;
import cn.iocoder.yudao.module.databi.service.theme.ThemeService;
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

@Tag(name = "管理后台 - DataBI 主题")
@RestController
@RequestMapping("/databi/theme")
@Validated
public class ThemeController {

    @Resource
    private ThemeService themeService;

    @PostMapping("/create")
    @Operation(summary = "创建主题")
    @PreAuthorize("@ss.hasPermission('databi:theme:create')")
    public CommonResult<Long> createTheme(@Valid @RequestBody ThemeSaveReqVO createReqVO) {
        return success(themeService.createTheme(BeanUtils.toBean(createReqVO, ThemeDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新主题")
    @PreAuthorize("@ss.hasPermission('databi:theme:update')")
    public CommonResult<Boolean> updateTheme(@Valid @RequestBody ThemeSaveReqVO updateReqVO) {
        themeService.updateTheme(BeanUtils.toBean(updateReqVO, ThemeDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除主题")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:theme:delete')")
    public CommonResult<Boolean> deleteTheme(@RequestParam("id") Long id) {
        themeService.deleteTheme(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得主题列表")
    @PreAuthorize("@ss.hasPermission('databi:theme:query')")
    public CommonResult<List<ThemeRespVO>> getThemeList() {
        List<ThemeDO> list = themeService.getList();
        return success(BeanUtils.toBean(list, ThemeRespVO.class));
    }

    @PostMapping("/activate")
    @Operation(summary = "激活主题")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:theme:update')")
    public CommonResult<Boolean> activateTheme(@RequestParam("id") Long id) {
        themeService.activate(id);
        return success(true);
    }

}
