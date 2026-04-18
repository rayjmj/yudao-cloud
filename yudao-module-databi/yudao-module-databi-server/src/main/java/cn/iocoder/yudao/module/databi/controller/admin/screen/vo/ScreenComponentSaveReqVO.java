package cn.iocoder.yudao.module.databi.controller.admin.screen.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Map;

@Schema(description = "管理后台 - 大屏组件保存 Request VO")
@Data
public class ScreenComponentSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "大屏编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "大屏编号不能为空")
    private Long screenId;

    @Schema(description = "组件类型", example = "chart")
    private String componentType;

    @Schema(description = "图表编号", example = "2048")
    private Long chartId;

    @Schema(description = "标题", example = "实时监控")
    private String title;

    @Schema(description = "X坐标", example = "100")
    private Integer posX;

    @Schema(description = "Y坐标", example = "200")
    private Integer posY;

    @Schema(description = "宽度", example = "400")
    private Integer width;

    @Schema(description = "高度", example = "300")
    private Integer height;

    @Schema(description = "旋转角度", example = "0")
    private Integer rotation;

    @Schema(description = "层级", example = "1")
    private Integer zIndex;

    @Schema(description = "分组编号", example = "0")
    private Long groupId;

    @Schema(description = "是否锁定", example = "false")
    private Boolean locked;

    @Schema(description = "是否隐藏", example = "false")
    private Boolean hidden;

    @Schema(description = "组件配置")
    private Map<String, Object> config;

    @Schema(description = "样式配置")
    private Map<String, Object> styleConfig;

    @Schema(description = "动画配置")
    private Map<String, Object> animationConfig;

    @Schema(description = "排序序号", example = "0")
    private Integer ordinal;

}
