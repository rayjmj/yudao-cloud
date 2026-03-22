package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseSyncRespVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseSysVariablesSyncReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseSysVariablesSyncRespVO;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseSyncService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseSyncRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataEase 同步")
@RestController
@RequestMapping("/system/dataease/sync")
@Validated
public class DataEaseSyncController {

    @Resource
    private DataEaseSyncService dataEaseSyncService;

    @PostMapping("/full")
    @Operation(summary = "执行 DataEase 全量同步。数据过滤变量从 yaml 配置读取")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseSyncRespVO> fullSync() {
        return success(convert(dataEaseSyncService.fullSync()));
    }

    @PostMapping("/increment")
    @Operation(summary = "执行 DataEase 增量同步（骨架）")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseSyncRespVO> incrementalSync() {
        return success(convert(dataEaseSyncService.incrementalSync()));
    }

    @GetMapping("/check")
    @Operation(summary = "检查 DataEase 集成配置")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseSyncRespVO> check() {
        return success(convert(dataEaseSyncService.checkIntegration()));
    }

    @PostMapping("/sys-variables")
    @Operation(summary = "同步系统变量。支持自定义变量列表，为空时使用默认 4 个变量（dept_id、data_scope、data_scope_dept_ids、user_id）")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    @SuppressWarnings("unchecked")
    public CommonResult<DataEaseSysVariablesSyncRespVO> syncSystemVariables(@RequestBody(required = false) DataEaseSysVariablesSyncReqVO reqVO) {
        Map<String, Object> raw = dataEaseSyncService.syncSystemVariables(reqVO);
        DataEaseSysVariablesSyncRespVO vo = new DataEaseSysVariablesSyncRespVO();
        vo.setSuccess((Boolean) raw.get("success"));
        vo.setMessage((String) raw.get("message"));
        vo.setCreatedVariableIds(raw.get("createdVariableIds") != null ? (Map<String, String>) raw.get("createdVariableIds") : Map.of());
        vo.setExistingVariableNames(raw.get("existingVariableNames") != null ? (List<String>) raw.get("existingVariableNames") : List.of());
        return success(vo);
    }

    private DataEaseSyncRespVO convert(DataEaseSyncRespDTO dto) {
        DataEaseSyncRespVO vo = new DataEaseSyncRespVO();
        vo.setSyncType(dto.getSyncType());
        vo.setSuccess(dto.getSuccess());
        vo.setSyncedUsers(dto.getSyncedUsers());
        vo.setSyncedRoles(dto.getSyncedRoles());
        vo.setSyncedDepts(dto.getSyncedDepts());
        vo.setMessage(dto.getMessage());
        vo.setExecuteTime(dto.getExecuteTime());
        return vo;
    }
}
