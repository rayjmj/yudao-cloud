package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.system.framework.dataease.client.DataEaseAskTokenGenerator;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.dto.DataEaseDataFilterReqDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DataEase 原生 API 同步辅助（org/create、user/create 逐条调用）
 */
@Component
@Slf4j
public class DataEaseNativeSyncHelper {

    private static final String PATH_ORG_CREATE = "/de2api/organization/create";
    private static final String PATH_USER_CREATE = "/de2api/user/create";
    private String getUserUpdatePath() {
        return StrUtil.blankToDefault(dataEaseProperties.getUserUpdatePath(), "/de2api/user/edit");
    }

    /** 上次切换的组织 ID，避免重复切换 */
    private volatile String lastSwitchedOrgId;

    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private DataEaseAskTokenGenerator tokenGenerator;
    @Resource(name = "dataEaseRestTemplate")
    private RestTemplate restTemplate;

    /**
     * 创建组织，返回 DataEase 组织 ID
     */
    public String createOrg(String name, String parentId) {
        String url = joinUrl(getApiBaseUrl(), PATH_ORG_CREATE);
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("name", name);
        if (StrUtil.isNotBlank(parentId)) {
            body.put("pid", parentId);
        }
        ResponseEntity<String> resp = exchangePost(url, body);
        if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
            var data = JsonUtils.parseObject(resp.getBody(), Map.class);
            if (data != null && data.containsKey("data")) {
                Object dataVal = data.get("data");
                if (dataVal instanceof Map) {
                    Object id = ((Map<?, ?>) dataVal).get("id");
                    return id != null ? id.toString() : null;
                }
                if (dataVal != null) {
                    return dataVal.toString();
                }
            }
        }
        return null;
    }

    /** 备选切换组织路径（配置路径 500 时依次尝试） */
    private static final String[] FALLBACK_SWITCH_PATHS = {
            "/de2api/user/switch/",
            "/de2api/org/switch/",
            "/de2api/organization/switch/"
    };

    /**
     * 切换到指定组织（创建用户前需先切换，新用户会归属当前组织）
     * 路径与 HTTP 方法可通过 yudao.dataease.switch-org-path、switch-org-method 配置
     * 若配置路径返回 5xx，会依次尝试备选路径（user/switch、org/switch、organization/switch）及 GET/POST
     */
    public boolean switchOrg(String orgId) {
        if (StrUtil.isBlank(orgId)) return true;
        if (orgId.equals(lastSwitchedOrgId)) return true; // 已在该组织，跳过

        String apiBase = getApiBaseUrl();
        log.info("[DataEaseNativeSync] switchOrg using apiBaseUrl={}, orgId={}", apiBase, orgId);
        String configuredPath = StrUtil.trimToEmpty(dataEaseProperties.getSwitchOrgPath()).replaceAll("/+$", "") + "/" + orgId;
        String configuredMethod = StrUtil.blankToDefault(dataEaseProperties.getSwitchOrgMethod(), "POST").toUpperCase();

        // 1. 先尝试配置的路径和方法
        if (trySwitch(configuredPath, configuredMethod, orgId)) return true;
        // 2. 配置路径失败时，尝试相反方法（GET↔POST）
        String altMethod = "POST".equals(configuredMethod) ? "GET" : "POST";
        if (trySwitch(configuredPath, altMethod, orgId)) return true;

        // 3. 依次尝试备选路径（user/switch、org/switch、organization/switch）
        String configuredBase = StrUtil.trimToEmpty(dataEaseProperties.getSwitchOrgPath()).replaceAll("/+$", "");
        for (String basePath : FALLBACK_SWITCH_PATHS) {
            String norm = basePath.replaceAll("/+$", "");
            if (norm.equals(configuredBase)) continue;
            String path = norm + "/" + orgId;
            if (trySwitch(path, "POST", orgId)) return true;
            if (trySwitch(path, "GET", orgId)) return true;
        }
        log.warn("[DataEaseNativeSync] switchOrg failed after all attempts: orgId={}", orgId);
        return false;
    }

    private boolean trySwitch(String path, String method, String orgId) {
        String url = joinUrl(getApiBaseUrl(), path);
        try {
            ResponseEntity<String> resp = "GET".equals(method)
                    ? exchange(url, HttpMethod.GET, null)
                    : exchange(url, HttpMethod.POST, Map.of());
            if (resp.getStatusCode().is2xxSuccessful()) {
                lastSwitchedOrgId = orgId;
                return true;
            }
            log.warn("[DataEaseNativeSync] switchOrg failed: url={}, method={}, status={}, body={}",
                    url, method, resp.getStatusCode(), resp.getBody() != null ? StrUtil.sub(resp.getBody(), 0, 200) : "");
            return false;
        } catch (Exception e) {
            log.warn("[DataEaseNativeSync] switchOrg exception: url={}, method={}, orgId={}", url, method, orgId, e);
            return false;
        }
    }

    /**
     * 创建用户：先切换到目标组织，再调用 user/create（新用户归属当前组织）
     * 若 yudao.dataease.switch-org-optional=true，switch 失败时仍尝试 create（并传入 orgId）
     *
     * @param dataFilter 数据过滤配置（含 DataEase 变量 ID），可为 null
     * @param variables 数据权限变量值（dept_id、data_scope、data_scope_dept_ids、user_id），可为空
     */
    public boolean createUser(DataEaseDataFilterReqDTO dataFilter, String orgId, String account, String name, String email, String phone,
                             List<String> roleIds, boolean enable, Map<String, Object> variables) {
        boolean switchOk = StrUtil.isBlank(orgId) || switchOrg(orgId);
        if (!switchOk && !Boolean.TRUE.equals(dataEaseProperties.getSwitchOrgOptional())) {
            log.warn("[DataEaseNativeSync] createUser skipped: switch org failed, orgId={}, account={}", orgId, account);
            return false;
        }
        if (!switchOk) {
            log.info("[DataEaseNativeSync] createUser continuing without switch (switchOrgOptional=true), orgId={}", orgId);
        }
        String url = joinUrl(getApiBaseUrl(), PATH_USER_CREATE);
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("account", account);
        body.put("name", StrUtil.blankToDefault(name, account));
        body.put("email", StrUtil.blankToDefault(email, account + "@local"));
        if (StrUtil.isNotBlank(phone)) {
            body.put("phone", phone);
        }
        // DataEase user/create 要求 roleIds 为 Long 数字，来自映射表或 default-role-id（DataEase 权限配置中的实际 ID）
        List<Long> numericRoleIds = toNumericRoleIds(roleIds);
        if (numericRoleIds.isEmpty()) {
            log.warn("[DataEaseNativeSync] createUser skipped: no valid roleIds (需在 BI 管理→映射管理 配置 dataeaseRoleId 为 DataEase 数字 ID，或设置 default-role-id), account={}", account);
            return false;
        }
        body.put("roleIds", numericRoleIds);
        body.put("enable", enable);
        List<Map<String, Object>> variablesList = buildDataEaseVariables(dataFilter, variables);
        body.put("variables", variablesList != null ? variablesList : List.of());  // DataEase 要求非 null
        if (StrUtil.isNotBlank(orgId)) {
            body.put("orgId", orgId);
        }
        try {
            ResponseEntity<String> resp = exchangePost(url, body);
            String respBody = resp.getBody();
            if (!resp.getStatusCode().is2xxSuccessful()) {
                log.warn("[DataEaseNativeSync] createUser failed: account={}, status={}, body={}",
                        account, resp.getStatusCode(), respBody != null ? StrUtil.sub(respBody, 0, 300) : "");
                return false;
            }
            if (StrUtil.isNotBlank(respBody) && respBody.contains("\"code\"")) {
                var json = JsonUtils.parseObject(respBody, Map.class);
                if (json != null) {
                    Object code = json.get("code");
                    String msg = json.get("msg") != null ? json.get("msg").toString() : "";
                    boolean ok = code == null || "0".equals(String.valueOf(code)) || Integer.valueOf(0).equals(code);
                    if (!ok) {
                        if ("40001".equals(String.valueOf(code)) && (msg.contains("已存在") || msg.contains("already exists"))) {
                            log.info("[DataEaseNativeSync] createUser skip (already in DataEase): account={}, msg={}", account, msg);
                            return updateExistingUser(dataFilter, orgId, account, name, email, phone, roleIds, enable, variables);
                        }
                        log.warn("[DataEaseNativeSync] createUser business fail: account={}, code={}, msg={}", account, code, msg);
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("[DataEaseNativeSync] createUser exception: account={}", account, e);
            return false;
        }
    }

    /**
     * 用户已存在时调用 user/edit 更新信息（姓名/邮箱/电话/角色/系统变量）。
     * 实测 DataEase POST /de2api/user/edit 可用。芋道侧修改用户信息后，全量同步会更新到 DataEase。
     */
    private boolean updateExistingUser(DataEaseDataFilterReqDTO dataFilter, String orgId, String account,
                                       String name, String email, String phone, List<String> roleIds, boolean enable,
                                       Map<String, Object> variables) {
        if (!Boolean.TRUE.equals(dataEaseProperties.getUserUpdateEnabled())) return true;
        switchOrg(orgId);
        String url = joinUrl(getApiBaseUrl(), getUserUpdatePath());
        Map<String, Object> body = new HashMap<>();
        body.put("account", account);
        body.put("name", StrUtil.blankToDefault(name, account));
        body.put("email", StrUtil.blankToDefault(email, account + "@local"));
        if (StrUtil.isNotBlank(phone)) body.put("phone", phone);
        body.put("roleIds", toNumericRoleIds(roleIds));
        body.put("enable", enable);
        List<Map<String, Object>> variablesList = buildDataEaseVariables(dataFilter, variables);
        body.put("variables", variablesList != null ? variablesList : List.of());
        if (StrUtil.isNotBlank(orgId)) body.put("orgId", orgId);
        try {
            ResponseEntity<String> resp = exchange(url, HttpMethod.POST, body);
            if (resp.getStatusCode().is2xxSuccessful()) {
                log.info("[DataEaseNativeSync] updateUser ok: account={}", account);
                return true;
            }
            if (StrUtil.isNotBlank(resp.getBody()) && resp.getBody().contains("\"code\"")) {
                var json = JsonUtils.parseObject(resp.getBody(), Map.class);
                if (json != null && "0".equals(String.valueOf(json.get("code")))) {
                    log.info("[DataEaseNativeSync] updateUser ok: account={}", account);
                    return true;
                }
            }
            log.warn("[DataEaseNativeSync] updateUser non-success: account={}, status={}, body={}",
                    account, resp.getStatusCode(), StrUtil.sub(resp.getBody(), 0, 200));
        } catch (Exception e) {
            log.warn("[DataEaseNativeSync] updateUser exception (user exists, info may be stale): account={}, msg={}",
                    account, e.getMessage());
        }
        return true;
    }

    private static final String PATH_SYS_VARIABLE_CREATE = "/de2api/sysVariable/create";
    /** 变量值：create 新建，edit 修改；与 DataEase 手动创建流程一致 */
    private static final String PATH_SYS_VARIABLE_VALUE_CREATE = "/de2api/sysVariable/value/create";

    /** 数值型变量：DataEase 返回 type=num，需 min、max 定义范围 */
    private static Map<String, Object> buildVarSpec(String name, String defaultValue, int min, int max) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", null);
        m.put("name", name);
        m.put("type", "num");
        m.put("defaultValue", defaultValue);
        m.put("value", defaultValue);
        m.put("min", min);
        m.put("max", max);
        m.put("root", false);
        m.put("disabled", false);
        return m;
    }

    /** 文本型变量：与 DataEase 手动创建一致；defaultValue 用于 value/create 回写，避免界面显示空 */
    private static Map<String, Object> buildVarSpecText(String name, String defaultValue) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", null);
        m.put("name", name);
        m.put("type", "text");
        m.put("desc", null);
        m.put("defaultValue", defaultValue);
        return m;
    }

    /** 日期型变量：type=time，与 DataEase 手动创建一致 */
    private static Map<String, Object> buildVarSpecTime(String name) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", null);
        m.put("name", name);
        m.put("type", "time");
        m.put("desc", null);
        return m;
    }

    /**
     * 变量规格：由前端传入的自定义变量定义
     * @param type text/num/time，默认 text
     */
    public record VariableSpec(String name, String type, String defaultValue) {}

    /** 默认的 4 个系统变量规格 */
    private static final List<Map<String, Object>> DEFAULT_VAR_SPECS = List.of(
            buildVarSpec("dept_id", "0", 0, 999999),
            buildVarSpec("data_scope", "1", 1, 5),
            buildVarSpecText("data_scope_dept_ids", "-"),
            buildVarSpec("user_id", "0", 0, 999999999));

    /**
     * 同步系统变量到 DataEase。
     * @param customSpecs 自定义变量列表，为 null 或空时使用默认 4 个变量
     */
    public Map<String, String> syncSystemVariables(List<VariableSpec> customSpecs) {
        String orgId = String.valueOf(dataEaseProperties.getOrgDefaultId());
        switchOrg(orgId);

        List<Map<String, Object>> specs;
        if (customSpecs != null && !customSpecs.isEmpty()) {
            specs = new ArrayList<>();
            for (VariableSpec vs : customSpecs) {
                String defVal = StrUtil.blankToDefault(vs.defaultValue(), "");
                String type = StrUtil.blankToDefault(vs.type(), "text");
                switch (type) {
                    case "num" -> specs.add(buildVarSpec(vs.name(), defVal.isEmpty() ? "0" : defVal, 0, 999999999));
                    case "time" -> specs.add(buildVarSpecTime(vs.name()));
                    default -> specs.add(buildVarSpecText(vs.name(), defVal.isEmpty() ? "-" : defVal));
                }
            }
        } else {
            specs = new ArrayList<>(DEFAULT_VAR_SPECS);
        }

        // 预先查询已有变量，建立 name -> id 映射，用于已存在变量的 ID 回填
        Map<String, String> existingVarIds = queryExistingVariableIds();

        Map<String, String> result = new HashMap<>();
        String url = joinUrl(getApiBaseUrl(), PATH_SYS_VARIABLE_CREATE);
        for (Map<String, Object> spec : specs) {
            String name = (String) spec.get("name");
            try {
                ResponseEntity<String> resp = exchangePost(url, spec);
                String body = resp.getBody();
                if (resp.getStatusCode().is2xxSuccessful() && StrUtil.isNotBlank(body)) {
                    var json = JsonUtils.parseObject(body, Map.class);
                    if (json != null) {
                        Object code = json.get("code");
                        if (code != null && "40001".equals(String.valueOf(code))) {
                            // 变量已存在，从预查询结果中获取 ID
                            String existingId = existingVarIds.get(name);
                            log.info("[DataEaseNativeSync] sysVariable {} 已存在, id={}", name, existingId);
                            result.put(name, existingId); // 非 null 时可回写数据库
                            continue;
                        }
                        if ("0".equals(String.valueOf(code)) || code == null) {
                            var data = json.get("data");
                            if (data instanceof Map) {
                                Object id = ((Map<?, ?>) data).get("id");
                                if (id != null) {
                                    String varId = id.toString();
                                    result.put(name, varId);
                                    log.info("[DataEaseNativeSync] sysVariable created: {} -> {}", name, varId);
                                    String defVal = String.valueOf(spec.getOrDefault("defaultValue", spec.getOrDefault("value", "")));
                                    Object min = spec.get("min"), max = spec.get("max");
                                    String begin = min != null ? min.toString() : "";
                                    String end = max != null ? max.toString() : "";
                                    addVariableValue(varId, defVal, begin, end);
                                    continue;
                                }
                            }
                        }
                        log.warn("[DataEaseNativeSync] sysVariable create unexpected: {} -> {}", name, StrUtil.sub(body, 0, 150));
                    }
                }
            } catch (Exception e) {
                log.warn("[DataEaseNativeSync] sysVariable create exception: {}", name, e);
            }
            result.put(name, null);
        }
        return result;
    }

    /**
     * 为数据库中已有的变量 ID 补齐默认变量值（解决编辑页空白）。需先 switchOrg。
     */
    public void fillVariableValues(java.util.Map<String, String> variableIds) {
        if (variableIds == null || variableIds.isEmpty()) return;
        String orgId = String.valueOf(dataEaseProperties.getOrgDefaultId());
        switchOrg(orgId);
        Map<String, String> defaults = Map.of("dept_id", "0", "data_scope", "1", "data_scope_dept_ids", "-", "user_id", "0");
        Map<String, String> beginEnd = Map.of(
                "dept_id", "0,999999", "data_scope", "1,5", "data_scope_dept_ids", ",", "user_id", "0,999999999");
        for (Map.Entry<String, String> e : variableIds.entrySet()) {
            if (StrUtil.isNotBlank(e.getValue())) {
                String key = e.getKey();
                String[] be = beginEnd.getOrDefault(key, ",").split(",", 2);
                addVariableValue(e.getValue(), defaults.getOrDefault(key, ""), be[0], be.length > 1 ? be[1] : "");
            }
        }
    }

    /**
     * 添加系统变量值，使变量在 DataEase 编辑页有可显示的变量值（避免空白）
     * 请求体格式：{ sysVariableId, value, valueDesc, begin, end }，数值型 begin/end 为范围
     */
    private void addVariableValue(String sysVariableId, String value) {
        addVariableValue(sysVariableId, value, "", "");
    }

    /**
     * 添加变量值，与 DataEase 手动创建流程一致
     * payload: { id, sysVariableId, value, end, begin, valueDesc }
     */
    private void addVariableValue(String sysVariableId, String value, String begin, String end) {
        if (StrUtil.isBlank(sysVariableId)) return;
        Map<String, Object> body = new HashMap<>();
        body.put("id", null);
        body.put("sysVariableId", sysVariableId);
        body.put("value", value != null ? value : "");
        body.put("end", end != null ? end : "");
        body.put("begin", begin != null ? begin : "");
        body.put("valueDesc", null);
        String url = joinUrl(getApiBaseUrl(), PATH_SYS_VARIABLE_VALUE_CREATE);
        try {
            ResponseEntity<String> resp = exchangePost(url, body);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                var json = JsonUtils.parseObject(resp.getBody(), Map.class);
                if (json != null && ("0".equals(String.valueOf(json.get("code"))) || json.get("code") == null)) {
                    log.info("[DataEaseNativeSync] sysVariable value created: varId={}, value={}", sysVariableId, value);
                    return;
                }
                if (json != null && "10002".equals(String.valueOf(json.get("code")))) {
                    log.warn("[DataEaseNativeSync] value/create 10002 (变量不存在或组织不匹配): varId={}. 请删除变量后重新同步。", sysVariableId);
                }
            }
        } catch (Exception e) {
            log.warn("[DataEaseNativeSync] sysVariable value create failed: varId={}, value={}, msg={}", sysVariableId, value, e.getMessage());
        }
    }

    private ResponseEntity<String> exchangePost(String url, Object body) {
        return exchange(url, HttpMethod.POST, body);
    }

    private ResponseEntity<String> exchange(String url, HttpMethod method, Object body) {
        HttpHeaders headers = buildAskTokenHeaders();
        HttpEntity<?> entity = body != null ? new HttpEntity<>(body, headers) : new HttpEntity<>(headers);
        return restTemplate.exchange(url, method, entity, String.class);
    }

    private HttpHeaders buildAskTokenHeaders() {
        DataEaseAskTokenGenerator.TokenResult token = tokenGenerator.generate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", "application/json;charset=UTF-8");
        headers.set("x-de-ask-token", token.token());
        headers.set("accessKey", token.accessKey());
        headers.set("signature", token.signature());
        if (StrUtil.isNotBlank(dataEaseProperties.getApiBaseHost())) {
            headers.set("Host", dataEaseProperties.getApiBaseHost());
        }
        return headers;
    }

    private String getApiBaseUrl() {
        String url = dataEaseProperties.getApiBaseUrl();
        if (StrUtil.isNotBlank(url)) return url;
        return dataEaseProperties.getBaseUrl();
    }

    /**
     * 将 roleIds 转为 Long 列表，DataEase API 只接受数字 ID
     * 非数字（如 "member"）会尝试用 defaultRoleId 替代
     */
    /**
     * 根据 dataFilter 配置将数据权限变量转为 DataEase user/create 所需的 variables 数组
     */
    private List<Map<String, Object>> buildDataEaseVariables(DataEaseDataFilterReqDTO dataFilter, Map<String, Object> variables) {
        if (dataFilter == null || variables == null || variables.isEmpty()) return List.of();

        List<Map<String, Object>> out = new ArrayList<>();
        putVar(out, dataFilter.getDeptIdVariableId(), variables.get("dept_id"));
        putVar(out, dataFilter.getDataScopeVariableId(), variables.get("data_scope"));
        putVar(out, dataFilter.getDataScopeDeptIdsVariableId(), variables.get("data_scope_dept_ids"));
        putVar(out, dataFilter.getUserIdVariableId(), variables.get("user_id"));
        return out;
    }

    private void putVar(List<Map<String, Object>> out, String variableId, Object value) {
        if (StrUtil.isBlank(variableId) || value == null) return;
        String strVal = value.toString().trim();
        if (strVal.isEmpty()) return;

        Map<String, Object> v = new HashMap<>();
        v.put("variableId", variableId);
        v.put("variableValueId", "");
        List<Map<String, Object>> valueList = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("sysVariableId", variableId);
        item.put("value", strVal);
        item.put("begin", "");
        item.put("end", "");
        valueList.add(item);
        v.put("valueList", valueList);
        v.put("variableValueIds", Collections.emptyList());
        out.add(v);
    }

    private List<Long> toNumericRoleIds(List<String> roleIds) {
        List<Long> out = new ArrayList<>();
        for (String s : roleIds != null ? roleIds : List.<String>of()) {
            if (StrUtil.isBlank(s)) continue;
            try {
                out.add(Long.parseLong(s.trim()));
            } catch (NumberFormatException e) {
                // "member" 等非数字，用 defaultRoleId 若为数字
                String def = dataEaseProperties.getDefaultRoleId();
                if (StrUtil.isNotBlank(def)) {
                    try {
                        long id = Long.parseLong(def.trim());
                        if (!out.contains(id)) out.add(id);
                    } catch (NumberFormatException ignored) {
                        log.warn("[DataEaseNativeSync] roleId '{}' not numeric, defaultRoleId '{}' also not numeric, skip", s, def);
                    }
                }
            }
        }
        if (out.isEmpty()) {
            String def = dataEaseProperties.getDefaultRoleId();
            if (StrUtil.isNotBlank(def)) {
                try {
                    out.add(Long.parseLong(def.trim()));
                } catch (NumberFormatException ignored) {
                    log.warn("[DataEaseNativeSync] defaultRoleId '{}' not numeric, user/create may fail", def);
                }
            }
        }
        return out;
    }

    /**
     * 查询 DataEase 已有的系统变量，返回 name -> id 映射
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> queryExistingVariableIds() {
        Map<String, String> map = new HashMap<>();
        try {
            String url = joinUrl(getApiBaseUrl(), "/de2api/sysVariable/query");
            Map<String, Object> body = new HashMap<>();
            body.put("keyword", "");
            ResponseEntity<String> resp = exchangePost(url, body);
            if (resp.getStatusCode().is2xxSuccessful() && StrUtil.isNotBlank(resp.getBody())) {
                var json = JsonUtils.parseObject(resp.getBody(), Map.class);
                if (json != null && json.get("data") instanceof List) {
                    List<Map<String, Object>> vars = (List<Map<String, Object>>) json.get("data");
                    for (Map<String, Object> v : vars) {
                        String name = v.get("name") != null ? v.get("name").toString() : null;
                        String id = v.get("id") != null ? v.get("id").toString() : null;
                        if (StrUtil.isNotBlank(name) && StrUtil.isNotBlank(id)) {
                            map.put(name, id);
                        }
                    }
                }
            }
            log.info("[DataEaseNativeSync] queryExistingVariableIds found {} variables: {}", map.size(), map.keySet());
        } catch (Exception e) {
            log.warn("[DataEaseNativeSync] queryExistingVariableIds failed: {}", e.getMessage());
        }
        return map;
    }

    private static boolean isNumeric(String str) {
        if (StrUtil.isBlank(str)) return false;
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String joinUrl(String baseUrl, String path) {
        String base = StrUtil.trimToEmpty(baseUrl).replaceAll("/+$", "");
        String ctx = StrUtil.trimToEmpty(dataEaseProperties.getApiContextPath()).replaceAll("/+$", "");
        String p = path.startsWith("/") ? path : "/" + path;
        if (StrUtil.isNotBlank(ctx)) {
            p = (ctx.startsWith("/") ? ctx : "/" + ctx) + p;
        }
        return base + p;
    }

    /**
     * 探测 switch 接口，用于诊断 400/404
     */
    public Map<String, Object> probeSwitch(String orgId) {
        String basePath = StrUtil.trimToEmpty(dataEaseProperties.getSwitchOrgPath()).replaceAll("/+$", "");
        if (StrUtil.isBlank(basePath)) {
            basePath = "/de2api/user/switch";
        }
        String url = joinUrl(getApiBaseUrl(), basePath + "/" + orgId);
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("apiBaseUrl", getApiBaseUrl());
        result.put("url", url);
        result.put("method", "POST");
        try {
            log.info("[DataEaseProbe] probing switch: url={}, orgId={}", url, orgId);
            ResponseEntity<String> resp = exchange(url, HttpMethod.POST, Map.of());
            int status = resp.getStatusCode().value();
            String body = resp.getBody() != null ? StrUtil.sub(resp.getBody(), 0, 500) : "";
            result.put("httpStatus", status);
            result.put("responseBody", body);
            result.put("success", resp.getStatusCode().is2xxSuccessful());
            result.put("hint", buildProbeHint(status, resp.getBody(), null));
            if (!resp.getStatusCode().is2xxSuccessful()) {
                log.warn("[DataEaseProbe] switch failed: url={}, status={}, body={}", url, status, body);
            }
        } catch (Exception e) {
            log.warn("[DataEaseProbe] switch exception: url={}, orgId={}", url, orgId, e);
            result.put("httpStatus", null);
            result.put("responseBody", e.getMessage());
            result.put("success", false);
            result.put("hint", buildProbeHint(null, null, e));
        }
        return result;
    }

    /**
     * 探测 user/create 接口，用测试账号调用并返回响应，用于诊断同步后用户不显示的问题
     */
    public Map<String, Object> probeCreate(String orgId) {
        String url = joinUrl(getApiBaseUrl(), PATH_USER_CREATE);
        String testAccount = "sync_probe_" + System.currentTimeMillis();
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("account", testAccount);
        body.put("name", "ProbeTest");
        body.put("email", testAccount + "@probe.local");
        body.put("roleIds", List.of(2L));
        body.put("enable", true);
        body.put("variables", List.of());
        if (StrUtil.isNotBlank(orgId)) {
            body.put("orgId", orgId);
        }
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("url", url);
        result.put("account", testAccount);
        try {
            if (StrUtil.isNotBlank(orgId)) {
                switchOrg(orgId);
            }
            ResponseEntity<String> resp = exchangePost(url, body);
            int status = resp.getStatusCode().value();
            String respBody = resp.getBody() != null ? resp.getBody() : "";
            result.put("httpStatus", status);
            result.put("responseBody", StrUtil.sub(respBody, 0, 800));
            boolean httpOk = resp.getStatusCode().is2xxSuccessful();
            boolean bizOk = true;
            if (StrUtil.isNotBlank(respBody) && respBody.contains("\"code\"")) {
                var json = JsonUtils.parseObject(respBody, Map.class);
                if (json != null) {
                    Object code = json.get("code");
                    bizOk = code == null || "0".equals(String.valueOf(code));
                }
            }
            result.put("success", httpOk && bizOk);
            result.put("hint", (httpOk && bizOk) ? "OK，可在 DataEase 用户管理中查看该测试用户，确认后删除"
                    : "请查看 responseBody 中的 code、msg。code≠0 表示业务失败。");
        } catch (Exception e) {
            result.put("httpStatus", null);
            result.put("responseBody", e.getMessage());
            result.put("success", false);
            result.put("hint", "请求异常: " + e.getMessage());
        }
        return result;
    }

    /** 仪表板树请求结果：list 为合并后的列表，apiReachable 表示至少一次请求得到 code=0 */
    public record FetchTreeResult(List<Map<String, Object>> list, boolean apiReachable) {}

    /**
     * 获取仪表板/大屏树，用于菜单配置时的大屏选择器。
     * DataEase 不可用或请求失败时返回空列表；API 通达但无数据时 apiReachable=true，便于前端区分提示。
     */
    public FetchTreeResult fetchVisualizationTree() {
        String orgId = String.valueOf(dataEaseProperties.getOrgDefaultId());
        if (!switchOrg(orgId)) {
            log.warn("[DataEaseNativeSync] fetchVisualizationTree switchOrg failed, orgId={}", orgId);
            return new FetchTreeResult(List.of(), false);
        }
        String url = joinUrl(getApiBaseUrl(), "/de2api/dataVisualization/tree");
        List<Map<String, Object>> all = new ArrayList<>();
        boolean apiReachable = false;
        for (String busiFlag : new String[]{"dashboard", "dataV"}) {
            try {
                ResponseEntity<String> resp = exchange(url, HttpMethod.POST, Map.of("busiFlag", busiFlag));
                if (!resp.getStatusCode().is2xxSuccessful() || StrUtil.isBlank(resp.getBody())) continue;
                var json = JsonUtils.parseObject(resp.getBody(), Map.class);
                if (json == null) continue;
                if (json.get("code") != null && !"0".equals(String.valueOf(json.get("code")))) continue;
                apiReachable = true;
                Object data = json.get("data");
                if (data != null) all.addAll(transformTreeToFlatList(data, busiFlag));
            } catch (Exception e) {
                log.warn("[DataEaseNativeSync] fetchVisualizationTree busiFlag={} exception: {}", busiFlag, e.getMessage());
            }
        }
        return new FetchTreeResult(all, apiReachable);
    }

    /**
     * 将 DataEase 树转为扁平列表。defaultBusiFlag 为本次请求的 busiFlag（dashboard/dataV），
     * 当节点未包含 busiFlag/type 时使用，避免数字大屏被错误标记为 dashboard。
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> transformTreeToFlatList(Object data, String defaultBusiFlag) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<?> items = data instanceof List ? (List<?>) data : List.of(data);
        for (Object item : items) {
            if (!(item instanceof Map)) continue;
            Map<String, Object> node = (Map<String, Object>) item;
            Object id = node.get("id");
            if (id == null) id = node.get("dvId");
            String idStr = id != null ? id.toString() : null;
            String name = node.get("name") != null ? node.get("name").toString() : "";
            Object bf = node.get("busiFlag");
            if (bf == null) bf = node.get("type");
            String bfStr = bf == null ? "" : String.valueOf(bf).trim();
            // 节点有 dataV 则用 dataV；若无 busiFlag/type 则用本次请求的 defaultBusiFlag，避免数字大屏被误判为 dashboard
            String busiFlag = "dataV".equalsIgnoreCase(bfStr) ? "dataV" : (bfStr.isEmpty() ? defaultBusiFlag : "dashboard");
            // 仅收集可嵌入的叶子节点（仪表板/大屏），文件夹通常无 dvId 或需从子节点获取
            if (StrUtil.isNotBlank(idStr)) {
                Map<String, Object> vo = new HashMap<>();
                vo.put("id", idStr);
                vo.put("name", name);
                vo.put("busiFlag", busiFlag);
                result.add(vo);
            }
            Object children = node.get("children");
            if (children instanceof List && !((List<?>) children).isEmpty()) {
                result.addAll(transformTreeToFlatList(children, defaultBusiFlag));
            }
        }
        return result;
    }

    private String buildProbeHint(Integer httpStatus, String responseBody, Exception ex) {
        if (httpStatus != null && httpStatus >= 200 && httpStatus < 300) return "OK";
        if (httpStatus != null) {
            if (httpStatus == 404) return "404: 路径可能错误，或 APISIX 未将 /de2api 路由到 DataEase。请确认 DataEase 系统 API 文档中的 switch 路径。";
            if (httpStatus == 400) return "400: APISIX 网关拒绝。见 docs/dataease-sync-troubleshooting.md「APISIX 400 专项排查」：APISIX 初始化、api-base-host、api-context-path。";
            if (httpStatus >= 500) return "5xx: DataEase 服务异常。直连 8100 时 token 认证可能失败，建议 api-base-url 使用 9080（APISIX 网关）。";
        }
        if (ex != null) {
            String msg = ex.getMessage();
            if (msg != null && (msg.contains("Connection refused") || msg.contains("UnknownHostException"))) {
                return "连接失败：若后端在 Docker 内，api-base-url 需用 host.docker.internal:9080；后端在 IDEA 时请确认 DataEase 在 localhost:9080 可访问。";
            }
        }
        return "请查看 responseBody 和 docs/dataease-sync-troubleshooting.md";
    }
}
