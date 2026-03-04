package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - DataEase 系统变量同步响应 VO")
@Data
public class DataEaseSysVariablesSyncRespVO {

    @Schema(description = "是否成功")
    private Boolean success;

    @Schema(description = "提示信息")
    private String message;

    @Schema(description = "新创建的变量：变量名 -> 变量 ID")
    private Map<String, String> createdVariableIds;

    @Schema(description = "已存在的变量名（需在 DataEase 系统管理→系统变量 查看 ID 并填入 yaml）")
    private java.util.List<String> existingVariableNames;
}
