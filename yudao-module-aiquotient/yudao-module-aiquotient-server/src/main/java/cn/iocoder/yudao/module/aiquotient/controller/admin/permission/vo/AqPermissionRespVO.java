package cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 智能问数权限规则 Response VO")
@Data
public class AqPermissionRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "数据源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long datasourceId;

    @Schema(description = "权限名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "订单行权限")
    private String name;

    @Schema(description = "权限类型: 0=行权限 1=列权限", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer type;

    @Schema(description = "表名", requiredMode = Schema.RequiredMode.REQUIRED, example = "t_order")
    private String tableName;

    @Schema(description = "过滤表达式", example = "user_id = ${userId}")
    private String filterExpr;

    @Schema(description = "用户编号列表(逗号分隔)", example = "1,2,3")
    private String userIds;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
