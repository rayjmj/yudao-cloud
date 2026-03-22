package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseSysVariablesSyncReqVO;
import cn.iocoder.yudao.module.system.controller.admin.dept.vo.dept.DeptListReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseSyncLogDO;
import cn.iocoder.yudao.framework.common.biz.system.permission.dto.DeptDataPermissionRespDTO;
import cn.iocoder.yudao.module.system.dal.dataobject.dept.DeptDO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.RoleDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.dataease.DataEaseSyncLogMapper;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseOrgMappingDO;
import cn.iocoder.yudao.module.system.dal.dataobject.dataease.DataEaseRoleMappingDO;
import cn.iocoder.yudao.module.system.framework.dataease.client.DataEaseAskTokenGenerator;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseDataFilterService;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseMappingService;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseSyncService;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseDataFilterReqDTO;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseFullSyncPayloadDTO;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseSyncRespDTO;
import cn.iocoder.yudao.module.system.service.dept.DeptService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.permission.RoleService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

/**
 * DataEase 身份与权限同步 Service 实现
 */
@Service
@Slf4j
public class DataEaseSyncServiceImpl implements DataEaseSyncService {

    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private AdminUserService adminUserService;
    @Resource
    private RoleService roleService;
    @Resource
    private DeptService deptService;
    @Resource
    private PermissionService permissionService;
    @Resource(name = "dataEaseRestTemplate")
    private RestTemplate restTemplate;
    @Resource
    private DataEaseSyncLogMapper dataEaseSyncLogMapper;
    @Resource
    private DataEaseMappingService dataEaseMappingService;
    @Resource
    private DataEaseDataFilterService dataEaseDataFilterService;
    @Resource
    private DataEaseNativeSyncHelper dataEaseNativeSyncHelper;

    @Override
    public DataEaseSyncRespDTO fullSync() {
        log.info("[DataEaseSync] fullSync start, syncMode={}", dataEaseProperties.getSyncMode());
        DataEaseSyncRespDTO check = checkIntegration();
        if (!Boolean.TRUE.equals(check.getSuccess())) {
            check.setSyncType("full");
            log.warn("[DataEaseSync] fullSync aborted: checkIntegration failed, message={}", check.getMessage());
            return check;
        }
        List<DataEaseOrgMappingDO> orgMappings = dataEaseMappingService.getOrgMappings();
        if (orgMappings == null || orgMappings.isEmpty()) {
            DataEaseSyncRespDTO fail = buildBase("full", false);
            fail.setMessage("同步失败：请先在「BI 管理 → 映射管理」中配置至少一条部门映射（芋道部门 → DataEase 组织）。DataEase 默认组织 ID 一般为 1。");
            fail.setSyncedDepts(0);
            fail.setSyncedRoles(0);
            fail.setSyncedUsers(0);
            log.warn("[DataEaseSync] fullSync skipped: no org mappings configured");
            return fail;
        }
        if ("native".equalsIgnoreCase(dataEaseProperties.getSyncMode())) {
            return fullSyncNative(orgMappings, dataEaseMappingService.getRoleMappings(), dataEaseDataFilterService.resolveDataFilter());
        }
        DataEaseFullSyncPayloadDTO payload = buildFullPayload(orgMappings, dataEaseMappingService.getRoleMappings());
        DataEaseSyncRespDTO resp = buildBase("full", true);
        resp.setSyncedUsers(payload.getUsers() != null ? payload.getUsers().size() : 0);
        resp.setSyncedRoles(payload.getRoles() != null ? payload.getRoles().size() : 0);
        resp.setSyncedDepts(payload.getDepts() != null ? payload.getDepts().size() : 0);
        String url = joinUrl(dataEaseProperties.getBaseUrl(), dataEaseProperties.getFullSyncPath());
        String jobId = generateJobId("full");
        DataEaseSyncLogDO logDO = createSyncLog(jobId, "full", url, payload);
        SyncPushResult result = pushWithRetry(url, payload);
        finishSyncLog(logDO.getId(), result);
        resp.setSuccess(result.success);
        resp.setMessage(result.success
                ? String.format("DataEase full sync succeeded, status=%s, attempts=%d", result.httpStatus, result.attemptCount)
                : String.format("DataEase full sync failed: %s", result.errorMessage));
        log.info("[DataEaseSync] fullSync done, jobId={}, status={}, attempts={}",
                jobId, result.httpStatus, result.attemptCount);
        return resp;
    }

    @Override
    public DataEaseSyncRespDTO incrementalSync() {
        DataEaseSyncRespDTO check = checkIntegration();
        if (!Boolean.TRUE.equals(check.getSuccess())) {
            check.setSyncType("increment");
            return check;
        }
        DataEaseSyncRespDTO resp = buildBase("increment", true);
        resp.setSyncedUsers(0);
        resp.setSyncedRoles(0);
        resp.setSyncedDepts(0);
        String url = joinUrl(dataEaseProperties.getBaseUrl(), dataEaseProperties.getIncrementSyncPath());
        Map<String, Object> body = Map.of("syncTime", LocalDateTime.now(), "mode", "increment", "source", "yudao-system");
        String jobId = generateJobId("increment");
        DataEaseSyncLogDO logDO = createSyncLog(jobId, "increment", url, body);
        SyncPushResult result = pushWithRetry(url, body);
        finishSyncLog(logDO.getId(), result);
        resp.setSuccess(result.success);
        resp.setMessage(result.success
                ? String.format("DataEase increment sync succeeded, status=%s, attempts=%d", result.httpStatus, result.attemptCount)
                : String.format("DataEase increment sync failed: %s", result.errorMessage));
        log.info("[DataEaseSync] incrementalSync done, jobId={}, status={}, attempts={}",
                jobId, result.httpStatus, result.attemptCount);
        return resp;
    }

    @Override
    public DataEaseSyncRespDTO checkIntegration() {
        boolean enabled = Boolean.TRUE.equals(dataEaseProperties.getEnabled());
        boolean baseUrlOk = StrUtil.isNotBlank(dataEaseProperties.getBaseUrl());
        boolean authOk = "native".equalsIgnoreCase(dataEaseProperties.getSyncMode())
                ? (StrUtil.isNotBlank(dataEaseProperties.getAccessKey()) && StrUtil.isNotBlank(dataEaseProperties.getSecretKey()))
                : StrUtil.isNotBlank(dataEaseProperties.getApiKey());
        boolean ok = enabled && baseUrlOk && authOk;
        boolean pingOk = false;
        Integer pingStatus = null;
        String healthCheckError = null;
        if (ok) {
            String healthUrl = joinUrl(dataEaseProperties.getBaseUrl(), dataEaseProperties.getHealthPath());
            try {
                HttpEntity<Void> pingEntity = "native".equalsIgnoreCase(dataEaseProperties.getSyncMode())
                        ? new HttpEntity<>(new HttpHeaders()) : new HttpEntity<>(buildHeaders());
                ResponseEntity<String> pingResp = restTemplate.exchange(healthUrl, HttpMethod.GET, pingEntity, String.class);
                pingStatus = pingResp.getStatusCode().value();
                pingOk = pingResp.getStatusCode().is2xxSuccessful() || pingResp.getStatusCode().is3xxRedirection();
            } catch (Exception e) {
                pingOk = false;
                String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                healthCheckError = (msg.contains("timeout") || msg.contains("Timeout") || msg.contains("timed out"))
                        ? "连接 DataEase 超时，请确认 DataEase 已启动且 base-url 可访问：" + dataEaseProperties.getBaseUrl()
                        : "连接 DataEase 失败：" + msg + "，请确认 DataEase 已启动且 base-url 正确";
                log.warn("[DataEaseSync] health check failed, url={}, msg={}", healthUrl, msg);
            }
        }
        ok = ok && pingOk;

        DataEaseSyncRespDTO resp = buildBase("check", ok);
        resp.setSyncedUsers(0);
        resp.setSyncedRoles(0);
        resp.setSyncedDepts(0);
        if (ok) {
            resp.setMessage("DataEase integration config is valid and health check passed.");
        } else {
            String detail = healthCheckError != null
                    ? healthCheckError
                    : (!authOk && "native".equalsIgnoreCase(dataEaseProperties.getSyncMode())
                    ? "请配置 yudao.dataease.access-key 和 secret-key（在 DataEase 组织管理 → 系统 API 创建 API Key 获取）"
                    : String.format("enabled=%s, baseUrl=%s, authConfigured=%s, pingStatus=%s",
                            enabled, baseUrlOk, authOk, pingStatus));
            resp.setMessage("Invalid DataEase config: " + detail);
        }
        return resp;
    }

    @Override
    public Map<String, Object> syncSystemVariables(DataEaseSysVariablesSyncReqVO reqVO) {
        Map<String, Object> result = new HashMap<>();
        DataEaseSyncRespDTO check = checkIntegration();
        if (!Boolean.TRUE.equals(check.getSuccess())) {
            result.put("success", false);
            result.put("message", "DataEase 连通检查失败：" + check.getMessage());
            result.put("createdVariableIds", Map.of());
            result.put("existingVariableNames", List.of());
            return result;
        }
        // 构建变量规格列表：前端传了自定义变量则使用，否则使用默认 4 个
        List<DataEaseNativeSyncHelper.VariableSpec> varSpecs = null;
        if (reqVO != null && reqVO.getVariables() != null && !reqVO.getVariables().isEmpty()) {
            varSpecs = reqVO.getVariables().stream()
                    .filter(v -> v.getName() != null && !v.getName().trim().isEmpty())
                    .map(v -> new DataEaseNativeSyncHelper.VariableSpec(v.getName().trim(), v.getType(), v.getDefaultValue()))
                    .toList();
        }
        Map<String, String> created = new HashMap<>();
        Map<String, String> existingWithId = new HashMap<>();
        List<String> existingNoId = new ArrayList<>();
        for (Map.Entry<String, String> e : dataEaseNativeSyncHelper.syncSystemVariables(varSpecs).entrySet()) {
            if (e.getValue() != null) {
                created.put(e.getKey(), e.getValue());
            } else {
                existingNoId.add(e.getKey());
            }
        }
        // 所有有 ID 的变量（新建+已存在回填）都保存到数据库
        if (!created.isEmpty()) {
            dataEaseDataFilterService.saveVariableIds(created);
        }
        Map<String, String> dbIds = dataEaseDataFilterService.getVariableIdsMap();
        if (!dbIds.isEmpty()) {
            Map<String, String> toFill = new HashMap<>(dbIds);
            created.keySet().forEach(toFill::remove);
            if (!toFill.isEmpty()) {
                dataEaseNativeSyncHelper.fillVariableValues(toFill);
            }
        }
        boolean anyOk = !created.isEmpty() || !existingNoId.isEmpty();
        result.put("success", anyOk);
        result.put("createdVariableIds", created);
        result.put("existingVariableNames", existingNoId);
        StringBuilder msg = new StringBuilder();
        if (!created.isEmpty()) {
            msg.append("已同步：").append(String.join("、", created.keySet()));
            msg.append("，变量 ID 已自动写入数据库，全量同步将直接使用。");
        }
        if (!existingNoId.isEmpty()) {
            if (msg.length() > 0) msg.append(" ");
            msg.append("未获取到 ID：").append(String.join("、", existingNoId));
            msg.append("。请在 DataEase 系统变量页面手动查看 ID。");
        }
        if (created.isEmpty() && existingNoId.isEmpty()) {
            msg.append("全部变量创建失败，请检查 DataEase 连通性。");
        } else if (msg.length() == 0) {
            msg.append("系统变量同步完成。");
        }
        result.put("message", msg.toString());
        return result;
    }

    /**
     * 原生模式：逐条调用 DataEase org/create、user/create
     */
    private DataEaseSyncRespDTO fullSyncNative(
            List<DataEaseOrgMappingDO> orgMappings,
            List<DataEaseRoleMappingDO> roleMappings,
            DataEaseDataFilterReqDTO dataFilter) {
        String jobId = generateJobId("full-native");
        String url = joinUrl(dataEaseProperties.getBaseUrl(), "/de2api/...");
        Map<String, Object> logPayload = Map.of("mode", "native", "orgMappings", orgMappings.size(),
                "roleMappings", roleMappings != null ? roleMappings.size() : 0);
        DataEaseSyncLogDO logDO = createSyncLog(jobId, "full", url, logPayload);

        Map<Long, String> deptToOrg = orgMappings.stream()
                .collect(Collectors.toMap(DataEaseOrgMappingDO::getYudaoDeptId, DataEaseOrgMappingDO::getDataeaseOrgId, (a, b) -> a));
        Map<Long, String> roleToDe = roleMappings != null
                ? roleMappings.stream().collect(Collectors.toMap(DataEaseRoleMappingDO::getYudaoRoleId, DataEaseRoleMappingDO::getDataeaseRoleId, (a, b) -> a))
                : Map.of();

        List<AdminUserDO> userList = adminUserService.getUserListByStatus(CommonStatusEnum.ENABLE.getStatus());
        String defaultOrgId = String.valueOf(dataEaseProperties.getOrgDefaultId());
        String defaultRoleId = StrUtil.blankToDefault(dataEaseProperties.getDefaultRoleId(), "member");
        int synced = 0;
        StringBuilder errMsg = new StringBuilder();

        for (AdminUserDO user : userList) {
            Long deptId = user.getDeptId();
            String orgId = deptId != null && deptToOrg.containsKey(deptId)
                    ? deptToOrg.get(deptId) : defaultOrgId;
            Set<Long> userRoleIds = permissionService.getUserRoleIdListByUserIdFromCache(user.getId());
            List<String> deRoleIds = userRoleIds != null ? userRoleIds.stream()
                    .map(rid -> roleToDe.get(rid))
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList()) : List.of();
            if (deRoleIds.isEmpty()) {
                deRoleIds = List.of(defaultRoleId);
            }
            Map<String, Object> variables = dataFilter != null ? buildDataFilterVariablesInternal(user) : Map.of();
            try {
                boolean ok = dataEaseNativeSyncHelper.createUser(
                        dataFilter,
                        orgId, user.getUsername(), user.getNickname(),
                        user.getEmail(), user.getMobile(),
                        deRoleIds, CommonStatusEnum.ENABLE.getStatus().equals(user.getStatus()),
                        variables);
                if (ok) synced++;
            } catch (Exception e) {
                log.warn("[DataEaseSync] native createUser failed, username={}", user.getUsername(), e);
                if (errMsg.length() < 500) errMsg.append(user.getUsername()).append(":").append(e.getMessage()).append("; ");
            }
        }

        boolean success = synced > 0 || userList.isEmpty();
        finishSyncLog(logDO.getId(), new SyncPushResult(
                success, 1, 200, "native sync", errMsg.length() > 0 ? errMsg.toString() : null));

        DataEaseSyncRespDTO resp = buildBase("full", success);
        resp.setSyncedUsers(synced);
        resp.setSyncedRoles(0);
        resp.setSyncedDepts(0);
        resp.setMessage(success
                ? String.format("DataEase 原生同步完成：%d/%d 用户", synced, userList.size())
                : "DataEase 原生同步失败：" + errMsg);
        return resp;
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(dataEaseProperties.getApiKeyHeader(), dataEaseProperties.getApiKey());
        return headers;
    }

    private DataEaseFullSyncPayloadDTO buildFullPayload(
            List<DataEaseOrgMappingDO> orgMappings,
            List<DataEaseRoleMappingDO> roleMappings) {
        List<DeptDO> deptList = deptService.getDeptList(new DeptListReqVO());
        List<RoleDO> roleList = roleService.getRoleList();
        List<AdminUserDO> userList = adminUserService.getUserListByStatus(CommonStatusEnum.ENABLE.getStatus());
        Map<Long, String> roleCodeMap = roleList.stream()
                .collect(Collectors.toMap(RoleDO::getId, RoleDO::getCode, (a, b) -> a));

        DataEaseFullSyncPayloadDTO payload = new DataEaseFullSyncPayloadDTO();
        payload.setSyncTime(LocalDateTime.now());
        payload.setSource("yudao-system");
        payload.setDepts(deptList.stream().map(this::convertDept).collect(Collectors.toList()));
        payload.setRoles(roleList.stream().map(this::convertRole).collect(Collectors.toList()));
        payload.setUsers(userList.stream().map(user -> convertUser(user, roleCodeMap)).collect(Collectors.toList()));
        if (orgMappings != null && !orgMappings.isEmpty()) {
            payload.setOrgMappings(orgMappings.stream().map(m -> {
                DataEaseFullSyncPayloadDTO.OrgMappingItem item = new DataEaseFullSyncPayloadDTO.OrgMappingItem();
                item.setYudaoDeptId(m.getYudaoDeptId());
                item.setDataeaseOrgId(m.getDataeaseOrgId());
                return item;
            }).collect(Collectors.toList()));
        }
        if (roleMappings != null && !roleMappings.isEmpty()) {
            payload.setRoleMappings(roleMappings.stream().map(m -> {
                DataEaseFullSyncPayloadDTO.RoleMappingItem item = new DataEaseFullSyncPayloadDTO.RoleMappingItem();
                item.setYudaoRoleId(m.getYudaoRoleId());
                item.setDataeaseRoleId(m.getDataeaseRoleId());
                return item;
            }).collect(Collectors.toList()));
        }
        return payload;
    }

    private DataEaseFullSyncPayloadDTO.DeptItem convertDept(DeptDO dept) {
        DataEaseFullSyncPayloadDTO.DeptItem item = new DataEaseFullSyncPayloadDTO.DeptItem();
        item.setId(dept.getId());
        item.setTenantId(dept.getTenantId());
        item.setName(dept.getName());
        item.setParentId(dept.getParentId());
        item.setStatus(dept.getStatus());
        item.setEnabled(CommonStatusEnum.ENABLE.getStatus().equals(dept.getStatus()));
        return item;
    }

    private DataEaseFullSyncPayloadDTO.RoleItem convertRole(RoleDO role) {
        DataEaseFullSyncPayloadDTO.RoleItem item = new DataEaseFullSyncPayloadDTO.RoleItem();
        item.setId(role.getId());
        item.setTenantId(role.getTenantId());
        item.setCode(role.getCode());
        item.setName(role.getName());
        item.setStatus(role.getStatus());
        item.setEnabled(CommonStatusEnum.ENABLE.getStatus().equals(role.getStatus()));
        return item;
    }

    private DataEaseFullSyncPayloadDTO.UserItem convertUser(AdminUserDO user, Map<Long, String> roleCodeMap) {
        DataEaseFullSyncPayloadDTO.UserItem item = new DataEaseFullSyncPayloadDTO.UserItem();
        item.setId(user.getId());
        item.setTenantId(user.getTenantId());
        item.setUsername(user.getUsername());
        item.setNickname(user.getNickname());
        item.setEmail(user.getEmail());
        item.setMobile(user.getMobile());
        item.setDeptId(user.getDeptId());
        item.setStatus(user.getStatus());
        item.setEnabled(CommonStatusEnum.ENABLE.getStatus().equals(user.getStatus()));
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserIdFromCache(user.getId());
        List<Long> roleIdList = roleIds == null ? List.of() : new ArrayList<>(roleIds);
        item.setRoleIds(roleIdList);
        item.setRoleCodes(roleIdList.stream().map(roleCodeMap::get).filter(StrUtil::isNotBlank).collect(Collectors.toList()));
        return item;
    }

    private String joinUrl(String baseUrl, String path) {
        String base = StrUtil.trimToEmpty(baseUrl).replaceAll("/+$", "");
        String p = StrUtil.blankToDefault(path, "/");
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return base + p;
    }

    private String generateJobId(String syncType) {
        return syncType + "-" + LocalDateTime.now().toString().replace(":", "-") + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private DataEaseSyncLogDO createSyncLog(String jobId, String syncType, String requestUrl, Object requestPayload) {
        DataEaseSyncLogDO logDO = DataEaseSyncLogDO.builder()
                .jobId(jobId)
                .syncType(syncType)
                .requestUrl(requestUrl)
                .requestPayload(truncate(JsonUtils.toJsonString(requestPayload), 20000))
                .success(false)
                .attemptCount(0)
                .startTime(LocalDateTime.now())
                .build();
        dataEaseSyncLogMapper.insert(logDO);
        return logDO;
    }

    private void finishSyncLog(Long logId, SyncPushResult result) {
        if (logId == null || result == null) {
            return;
        }
        DataEaseSyncLogDO update = new DataEaseSyncLogDO();
        update.setId(logId);
        update.setSuccess(result.success);
        update.setAttemptCount(result.attemptCount);
        update.setHttpStatus(result.httpStatus);
        update.setResponseBody(truncate(result.responseBody, 20000));
        update.setErrorMsg(truncate(result.errorMessage, 2000));
        update.setEndTime(LocalDateTime.now());
        dataEaseSyncLogMapper.updateById(update);
    }

    private SyncPushResult pushWithRetry(String url, Object payload) {
        int maxRetries = Math.max(0, dataEaseProperties.getMaxRetries() != null ? dataEaseProperties.getMaxRetries() : 0);
        long retryIntervalMs = Math.max(0L, dataEaseProperties.getRetryIntervalMs() != null ? dataEaseProperties.getRetryIntervalMs() : 0L);
        int attempt = 0;
        Integer httpStatus = null;
        String responseBody = null;
        String errorMessage = null;

        while (attempt <= maxRetries) {
            attempt++;
            try {
                ResponseEntity<String> resp = restTemplate.exchange(
                        url, HttpMethod.POST, new HttpEntity<>(payload, buildHeaders()), String.class);
                httpStatus = resp.getStatusCode().value();
                responseBody = resp.getBody();
                if (resp.getStatusCode().is2xxSuccessful()) {
                    return new SyncPushResult(true, attempt, httpStatus, responseBody, null);
                }
                errorMessage = "HTTP " + httpStatus + " non-success";
            } catch (Exception e) {
                errorMessage = e.getMessage();
            }
            if (attempt <= maxRetries && retryIntervalMs > 0) {
                try {
                    Thread.sleep(retryIntervalMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return new SyncPushResult(false, attempt, httpStatus, responseBody, "retry interrupted");
                }
            }
        }
        return new SyncPushResult(false, attempt, httpStatus, responseBody, errorMessage);
    }

    private String truncate(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        if (value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen) + "...(truncated)";
    }

    private static class SyncPushResult {
        private final boolean success;
        private final int attemptCount;
        private final Integer httpStatus;
        private final String responseBody;
        private final String errorMessage;

        private SyncPushResult(boolean success, int attemptCount, Integer httpStatus,
                               String responseBody, String errorMessage) {
            this.success = success;
            this.attemptCount = attemptCount;
            this.httpStatus = httpStatus;
            this.responseBody = responseBody;
            this.errorMessage = errorMessage;
        }
    }

    /**
     * 按用户职位/角色计算数据权限，构建 DataEase 系统变量（dept_id、data_scope、data_scope_dept_ids、user_id）
     */
    private Map<String, Object> buildDataFilterVariablesInternal(AdminUserDO user) {
        DeptDataPermissionRespDTO perm = permissionService.getDeptDataPermission(user.getId());
        Map<String, Object> vars = new java.util.HashMap<>();
        vars.put("dept_id", user.getDeptId() != null ? user.getDeptId() : "");
        vars.put("user_id", user.getId());
        if (Boolean.TRUE.equals(perm.getAll())) {
            vars.put("data_scope", 1);
            vars.put("data_scope_dept_ids", "");
        } else if (Boolean.TRUE.equals(perm.getSelf())) {
            vars.put("data_scope", 5);
            vars.put("data_scope_dept_ids", "");
        } else if (perm.getDeptIds() != null && !perm.getDeptIds().isEmpty()) {
            vars.put("data_scope", 2);
            vars.put("data_scope_dept_ids", perm.getDeptIds().stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(",")));
        } else {
            vars.put("data_scope", 1);
            vars.put("data_scope_dept_ids", "");
        }
        return vars;
    }

    private DataEaseSyncRespDTO buildBase(String syncType, boolean success) {
        DataEaseSyncRespDTO resp = new DataEaseSyncRespDTO();
        resp.setSyncType(syncType);
        resp.setSuccess(success);
        resp.setExecuteTime(LocalDateTime.now());
        return resp;
    }
}
