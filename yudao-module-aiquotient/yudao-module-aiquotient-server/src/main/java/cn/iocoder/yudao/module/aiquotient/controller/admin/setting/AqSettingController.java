package cn.iocoder.yudao.module.aiquotient.controller.admin.setting;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.setting.vo.AqSettingRespVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.setting.vo.AqSettingSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.setting.AqSettingDO;
import cn.iocoder.yudao.module.aiquotient.service.setting.AqSettingService;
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

@Tag(name = "管理后台 - 智能问数系统设置")
@RestController
@RequestMapping("/aiquotient/setting")
@Validated
public class AqSettingController {

    @Resource
    private AqSettingService settingService;

    @GetMapping("/list")
    @Operation(summary = "获得全部设置列表")
    @PreAuthorize("@ss.hasPermission('ai:aq-setting:query')")
    public CommonResult<List<AqSettingRespVO>> getSettingList() {
        List<AqSettingDO> list = settingService.getAll();
        return success(BeanUtils.toBean(list, AqSettingRespVO.class));
    }

    @PutMapping("/update")
    @Operation(summary = "保存设置")
    @PreAuthorize("@ss.hasPermission('ai:aq-setting:update')")
    public CommonResult<Boolean> updateSetting(@Valid @RequestBody AqSettingSaveReqVO reqVO) {
        settingService.saveSetting(reqVO.getKey(), reqVO.getValue(), reqVO.getDescription());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得设置")
    @Parameter(name = "key", description = "设置键", required = true, example = "max_query_rows")
    @PreAuthorize("@ss.hasPermission('ai:aq-setting:query')")
    public CommonResult<AqSettingRespVO> getSetting(@RequestParam("key") String key) {
        AqSettingDO setting = settingService.getByKey(key);
        return success(BeanUtils.toBean(setting, AqSettingRespVO.class));
    }

}
