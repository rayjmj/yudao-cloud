package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 学术活动 Response VO")
@Data
public class MarketingAcademicEventRespVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "活动名称")
    private String name;

    @Schema(description = "类型")
    private Integer eventType;

    @Schema(description = "状态")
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

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "参会人员列表")
    private List<ParticipantVO> participants;

    @Data
    public static class ParticipantVO {
        private Long id;
        private Long doctorId;
        private String doctorName;
        private Integer inviteStatus;
        private Integer checkInStatus;
        private LocalDateTime checkInTime;
        private Boolean followUpCreated;
        private String remark;
    }

}
