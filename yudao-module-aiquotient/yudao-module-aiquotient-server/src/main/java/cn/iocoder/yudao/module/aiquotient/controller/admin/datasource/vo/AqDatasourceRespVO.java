package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数数据源 Response VO")
@Data
public class AqDatasourceRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产库")
    private String name;

    @Schema(description = "描述", example = "生产环境的订单数据库")
    private String description;

    @Schema(description = "数据库类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "mysql")
    private String type;

    @Schema(description = "主机地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    private String host;

    @Schema(description = "端口", requiredMode = Schema.RequiredMode.REQUIRED, example = "3306")
    private Integer port;

    @Schema(description = "数据库名", requiredMode = Schema.RequiredMode.REQUIRED, example = "my_db")
    private String dbName;

    @Schema(description = "Schema名", example = "public")
    private String schemaName;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "root")
    private String username;

    @Schema(description = "额外JDBC参数", example = "useSSL=false")
    private String extraParams;

    @Schema(description = "数据库版本", example = "8.0.33")
    private String dbVersion;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "表数量")
    private Integer tableCount;

}
