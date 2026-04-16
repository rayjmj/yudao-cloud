package cn.iocoder.yudao.module.aiquotient.controller.admin.permission.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数权限规则分页 Request VO")
@Data
public class AqPermissionPageReqVO extends PageParam {

    @Schema(description = "数据源编号", example = "1")
    private Long datasourceId;

    @Schema(description = "权限名称", example = "订单行权限")
    private String name;

    @Schema(description = "权限类型", example = "0")
    private Integer type;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
