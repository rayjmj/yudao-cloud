package cn.iocoder.yudao.module.bpm.controller.admin.oa.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Schema(description = "用印申请 Response VO")
@Data
public class BpmOaSealRespVO {
    @Schema(description = "主键", example = "1")
    private Long id;
    @Schema(description = "申请人ID")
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
    @Schema(description = "BPM审批ID")
    private String processInstanceId;
    @Schema(description = "状态", example = "0")
    private Integer status;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
