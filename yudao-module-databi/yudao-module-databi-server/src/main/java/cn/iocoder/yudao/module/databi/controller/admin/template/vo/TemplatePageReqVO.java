package cn.iocoder.yudao.module.databi.controller.admin.template.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 模板分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class TemplatePageReqVO extends PageParam {

    @Schema(description = "模板名称，模糊匹配", example = "销售报表")
    private String name;

    @Schema(description = "模板分类", example = "dashboard")
    private String category;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
