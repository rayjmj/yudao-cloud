package cn.iocoder.yudao.module.bpm.controller.admin.task.vo.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Schema(description = "管理后台 - BPM AI 审批分析 Request VO")
@Data
public class BpmAiAnalysisReqVO {

    @Schema(description = "流程实例 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "xxx-yyy-zzz")
    @NotBlank(message = "流程实例 ID 不能为空")
    private String processInstanceId;

    @Schema(description = "当前任务 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "abc-123")
    @NotBlank(message = "任务 ID 不能为空")
    private String taskId;

    @Schema(description = "表单数据（KV 格式）", example = "{\"amount\": 12500, \"reason\": \"出差\"}")
    private Map<String, Object> formData;

}
