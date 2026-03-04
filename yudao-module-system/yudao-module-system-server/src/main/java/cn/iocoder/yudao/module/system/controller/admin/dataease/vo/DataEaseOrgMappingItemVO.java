package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 组织映射项 VO")
@Data
public class DataEaseOrgMappingItemVO {
    private Long id;
    private Long yudaoDeptId;
    private String dataeaseOrgId;
}
