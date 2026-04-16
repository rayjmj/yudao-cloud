package cn.iocoder.yudao.module.aiquotient.controller.admin.datasource.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 智能问数数据源分页 Request VO")
@Data
public class AqDatasourcePageReqVO extends PageParam {

    @Schema(description = "数据源名称", example = "生产库")
    private String name;

    @Schema(description = "数据库类型", example = "mysql")
    private String type;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
