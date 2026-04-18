package cn.iocoder.yudao.module.databi.controller.admin.dataset.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 数据集创建/修改 Request VO")
@Data
public class DatasetSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "数据集名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售数据集")
    @NotBlank(message = "数据集名称不能为空")
    private String name;

    @Schema(description = "数据集类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据集类型不能为空")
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

    @Schema(description = "API请求头")
    private Map<String, String> apiHeaders;

    @Schema(description = "API请求体")
    private String apiBody;

    @Schema(description = "API数据路径", example = "data.list")
    private String apiDataPath;

    @Schema(description = "Excel文件地址")
    private String excelFileUrl;

    @Schema(description = "是否启用缓存", example = "true")
    private Boolean cacheEnabled;

    @Schema(description = "缓存刷新Cron表达式", example = "0 0 * * *")
    private String cacheRefreshCron;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
