package cn.iocoder.yudao.module.infra.controller.admin.hr.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "管理后台 - HR 新闻新增/修改 Request VO")
@Data
public class HrNewsSaveReqVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "新闻标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "新闻标题不能为空")
    private String title;
    @Schema(description = "摘要")
    private String summary;
    @Schema(description = "新闻内容（富文本）")
    private String content;
    @Schema(description = "状态 0=关闭 1=开启", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
}
