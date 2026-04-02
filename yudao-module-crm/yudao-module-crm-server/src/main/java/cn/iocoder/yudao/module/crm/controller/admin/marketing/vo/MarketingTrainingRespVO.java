package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 医师培训 Response VO")
@Data
public class MarketingTrainingRespVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "培训课程名称")
    private String name;

    @Schema(description = "类型")
    private Integer trainingType;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "地点")
    private String location;

    @Schema(description = "培训费用")
    private BigDecimal budgetAmount;

    @Schema(description = "负责人")
    private Long ownerUserId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "培训记录列表")
    private List<TrainingRecordVO> records;

    @Data
    public static class TrainingRecordVO {
        private Long id;
        private Long doctorId;
        private String doctorName;
        private Integer examResult;
        private Boolean certified;
        private String certNo;
        private String remark;
    }

}
