package cn.iocoder.yudao.module.aiquotient.controller.app.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "嵌入式助手 - 公开配置 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AqEmbeddedConfigVO {

    @Schema(description = "助手名称", example = "智能数据助手")
    private String name;

    @Schema(description = "欢迎语", example = "你好，请问有什么可以帮您？")
    private String welcomeMsg;

    @Schema(description = "Logo地址", example = "https://example.com/logo.png")
    private String logoUrl;

    @Schema(description = "主题色", example = "#1890ff")
    private String themeColor;

}
