package cn.iocoder.yudao.module.system.framework.dataease.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

/**
 * DataEase 集成配置
 */
@ConfigurationProperties(prefix = "yudao.dataease")
@Validated
@Data
public class DataEaseProperties {

    /**
     * 是否启用 DataEase 同步能力
     */
    private Boolean enabled = false;

    /**
     * DataEase 服务地址（Web 端口，默认 8100）
     */
    private String baseUrl = "";

    /**
     * API 网关地址。未设置时用 baseUrl。de2api 接口需走 9080 端口，若 baseUrl 为 8100 请单独配置
     */
    private String apiBaseUrl = "";

    /**
     * DataEase API Key（批量同步接口用，可选）
     */
    private String apiKey = "";

    /**
     * API Key 请求头名称
     */
    private String apiKeyHeader = "X-DE-API-KEY";

    /**
     * DataEase accessKey（原生 API 认证，在 DataEase 系统 API 页面创建）
     */
    private String accessKey = "";

    /**
     * DataEase secretKey（原生 API 认证）
     */
    private String secretKey = "";

    /**
     * 同步模式：bulk=调用 /de2api/open/sync/full；native=逐条调用 org/create、user/create
     */
    private String syncMode = "native";

    /**
     * 原生模式：无角色映射时使用的 DataEase 默认角色 ID（如组织内「普通用户」）
     */
    private String defaultRoleId = "member";

    /**
     * 自动生成映射时，管理员类角色（code 含 admin、super_admin、tenant_admin 等）映射到的 DataEase 角色 ID
     */
    private String adminRoleId = "1";

    /**
     * 自动生成映射时，非管理员角色映射到的 DataEase 角色 ID
     */
    private String userRoleId = "2";

    /**
     * 组织切换接口路径，{oId} 占位符会被替换为实际组织 ID。例：/de2api/user/switch/
     */
    private String switchOrgPath = "/de2api/user/switch/";

    /**
     * 组织切换接口 HTTP 方法：GET 或 POST（以 DataEase 系统 API 文档为准）
     */
    private String switchOrgMethod = "POST";

    /**
     * 是否启用用户更新。用户已存在时调用 user/update 更新系统变量，支持反复全量同步补齐变量。
     * DataEase 若无该接口，可设为 false 跳过更新
     */
    private Boolean userUpdateEnabled = true;

    /**
     * 用户更新接口路径。实测 POST /de2api/user/edit 可用，默认使用此路径
     */
    private String userUpdatePath = "/de2api/user/edit";

    /**
     * switch 失败时是否仍尝试 createUser（部分环境 switch 接口 404/400，可设为 true 尝试直连 create）
     */
    private Boolean switchOrgOptional = false;

    /**
     * API 请求 Host 头（APISIX 按 Host 路由时需设置，如 dataease.example.com）
     */
    private String apiBaseHost = "";

    /**
     * API 路径前缀。DataEase 若配置了 DE_CONTEXT_PATH（如 /dataease），需在此设置，路径将变为 /dataease/de2api/...
     */
    private String apiContextPath = "";

    /**
     * 默认组织 ID（可选）
     */
    private Long orgDefaultId = 1L;

    /**
     * DataEase 健康检查路径
     */
    private String healthPath = "/";

    /**
     * 全量同步接口路径（可按网关转发规则调整）
     */
    private String fullSyncPath = "/de2api/open/sync/full";

    /**
     * 增量同步接口路径（可按网关转发规则调整）
     */
    private String incrementSyncPath = "/de2api/open/sync/increment";

    /**
     * DataEase SSO 授权入口 URL（为空时回退到 baseUrl）
     */
    private String ssoAuthorizeUrl = "";

    /**
     * SSO 回调默认地址（可被请求参数覆盖）
     */
    private String ssoDefaultRedirectUri = "";

    /**
     * SSO 默认 scope（按实际配置调整）
     */
    private String ssoScope = "openid profile email";

    /**
     * 回调登录所用 socialType（可复用现有社交登录链路）
     */
    private Integer oidcSocialType = 32;

    /**
     * OIDC 回调地址白名单（精确匹配）
     */
    private List<String> oidcRedirectWhitelist = new ArrayList<>();

    /**
     * 增量同步 cron（预留）
     */
    private String syncCron = "0 0/10 * * * ?";

    /**
     * 同步失败最大重试次数（不含首轮）
     */
    private Integer maxRetries = 2;

    /**
     * 每次重试间隔（毫秒）
     */
    private Long retryIntervalMs = 1500L;

    /**
     * 数据权限过滤（同步时传入 dept_id、data_scope 等系统变量，供 DataEase 数据集 SQL 使用）
     */
    private DataFilter dataFilter = new DataFilter();


    /**
     * 嵌入式 Token 配置（单张大屏/仪表板嵌入用。在 DataEase 系统设置 → 嵌入式管理 创建应用获取）
     */
    private Embed embed = new Embed();

    @Data
    public static class DataFilter {
        /** 是否启用：同步用户时计算并传入数据权限变量 */
        private Boolean enabled = false;
        /**
         * DataEase 系统变量 ID。需先在 DataEase【系统管理→系统变量】创建文本/数值变量，
         * 变量名建议：dept_id、data_scope、data_scope_dept_ids、user_id。
         * 未配置的变量不会传入，保持向后兼容。
         */
        private String deptIdVariableId;
        private String dataScopeVariableId;
        private String dataScopeDeptIdsVariableId;
        private String userIdVariableId;
    }

    @Data
    public static class Embed {
        /** 嵌入式应用 APP ID（DataEase 系统设置 → 嵌入式管理） */
        private String appId = "";
        /** 嵌入式应用 APP Secret */
        private String appSecret = "";
        /** 嵌入入口路径，默认 chart-view */
        private String chartViewPath = "/#/chart-view";
        /** 嵌入 iframe 的 DataEase 地址。未设置时用 base-url。企业版需用 9080（APISIX） */
        private String baseUrl = "";
        /** 数字大屏原生路径用此 base（chart-view 空白时用 /W/screen/index，通常 8100） */
        private String screenBaseUrl = "http://localhost:8100";
    }
}
