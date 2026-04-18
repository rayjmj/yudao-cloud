package cn.iocoder.yudao.module.databi.controller.admin.font.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 自定义字体 Response VO")
@Data
public class FontRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    @Schema(description = "字体名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "思源黑体")
    private String name;

    @Schema(description = "字体族名", requiredMode = Schema.RequiredMode.REQUIRED, example = "SourceHanSans")
    private String fontFamily;

    @Schema(description = "文件地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://example.com/font.woff2")
    private String fileUrl;

    @Schema(description = "文件大小(字节)", example = "1048576")
    private Long fileSize;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
