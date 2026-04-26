package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 数据源访问控制保存 Request VO")
@Data
public class AqDatasourceAccessSaveReqVO {

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "授权主体类型: 0=全部用户 1=指定用户 2=指定角色 3=指定部门", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "授权主体类型不能为空")
    private Integer subjectType;

    @Schema(description = "授权主体ID列表（subjectType=0时传空）")
    private List<Long> subjectIds;

}
