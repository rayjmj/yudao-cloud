package cn.iocoder.yudao.module.databi.controller.admin.entry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 录入任务创建 Request VO")
@Data
public class EntryTaskSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "表单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "表单编号不能为空")
    private Long formId;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "1月采购录入")
    @NotBlank(message = "任务名称不能为空")
    private String name;

    @Schema(description = "分配类型", example = "user")
    private String assignType;

    @Schema(description = "分配对象编号列表", example = "1,2,3")
    private String assignIds;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
