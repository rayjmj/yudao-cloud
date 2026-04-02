package cn.iocoder.yudao.module.erp.controller.admin.quality.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 检验单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpQualityInspectionPageReqVO extends PageParam {

    @Schema(description = "检验单号", example = "IQC20260301")
    private String inspectionNo;

    @Schema(description = "检验类型", example = "1")
    private Integer inspectionType;

    @Schema(description = "检验结果", example = "1")
    private Integer result;

    @Schema(description = "产品编号")
    private Long productId;

}
