package cn.iocoder.yudao.module.databi.controller.admin.datasource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - 数据源创建/修改 Request VO")
@Data
public class DatasourceSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "数据源名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "MySQL数据源")
    @NotBlank(message = "数据源名称不能为空")
    private String name;

    @Schema(description = "数据源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "mysql")
    @NotBlank(message = "数据源类型不能为空")
    private String type;

    @Schema(description = "主机地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    @NotBlank(message = "主机地址不能为空")
    private String host;

    @Schema(description = "端口", requiredMode = Schema.RequiredMode.REQUIRED, example = "3306")
    @NotNull(message = "端口不能为空")
    private Integer port;

    @Schema(description = "数据库名", requiredMode = Schema.RequiredMode.REQUIRED, example = "test_db")
    @NotBlank(message = "数据库名不能为空")
    private String dbName;

    @Schema(description = "用户名", example = "root")
    private String username;

    @Schema(description = "密码", example = "123456")
    private String password;

    @Schema(description = "扩展参数", example = "useSSL=false")
    private String extraParams;

    @Schema(description = "是否启用SSH隧道", example = "false")
    private Boolean sshEnabled;

    @Schema(description = "SSH主机", example = "192.168.1.1")
    private String sshHost;

    @Schema(description = "SSH端口", example = "22")
    private Integer sshPort;

    @Schema(description = "SSH用户名", example = "root")
    private String sshUsername;

    @Schema(description = "SSH密码")
    private String sshPassword;

    @Schema(description = "SSH私钥")
    private String sshKey;

    @Schema(description = "连接池最小连接数", example = "1")
    private Integer poolMin;

    @Schema(description = "连接池最大连接数", example = "10")
    private Integer poolMax;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "描述", example = "测试数据源")
    private String description;

}
