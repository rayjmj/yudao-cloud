package cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 质量投诉分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ServiceQualityComplaintPageReqVO extends PageParam {

    @Schema(description = "投诉编号")
    private String complaintNo;

    @Schema(description = "来源：1-经销商 2-医院")
    private Integer sourceType;

    @Schema(description = "类型：1-产品质量 2-包装问题 3-运输损坏")
    private Integer complaintType;

    @Schema(description = "状态：0-待处理 1-处理中 2-已关闭")
    private Integer status;

    @Schema(description = "产品编号")
    private Long productId;

}
