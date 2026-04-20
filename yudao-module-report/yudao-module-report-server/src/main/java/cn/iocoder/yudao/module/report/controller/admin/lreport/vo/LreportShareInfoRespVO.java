package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "公开预览 - 分享报表信息 Response VO")
@Data
public class LreportShareInfoRespVO {

    @Schema(description = "报表名称")
    private String reportName;

    @Schema(description = "是否需要密码")
    private Boolean requirePassword;

    @Schema(description = "报表路径（验证通过后返回）")
    private String reportPath;

    @Schema(description = "固定参数（已合并）")
    private java.util.Map<String, Object> fixedParams;

    @Schema(description = "是否已过期")
    private Boolean expired;
}
