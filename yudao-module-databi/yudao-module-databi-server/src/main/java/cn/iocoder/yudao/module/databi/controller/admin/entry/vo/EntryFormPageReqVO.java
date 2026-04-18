package cn.iocoder.yudao.module.databi.controller.admin.entry.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 数据录入表单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class EntryFormPageReqVO extends PageParam {

    @Schema(description = "表单名称，模糊匹配", example = "采购录入")
    private String name;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
