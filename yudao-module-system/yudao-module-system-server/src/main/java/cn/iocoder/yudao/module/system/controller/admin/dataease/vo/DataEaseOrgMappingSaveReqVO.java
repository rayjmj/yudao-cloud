package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 组织映射保存 Request VO")
@Data
public class DataEaseOrgMappingSaveReqVO {
    private Long id;

    @NotNull
    private Long yudaoDeptId;

    @NotBlank
    private String dataeaseOrgId;
}
