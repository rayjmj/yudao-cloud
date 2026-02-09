package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 提交/保存汇报 Request VO")
@Data
public class BpmReportCreateReqVO {

    @Schema(description = "汇报编号（更新草稿时传）", example = "1")
    private Long id;

    @Schema(description = "模板 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "模板 ID 不能为空")
    private Long templateId;

    @Schema(description = "汇报标题", example = "2026-02-08 日报")
    private String title;

    @Schema(description = "汇报内容（JSON key-value）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "汇报内容不能为空")
    private Map<String, Object> content;

    @Schema(description = "汇报日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "汇报日期不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate reportDate;

    @Schema(description = "接收人 ID 列表")
    private List<Long> receiverIds;

    @Schema(description = "状态：0=草稿 1=已提交", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
