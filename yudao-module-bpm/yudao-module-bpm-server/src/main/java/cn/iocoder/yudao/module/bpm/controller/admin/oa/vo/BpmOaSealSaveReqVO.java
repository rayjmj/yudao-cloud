package cn.iocoder.yudao.module.bpm.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "用印申请保存 Request VO")
@Data
public class BpmOaSealSaveReqVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "申请人ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请人ID不能为空")
    private Long userId;
    @Schema(description = "申请单号")
    private String requestNo;
    @Schema(description = "印章类型", example = "1")
    private Integer sealType;
    @Schema(description = "用印目的")
    private String usePurpose;
    @Schema(description = "文件名称")
    private String documentName;
    @Schema(description = "用印份数")
    private Integer copies;
    @Schema(description = "用印时间")
    private LocalDateTime useTime;
    @Schema(description = "关联业务类型")
    private String bizType;
    @Schema(description = "关联业务ID")
    private Long bizId;
    @Schema(description = "状态", example = "0")
    private Integer status;
}
