package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 学术活动新增/修改 Request VO")
@Data
public class MarketingAcademicEventSaveReqVO {

    @Schema(description = "主键", example = "1")
    private Long id;

    @Schema(description = "活动名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026年全国年会")
    @NotEmpty(message = "活动名称不能为空")
    private String name;

    @Schema(description = "类型：1-全国年会 2-区域沙龙 3-科室会 4-手术演示", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer eventType;

    @Schema(description = "状态：0-筹备中 1-进行中 2-已结束 3-已取消", example = "0")
    private Integer status;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "预算金额")
    private BigDecimal budgetAmount;

    @Schema(description = "实际费用")
    private BigDecimal actualCost;

    @Schema(description = "负责人")
    private Long ownerUserId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "参会人员列表")
    private List<Participant> participants;

    @Data
    public static class Participant {
        @Schema(description = "医师编号")
        private Long doctorId;
        @Schema(description = "邀请状态：0-已邀请 1-已确认 2-已拒绝")
        private Integer inviteStatus;
        @Schema(description = "备注")
        private String remark;
    }

}
