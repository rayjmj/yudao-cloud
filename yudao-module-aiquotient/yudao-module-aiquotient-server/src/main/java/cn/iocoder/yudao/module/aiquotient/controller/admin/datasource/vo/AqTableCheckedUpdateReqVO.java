package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 智能问数表勾选状态批量更新 Request VO")
@Data
public class AqTableCheckedUpdateReqVO {

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "需要更新的表列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "表列表不能为空")
    private List<TableCheckedItem> tables;

    @Schema(description = "表勾选项")
    @Data
    public static class TableCheckedItem {

        @Schema(description = "表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "表编号不能为空")
        private Long id;

        @Schema(description = "是否启用", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
        @NotNull(message = "启用状态不能为空")
        private Boolean checked;
    }

}
