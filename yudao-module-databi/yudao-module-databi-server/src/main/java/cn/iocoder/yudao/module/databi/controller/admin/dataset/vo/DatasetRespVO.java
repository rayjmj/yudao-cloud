package cn.iocoder.yudao.module.databi.controller.admin.dataset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 数据集 Response VO")
@Data
public class DatasetRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "数据集名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售数据集")
    private String name;

    @Schema(description = "数据集类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    @Schema(description = "数据源编号", example = "1024")
    private Long datasourceId;

    @Schema(description = "SQL内容", example = "SELECT * FROM t_order")
    private String sqlContent;

    @Schema(description = "SQL参数")
    private List<Map<String, Object>> sqlParams;

    @Schema(description = "表关联配置")
    private Map<String, Object> joinConfig;

    @Schema(description = "API地址", example = "https://api.example.com/data")
    private String apiUrl;

    @Schema(description = "API请求方法", example = "GET")
    private String apiMethod;

    @Schema(description = "Excel文件地址")
    private String excelFileUrl;

    @Schema(description = "是否启用缓存", example = "true")
    private Boolean cacheEnabled;

    @Schema(description = "缓存刷新Cron表达式", example = "0 0 * * *")
    private String cacheRefreshCron;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
