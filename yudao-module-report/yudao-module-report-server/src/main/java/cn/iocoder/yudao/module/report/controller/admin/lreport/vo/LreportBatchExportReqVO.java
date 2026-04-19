package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Schema(description = "报表批量导出 ReqVO")
@Data
public class LreportBatchExportReqVO {

    @Schema(description = "报表ID列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "导出ID列表不能为空")
    private List<Long> ids;
}
