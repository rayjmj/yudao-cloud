package cn.iocoder.yudao.module.crm.controller.admin.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 医师培训新增/修改 Request VO")
@Data
public class MarketingTrainingSaveReqVO {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "培训课程名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "培训课程名称不能为空")
    private String name;

    @Schema(description = "类型：1-OK镜验配 2-RGP验配 3-护理指导 4-其他")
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

    @Schema(description = "培训记录列表")
    private List<TrainingRecord> records;

    @Data
    public static class TrainingRecord {
        @Schema(description = "医师编号")
        private Long doctorId;
        @Schema(description = "考核结果：0-未参考 1-通过 2-未通过")
        private Integer examResult;
        @Schema(description = "是否授予验配资格")
        private Boolean certified;
        @Schema(description = "认证编号")
        private String certNo;
        @Schema(description = "备注")
        private String remark;
    }

}
