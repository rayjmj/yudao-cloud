package cn.iocoder.yudao.module.system.api.push.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "RPC 服务 - App 推送发送给全体 Admin Request DTO")
@Data
public class AppPushSendToAllReqDTO {

    @Schema(description = "推送标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "新公告")
    @NotBlank(message = "推送标题不能为空")
    private String title;

    @Schema(description = "推送内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "您有一条新公告")
    @NotBlank(message = "推送内容不能为空")
    private String body;

    @Schema(description = "扩展数据，如 announcementId/newsId 供 App 跳转")
    private Map<String, String> data;

    @Schema(description = "推送分类，用于按用户偏好过滤", requiredMode = Schema.RequiredMode.REQUIRED, example = "announcement_news")
    @NotBlank(message = "推送分类不能为空")
    private String category;

}
