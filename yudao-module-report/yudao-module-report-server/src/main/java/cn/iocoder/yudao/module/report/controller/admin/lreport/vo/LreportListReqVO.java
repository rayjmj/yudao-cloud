package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "报表模板列表查询 ReqVO")
@Data
public class LreportListReqVO {

    @Schema(description = "关键词（报表名称）")
    private String keyword;

    @Schema(description = "可见性：public/private")
    private String visibility;

    @Schema(description = "仅查我创建的：1=是")
    private String mine;
}
