package cn.iocoder.yudao.module.databi.controller.admin.dashboard.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 移动端布局保存 Request VO")
@Data
public class MobileLayoutSaveReqVO {

    @Schema(description = "仪表盘编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long dashboardId;

    @Schema(description = "移动端布局配置")
    private List<Map<String, Object>> layoutConfig;

    @Schema(description = "是否启用移动端布局", example = "true")
    private Boolean enabled;

}
