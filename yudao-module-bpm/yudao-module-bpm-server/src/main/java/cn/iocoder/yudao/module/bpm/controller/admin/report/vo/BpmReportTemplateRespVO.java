package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 汇报模板 Response VO")
@Data
public class BpmReportTemplateRespVO {

    @Schema(description = "模板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "日报")
    private String name;

    @Schema(description = "模板名称多语言 JSON", example = "{\"zh\":\"日报\",\"en\":\"Daily Report\",\"ja\":\"日報\"}")
    private String nameI18n;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer type;

    @Schema(description = "图标标识", example = "daily")
    private String icon;

    @Schema(description = "模板说明", example = "每日工作汇报")
    private String description;

    @Schema(description = "模板说明多语言 JSON", example = "{\"zh\":\"每日工作汇报\",\"en\":\"Daily work report\",\"ja\":\"日次業務報告\"}")
    private String descriptionI18n;

    @Schema(description = "模板字段定义")
    private List<BpmReportTemplateDO.TemplateField> fields;

    @Schema(description = "默认接收人 ID 列表")
    private List<Long> defaultReceiverIds;

    @Schema(description = "是否开启定时提醒")
    private Boolean remindEnabled;

    @Schema(description = "提醒 CRON 表达式")
    private String remindCron;

    @Schema(description = "提醒时间")
    private String remindTime;

    @Schema(description = "状态：0=启用 1=禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    private Integer status;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
