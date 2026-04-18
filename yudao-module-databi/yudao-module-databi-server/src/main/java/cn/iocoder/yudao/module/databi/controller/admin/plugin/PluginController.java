package cn.iocoder.yudao.module.databi.controller.admin.plugin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.plugin.vo.PluginRespVO;
import cn.iocoder.yudao.module.databi.controller.admin.plugin.vo.PluginSaveReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.plugin.PluginDO;
import cn.iocoder.yudao.module.databi.dal.mysql.plugin.PluginMapper;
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

@Tag(name = "管理后台 - DataBI 插件")
@RestController
@RequestMapping("/databi/plugin")
@Validated
public class PluginController {

    @Resource
    private PluginMapper pluginMapper;

    @PostMapping("/create")
    @Operation(summary = "创建插件")
    @PreAuthorize("@ss.hasPermission('databi:plugin:create')")
    public CommonResult<Long> createPlugin(@Valid @RequestBody PluginSaveReqVO createReqVO) {
        PluginDO plugin = BeanUtils.toBean(createReqVO, PluginDO.class);
        plugin.setEnabled(true);
        pluginMapper.insert(plugin);
        return success(plugin.getId());
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除插件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:plugin:delete')")
    public CommonResult<Boolean> deletePlugin(@RequestParam("id") Long id) {
        pluginMapper.deleteById(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得插件列表")
    @PreAuthorize("@ss.hasPermission('databi:plugin:query')")
    public CommonResult<List<PluginRespVO>> getPluginList() {
        List<PluginDO> list = pluginMapper.selectList();
        return success(BeanUtils.toBean(list, PluginRespVO.class));
    }

    @PostMapping("/toggle")
    @Operation(summary = "启用/禁用插件")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('databi:plugin:update')")
    public CommonResult<Boolean> togglePlugin(@RequestParam("id") Long id) {
        PluginDO plugin = pluginMapper.selectById(id);
        if (plugin != null) {
            PluginDO update = new PluginDO();
            update.setId(id);
            update.setEnabled(!plugin.getEnabled());
            pluginMapper.updateById(update);
        }
        return success(true);
    }

}
