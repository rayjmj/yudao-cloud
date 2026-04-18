package cn.iocoder.yudao.module.databi.controller.admin.screen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "管理后台 - 大屏 Response VO")
@Data
public class ScreenRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "大屏名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "数据大屏")
    private String name;

    @Schema(description = "画布宽度", example = "1920")
    private Integer canvasWidth;

    @Schema(description = "画布高度", example = "1080")
    private Integer canvasHeight;

    @Schema(description = "背景配置")
    private Map<String, Object> backgroundConfig;

    @Schema(description = "全局样式配置")
    private Map<String, Object> globalStyle;

    @Schema(description = "发布状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "draft")
    private String status;

    @Schema(description = "是否启用水印", example = "false")
    private Boolean watermarkEnabled;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "封面图URL", example = "https://example.com/cover.png")
    private String coverUrl;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
