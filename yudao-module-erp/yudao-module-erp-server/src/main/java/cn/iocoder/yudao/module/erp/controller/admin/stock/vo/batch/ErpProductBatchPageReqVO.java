package cn.iocoder.yudao.module.erp.controller.admin.stock.vo.batch;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - ERP 产品批次分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ErpProductBatchPageReqVO extends PageParam {

    @Schema(description = "批次号", example = "PC2026")
    private String batchNo;

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "批次状态", example = "0")
    private Integer status;

}
