package cn.iocoder.yudao.module.system.controller.admin.dataease;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseAuditLogDO;
import cn.iocoder.yudao.module.system.service.dataease.impl.DataEaseNativeSyncHelper;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseSyncLogDO;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseAuditLogMapper;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseSyncLogMapper;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseSyncService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseSyncRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataEase 管理")
@RestController
@RequestMapping("/system/dataease/admin")
@Validated
public class DataEaseAdminController {

    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private DataEaseSyncService dataEaseSyncService;
    @Resource
    private DataEaseNativeSyncHelper dataEaseNativeSyncHelper;
    @Resource
    private DataEaseSyncLogMapper dataEaseSyncLogMapper;
    @Resource
    private DataEaseAuditLogMapper dataEaseAuditLogMapper;

    @GetMapping("/config")
    @Operation(summary = "获得 DataEase 访问配置")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseConfigRespVO> getConfig() {
        DataEaseSyncRespDTO check = dataEaseSyncService.checkIntegration();
        DataEaseConfigRespVO vo = new DataEaseConfigRespVO();
        vo.setEnabled(dataEaseProperties.getEnabled());
        vo.setBaseUrl(dataEaseProperties.getBaseUrl());
        vo.setApiBaseUrl(StrUtil.isNotBlank(dataEaseProperties.getApiBaseUrl()) ? dataEaseProperties.getApiBaseUrl() : dataEaseProperties.getBaseUrl());
        vo.setHealthPath(dataEaseProperties.getHealthPath());
        vo.setFullSyncPath(dataEaseProperties.getFullSyncPath());
        vo.setIncrementSyncPath(dataEaseProperties.getIncrementSyncPath());
        vo.setOidcSocialType(dataEaseProperties.getOidcSocialType());
        vo.setOidcRedirectWhitelist(dataEaseProperties.getOidcRedirectWhitelist());
        vo.setIntegrationStatus(Boolean.TRUE.equals(check.getSuccess()) ? "UP" : "DOWN");
        vo.setIntegrationMessage(check.getMessage());
        vo.setSyncMode(dataEaseProperties.getSyncMode());
        vo.setSwitchOrgPath(dataEaseProperties.getSwitchOrgPath());
        vo.setSwitchOrgMethod(dataEaseProperties.getSwitchOrgMethod());
        vo.setUserUpdateEnabled(dataEaseProperties.getUserUpdateEnabled());
        vo.setUserUpdatePath(dataEaseProperties.getUserUpdatePath());
        vo.setApiContextPath(StrUtil.isNotBlank(dataEaseProperties.getApiContextPath()) ? dataEaseProperties.getApiContextPath() : null);
        vo.setApiBaseHost(StrUtil.isNotBlank(dataEaseProperties.getApiBaseHost()) ? dataEaseProperties.getApiBaseHost() : null);
        vo.setOrgDefaultId(dataEaseProperties.getOrgDefaultId());
        vo.setDataFilterEnabled(dataEaseProperties.getDataFilter() != null && Boolean.TRUE.equals(dataEaseProperties.getDataFilter().getEnabled()));
        return success(vo);
    }

    @GetMapping("/probe-switch")
    @Operation(summary = "探测 switch 接口，诊断 400/404")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseProbeRespVO> probeSwitch(@RequestParam(defaultValue = "1") String orgId) {
        var map = dataEaseNativeSyncHelper.probeSwitch(orgId);
        DataEaseProbeRespVO vo = new DataEaseProbeRespVO();
        vo.setUrl((String) map.get("url"));
        vo.setHttpStatus((Integer) map.get("httpStatus"));
        vo.setResponseBody((String) map.get("responseBody"));
        vo.setSuccess((Boolean) map.get("success"));
        vo.setHint((String) map.get("hint"));
        return success(vo);
    }

    @GetMapping("/probe-create")
    @Operation(summary = "探测 user/create 接口，诊断同步后用户不显示")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<DataEaseProbeRespVO> probeCreate(@RequestParam(defaultValue = "1") String orgId) {
        var map = dataEaseNativeSyncHelper.probeCreate(orgId);
        DataEaseProbeRespVO vo = new DataEaseProbeRespVO();
        vo.setUrl((String) map.get("url"));
        vo.setHttpStatus((Integer) map.get("httpStatus"));
        vo.setResponseBody((String) map.get("responseBody"));
        vo.setSuccess((Boolean) map.get("success"));
        vo.setHint((String) map.get("hint"));
        vo.setAccount((String) map.get("account"));
        return success(vo);
    }

    @GetMapping("/sync-log/page")
    @Operation(summary = "获得 DataEase 同步日志分页")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<PageResult<DataEaseSyncLogRespVO>> getSyncLogPage(@Valid DataEaseSyncLogPageReqVO reqVO) {
        PageResult<DataEaseSyncLogDO> pageResult = dataEaseSyncLogMapper.selectPage(reqVO, new LambdaQueryWrapperX<DataEaseSyncLogDO>()
                .eqIfPresent(DataEaseSyncLogDO::getSyncType, StrUtil.isBlank(reqVO.getSyncType()) ? null : reqVO.getSyncType())
                .orderByDesc(DataEaseSyncLogDO::getId));
        List<DataEaseSyncLogRespVO> list = pageResult.getList().stream().map(item -> {
            DataEaseSyncLogRespVO vo = new DataEaseSyncLogRespVO();
            vo.setId(item.getId());
            vo.setJobId(item.getJobId());
            vo.setSyncType(item.getSyncType());
            vo.setSuccess(item.getSuccess());
            vo.setAttemptCount(item.getAttemptCount());
            vo.setHttpStatus(item.getHttpStatus());
            vo.setErrorMsg(item.getErrorMsg());
            vo.setStartTime(item.getStartTime());
            vo.setEndTime(item.getEndTime());
            vo.setRequestUrl(item.getRequestUrl());
            return vo;
        }).toList();
        return success(new PageResult<>(list, pageResult.getTotal()));
    }

    @GetMapping("/audit-log/page")
    @Operation(summary = "获得 DataEase 审计日志分页")
    @PreAuthorize("@ss.hasPermission('system:dataease:sync')")
    public CommonResult<PageResult<DataEaseAuditLogRespVO>> getAuditLogPage(@Valid DataEaseAuditLogPageReqVO reqVO) {
        PageResult<DataEaseAuditLogDO> pageResult = dataEaseAuditLogMapper.selectPage(reqVO, new LambdaQueryWrapperX<DataEaseAuditLogDO>()
                .eqIfPresent(DataEaseAuditLogDO::getEventType, StrUtil.isBlank(reqVO.getEventType()) ? null : reqVO.getEventType())
                .orderByDesc(DataEaseAuditLogDO::getId));
        List<DataEaseAuditLogRespVO> list = pageResult.getList().stream().map(item -> {
            DataEaseAuditLogRespVO vo = new DataEaseAuditLogRespVO();
            vo.setId(item.getId());
            vo.setEventType(item.getEventType());
            vo.setDetail(item.getDetail());
            vo.setCreateTime(item.getCreateTime());
            return vo;
        }).toList();
        return success(new PageResult<>(list, pageResult.getTotal()));
    }
}
