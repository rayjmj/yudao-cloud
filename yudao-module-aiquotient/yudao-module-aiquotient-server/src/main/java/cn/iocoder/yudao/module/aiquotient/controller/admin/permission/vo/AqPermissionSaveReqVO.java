package cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数权限规则新增/修改 Request VO")
@Data
public class AqPermissionSaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "数据源编号不能为空")
    private Long datasourceId;

    @Schema(description = "权限名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "订单行权限")
    @NotEmpty(message = "权限名称不能为空")
    private String name;

    @Schema(description = "权限类型: 0=行权限 1=列权限", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "权限类型不能为空")
    private Integer type;

    @Schema(description = "表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "t_order")
    @NotEmpty(message = "表名不能为空")
    private String tableName;

    @Schema(description = "过滤表达式", example = "user_id = ${userId}")
    private String filterExpr;

    @Schema(description = "用户编号列表(逗号分隔，空表示对所有人生效)", example = "1,2,3")
    @Pattern(regexp = "^(\\d+(,\\d+)*)?$", message = "userIds 只能为逗号分隔的数字用户ID")
    private String userIds;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
