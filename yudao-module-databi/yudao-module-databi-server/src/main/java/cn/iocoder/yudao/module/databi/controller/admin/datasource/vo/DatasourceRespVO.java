package cn.iocoder.yudao.module.databi.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 数据源 Response VO")
@Data
public class DatasourceRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "MySQL数据源")
    private String name;

    @Schema(description = "数据源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "mysql")
    private String type;

    @Schema(description = "主机地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    private String host;

    @Schema(description = "端口", requiredMode = Schema.RequiredMode.REQUIRED, example = "3306")
    private Integer port;

    @Schema(description = "数据库名", requiredMode = Schema.RequiredMode.REQUIRED, example = "test_db")
    private String dbName;

    @Schema(description = "用户名", example = "root")
    private String username;

    @Schema(description = "扩展参数", example = "useSSL=false")
    private String extraParams;

    @Schema(description = "是否启用SSH隧道", example = "false")
    private Boolean sshEnabled;

    @Schema(description = "连接池最小连接数", example = "1")
    private Integer poolMin;

    @Schema(description = "连接池最大连接数", example = "10")
    private Integer poolMax;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "最后同步时间")
    private LocalDateTime lastSyncTime;

    @Schema(description = "描述", example = "测试数据源")
    private String description;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
