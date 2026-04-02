package cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 产品召回分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ServiceProductRecallPageReqVO extends PageParam {

    @Schema(description = "召回编号")
    private String recallNo;

    @Schema(description = "产品编号")
    private Long productId;

    @Schema(description = "状态：0-进行中 1-已完成")
    private Integer status;

}
