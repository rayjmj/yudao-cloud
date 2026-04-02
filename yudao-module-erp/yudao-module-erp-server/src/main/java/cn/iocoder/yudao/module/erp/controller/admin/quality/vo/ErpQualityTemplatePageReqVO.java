package cn.iocoder.yudao.module.erp.controller.admin.quality.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 检验模板分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpQualityTemplatePageReqVO extends PageParam {

    @Schema(description = "模板名称", example = "OK镜来料检验")
    private String name;

    @Schema(description = "检验类型", example = "1")
    private Integer inspectionType;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
