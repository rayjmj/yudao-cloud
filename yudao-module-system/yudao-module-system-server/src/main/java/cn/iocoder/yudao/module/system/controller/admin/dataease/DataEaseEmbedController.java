package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import lombok.extern.slf4j.Slf4j;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedConfigRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedConfigSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedTokenRespVO;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEmbedConfigService;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEmbedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Slf4j
@Tag(name = "管理后台 - DataEase 嵌入")
@RestController
@RequestMapping("/system/dataease/embed")
@Validated
public class DataEaseEmbedController {

    @Resource
    private DataEaseEmbedService dataEaseEmbedService;
    @Resource
    private DataEaseEmbedConfigService embedConfigService;

    @GetMapping("/config")
    @Operation(summary = "获取嵌入配置（不含 app_secret）")
    @PreAuthorize("@ss.hasPermission('system:dataease:access')")
    public CommonResult<DataEaseEmbedConfigRespVO> getEmbedConfig() {
        return success(embedConfigService.getConfig());
    }

    @PutMapping("/config")
    @Operation(summary = "保存嵌入配置（app_secret 为空时不更新）")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<Boolean> saveEmbedConfig(@Valid @RequestBody DataEaseEmbedConfigSaveReqVO reqVO) {
        embedConfigService.saveConfig(reqVO);
        return success(true);
    }

    @GetMapping("/token")
    @Operation(summary = "获取嵌入式 Token，用于 iframe 展示单张大屏/仪表板")
    @PreAuthorize("@ss.hasPermission('system:dataease:access')")
    public CommonResult<DataEaseEmbedTokenRespVO> getEmbedToken(
            @Parameter(description = "仪表板/大屏 ID（DataEase dvId）")
            @RequestParam(value = "dvId", required = false) String dvIdParam,
            @RequestParam(value = "dvid", required = false) String dvidParam,
            @Parameter(description = "类型：dashboard=仪表板，dataV=数据大屏", example = "dashboard")
            @RequestParam(value = "busiFlag", defaultValue = "dashboard") String busiFlag) {
        String dvId = (dvIdParam != null && !dvIdParam.isBlank()) ? dvIdParam
                : (dvidParam != null && !dvidParam.isBlank()) ? dvidParam : null;
        log.info("[DataEaseEmbed] Controller getEmbedToken dvId={} busiFlag={}", dvId, busiFlag);
        DataEaseEmbedTokenRespVO vo = dataEaseEmbedService.getEmbedToken(dvId, busiFlag);
        return success(vo);
    }
}
