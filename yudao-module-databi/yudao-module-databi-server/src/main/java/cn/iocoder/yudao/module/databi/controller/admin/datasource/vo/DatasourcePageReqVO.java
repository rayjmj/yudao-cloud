package cn.iocoder.yudao.module.databi.controller.admin.datasource.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 数据源分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DatasourcePageReqVO extends PageParam {

    @Schema(description = "数据源名称，模糊匹配", example = "MySQL数据源")
    private String name;

    @Schema(description = "数据源类型", example = "mysql")
    private String type;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
