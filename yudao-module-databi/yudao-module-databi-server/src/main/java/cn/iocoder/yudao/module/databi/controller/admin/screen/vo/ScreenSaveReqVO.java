package cn.iocoder.yudao.module.databi.controller.admin.screen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 大屏创建/修改 Request VO")
@Data
public class ScreenSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "大屏名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "数据大屏")
    @NotBlank(message = "大屏名称不能为空")
    private String name;

    @Schema(description = "画布宽度", example = "1920")
    private Integer canvasWidth;

    @Schema(description = "画布高度", example = "1080")
    private Integer canvasHeight;

    @Schema(description = "背景配置")
    private Map<String, Object> backgroundConfig;

    @Schema(description = "全局样式配置")
    private Map<String, Object> globalStyle;

    @Schema(description = "是否启用水印", example = "false")
    private Boolean watermarkEnabled;

    @Schema(description = "外部参数")
    private List<Map<String, Object>> externalParams;

    @Schema(description = "文件夹编号", example = "1")
    private Long folderId;

    @Schema(description = "封面图URL", example = "https://example.com/cover.png")
    private String coverUrl;

}
