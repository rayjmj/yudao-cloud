package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 角色映射项 VO")
@Data
public class DataEaseRoleMappingItemVO {
    private Long id;
    private Long yudaoRoleId;
    private String dataeaseRoleId;
}
