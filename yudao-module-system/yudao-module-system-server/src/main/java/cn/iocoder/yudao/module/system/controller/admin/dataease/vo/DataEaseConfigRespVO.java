package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - DataEase 访问配置响应 VO")
@Data
public class DataEaseConfigRespVO {

    private Boolean enabled;
    private String baseUrl;
    private String apiBaseUrl;
    private String healthPath;
    private String fullSyncPath;
    private String incrementSyncPath;
    private Integer oidcSocialType;
    private List<String> oidcRedirectWhitelist;
    private String integrationStatus;
    private String integrationMessage;

    /** 同步模式：bulk / native */
    private String syncMode;
    /** 组织切换路径 */
    private String switchOrgPath;
    /** 组织切换方法：GET / POST */
    private String switchOrgMethod;
    /** 用户更新是否启用 */
    private Boolean userUpdateEnabled;
    /** 用户更新接口路径 */
    private String userUpdatePath;
    /** API 路径前缀（DE_CONTEXT_PATH） */
    private String apiContextPath;
    /** API 请求 Host 头 */
    private String apiBaseHost;
    /** 默认组织 ID */
    private Long orgDefaultId;
    /** 数据权限过滤是否启用 */
    private Boolean dataFilterEnabled;
}
