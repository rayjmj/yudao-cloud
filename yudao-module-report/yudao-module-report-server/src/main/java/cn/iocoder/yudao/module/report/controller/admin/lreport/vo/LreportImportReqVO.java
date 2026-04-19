package cn.iocoder.yudao.module.report.controller.admin.lreport.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "报表导入 ReqVO")
@Data
public class LreportImportReqVO {

    @Schema(description = "报表名称（从文件解析，可由用户修改）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "报表名称不能为空")
    private String reportName;

    @Schema(description = "报表 XML 内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "报表内容不能为空")
    private String xmlContent;

    @Schema(description = "冲突处理策略：create_new=新建 / update=覆盖更新", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "冲突策略不能为空")
    @Pattern(regexp = "create_new|update", message = "策略只能是 create_new 或 update")
    private String strategy;
}
