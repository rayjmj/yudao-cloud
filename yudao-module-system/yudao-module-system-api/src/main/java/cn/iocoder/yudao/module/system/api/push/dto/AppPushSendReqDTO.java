package cn.iocoder.yudao.module.system.api.push.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "RPC 服务 - App 推送发送 Request DTO")
@Data
public class AppPushSendReqDTO {

    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    @Schema(description = "推送标题", example = "待办审批")
    private String title;

    @Schema(description = "推送内容", example = "您有新的待办任务")
    private String body;

    @Schema(description = "扩展数据，如 processInstanceId、taskId 供 App 跳转")
    private Map<String, String> data;

    @Schema(description = "推送分类，用于按用户偏好过滤：approval/attendance/report_received/report_commented/meeting_remind/announcement_news")
    private String category;

}
