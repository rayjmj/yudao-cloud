package cn.iocoder.yudao.module.bpm.controller.admin.report.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 汇报记录分页 Request VO")
@Data
public class BpmReportPageReqVO extends PageParam {

    @Schema(description = "模板 ID", example = "1")
    private Long templateId;

    @Schema(description = "提交人 ID", example = "1")
    private Long userId;

    @Schema(description = "状态：0=草稿 1=已提交", example = "1")
    private Integer status;

    @Schema(description = "汇报日期-开始")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate reportDateStart;

    @Schema(description = "汇报日期-结束")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate reportDateEnd;

}
