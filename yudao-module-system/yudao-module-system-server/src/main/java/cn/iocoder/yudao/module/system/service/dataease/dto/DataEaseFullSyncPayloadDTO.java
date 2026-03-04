package cn.iocoder.yudao.module.system.service.dataease.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DataEase 全量同步负载
 */
@Data
public class DataEaseFullSyncPayloadDTO {

    private LocalDateTime syncTime;

    /**
     * 数据来源标识（方便 DataEase 侧路由）
     */
    private String source;

    private List<DeptItem> depts;

    private List<RoleItem> roles;

    private List<UserItem> users;

    /**
     * 组织映射：部门 ID -> DataEase 组织 ID（DataEase 侧用于放置用户）
     */
    private List<OrgMappingItem> orgMappings;

    /**
     * 角色映射：角色 ID -> DataEase 角色 ID
     */
    private List<RoleMappingItem> roleMappings;

    @Data
    public static class OrgMappingItem {
        private Long yudaoDeptId;
        private String dataeaseOrgId;
    }

    @Data
    public static class RoleMappingItem {
        private Long yudaoRoleId;
        private String dataeaseRoleId;
    }

    @Data
    public static class DeptItem {
        private Long id;
        private Long tenantId;
        private String name;
        private Long parentId;
        private Integer status;
        private Boolean enabled;
    }

    @Data
    public static class RoleItem {
        private Long id;
        private Long tenantId;
        private String code;
        private String name;
        private Integer status;
        private Boolean enabled;
    }

    @Data
    public static class UserItem {
        private Long id;
        private Long tenantId;
        private String username;
        private String nickname;
        private String email;
        private String mobile;
        private Long deptId;
        private Integer status;
        private Boolean enabled;
        private List<Long> roleIds;
        private List<String> roleCodes;
    }
}
