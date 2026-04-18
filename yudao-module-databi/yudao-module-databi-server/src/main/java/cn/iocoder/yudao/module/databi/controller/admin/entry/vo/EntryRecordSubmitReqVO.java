package cn.iocoder.yudao.module.databi.controller.admin.entry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "管理后台 - 录入数据提交 Request VO")
@Data
public class EntryRecordSubmitReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "任务编号不能为空")
    private Long taskId;

    @Schema(description = "表单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "表单编号不能为空")
    private Long formId;

    @Schema(description = "提交数据")
    private Map<String, Object> submitData;

}
