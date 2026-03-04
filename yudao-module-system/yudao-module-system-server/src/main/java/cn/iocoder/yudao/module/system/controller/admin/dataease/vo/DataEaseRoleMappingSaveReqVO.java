package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 角色映射保存 Request VO")
@Data
public class DataEaseRoleMappingSaveReqVO {
    private Long id;

    @NotNull
    private Long yudaoRoleId;

    @NotBlank
    private String dataeaseRoleId;
}
