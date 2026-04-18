package cn.iocoder.yudao.module.databi.controller.admin.permission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 列权限保存 Request VO")
@Data
public class ColumnPermissionSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "数据集编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "数据集编号不能为空")
    private Long datasetId;

    @Schema(description = "授权对象类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "user")
    private String grantType;

    @Schema(description = "授权对象编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "授权对象编号不能为空")
    private Long grantId;

    @Schema(description = "允许的字段编号列表")
    private List<Long> allowedFields;

    @Schema(description = "脱敏字段配置")
    private List<Map<String, Object>> desensitizeFields;

    @Schema(description = "是否启用", example = "true")
    private Boolean enabled;

}
