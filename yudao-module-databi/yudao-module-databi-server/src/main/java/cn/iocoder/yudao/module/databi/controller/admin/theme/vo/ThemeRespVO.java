package cn.iocoder.yudao.module.databi.controller.admin.theme.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 主题 Response VO")
@Data
public class ThemeRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "主题名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "科技蓝")
    private String name;

    @Schema(description = "主题类型", example = "dashboard")
    private String type;

    @Schema(description = "Logo URL", example = "https://example.com/logo.png")
    private String logoUrl;

    @Schema(description = "登录背景图URL", example = "https://example.com/bg.png")
    private String loginBgUrl;

    @Schema(description = "主色调", example = "#1890ff")
    private String primaryColor;

    @Schema(description = "导航栏样式", example = "dark")
    private String navStyle;

    @Schema(description = "图表配色方案")
    private List<String> chartColorScheme;

    @Schema(description = "自定义CSS")
    private String customCss;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
