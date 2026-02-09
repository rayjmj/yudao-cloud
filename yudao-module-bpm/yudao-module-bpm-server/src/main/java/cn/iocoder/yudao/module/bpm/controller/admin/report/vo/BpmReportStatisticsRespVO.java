package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 汇报统计概览 Response VO")
@Data
public class BpmReportStatisticsRespVO {

    @Schema(description = "今日提交数")
    private Long todayCount;

    @Schema(description = "本周提交数")
    private Long weekCount;

    @Schema(description = "本月提交数")
    private Long monthCount;

    @Schema(description = "今日应提交人数")
    private Long todayShouldCount;

    @Schema(description = "今日提交率（百分比）")
    private Double todayRate;

    @Schema(description = "按模板统计")
    private List<TemplateStatVO> templateStats;

    @Data
    public static class TemplateStatVO {
        @Schema(description = "模板 ID")
        private Long templateId;

        @Schema(description = "模板名称")
        private String templateName;

        @Schema(description = "提交数")
        private Long count;
    }

}
