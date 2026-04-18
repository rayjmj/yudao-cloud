package cn.iocoder.yudao.module.databi.controller.admin.theme.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Schema(description = "管理后台 - 主题创建/修改 Request VO")
@Data
public class ThemeSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "主题名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "科技蓝")
    @NotBlank(message = "主题名称不能为空")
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

}
