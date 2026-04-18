package cn.iocoder.yudao.module.databi.controller.admin.entry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 数据录入表单创建/修改 Request VO")
@Data
public class EntryFormSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "采购录入表单")
    @NotBlank(message = "表单名称不能为空")
    private String name;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "目标表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "t_purchase")
    @NotBlank(message = "目标表名不能为空")
    private String targetTable;

    @Schema(description = "表单配置")
    private List<Map<String, Object>> formConfig;

    @Schema(description = "提交SQL模板")
    private String submitSqlTemplate;

    @Schema(description = "描述", example = "用于采购数据录入")
    private String description;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

}
