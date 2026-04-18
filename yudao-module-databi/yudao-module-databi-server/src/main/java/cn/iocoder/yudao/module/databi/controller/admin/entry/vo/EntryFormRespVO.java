package cn.iocoder.yudao.module.databi.controller.admin.entry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 数据录入表单 Response VO")
@Data
public class EntryFormRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "采购录入表单")
    private String name;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long datasourceId;

    @Schema(description = "目标表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "t_purchase")
    private String targetTable;

    @Schema(description = "表单配置")
    private List<Map<String, Object>> formConfig;

    @Schema(description = "描述", example = "用于采购数据录入")
    private String description;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
