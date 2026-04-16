package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数数据源新增/修改 Request VO")
@Data
public class AqDatasourceSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "生产库")
    @NotEmpty(message = "数据源名称不能为空")
    private String name;

    @Schema(description = "描述", example = "生产环境的订单数据库")
    private String description;

    @Schema(description = "数据库类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "mysql")
    @NotEmpty(message = "数据库类型不能为空")
    private String type;

    @Schema(description = "主机地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    @NotEmpty(message = "主机地址不能为空")
    private String host;

    @Schema(description = "端口", requiredMode = Schema.RequiredMode.REQUIRED, example = "3306")
    @NotNull(message = "端口不能为空")
    private Integer port;

    @Schema(description = "数据库名", requiredMode = Schema.RequiredMode.REQUIRED, example = "my_db")
    @NotEmpty(message = "数据库名不能为空")
    private String dbName;

    @Schema(description = "Schema名(PG/Oracle)", example = "public")
    private String schemaName;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "root")
    @NotEmpty(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    @NotEmpty(message = "密码不能为空")
    private String password;

    @Schema(description = "额外JDBC参数", example = "useSSL=false")
    private String extraParams;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
