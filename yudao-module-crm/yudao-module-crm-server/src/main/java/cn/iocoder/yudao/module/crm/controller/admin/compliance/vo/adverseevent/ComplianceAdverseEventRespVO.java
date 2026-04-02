package cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.adverseevent;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - CRM 不良事件 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ComplianceAdverseEventRespVO {

    @Schema(description = "主键编号", example = "1")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "事件编号", example = "AE-2025-001")
    @ExcelProperty("事件编号")
    private String eventNo;

    @Schema(description = "产品编号", example = "100")
    private Long productId;

    @Schema(description = "产品名称", example = "一次性使用无菌注射器")
    @ExcelProperty("产品名称")
    private String productName;

    @Schema(description = "批次号", example = "L001")
    @ExcelProperty("批次号")
    private String batchNo;

    @Schema(description = "来源类型（1-经销商 2-医院）", example = "2")
    @ExcelProperty("来源类型")
    private Integer sourceType;

    @Schema(description = "来源编号", example = "400")
    private Long sourceId;

    @Schema(description = "事件描述", example = "患者使用后出现不良反应")
    @ExcelProperty("事件描述")
    private String description;

    @Schema(description = "严重程度（1-一般 2-严重 3-危急）", example = "2")
    @ExcelProperty("严重程度")
    private Integer severity;

    @Schema(description = "审批流程实例编号", example = "proc-001")
    private String processInstanceId;

    @Schema(description = "是否触发召回", example = "false")
    @ExcelProperty("是否召回")
    private Boolean triggerRecall;

    @Schema(description = "国家药监局上报状态（0-未上报 1-已上报 2-反馈已收）", example = "0")
    @ExcelProperty("NMPA上报状态")
    private Integer nmpaReportStatus;

    @Schema(description = "备注", example = "已联系相关医院跟进处理")
    private String remark;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
