package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - DataEase 报表入口项 VO（App 端下拉选择用，仅仪表板不含数字大屏）")
@Data
public class DataEaseEntryItemVO {

    @Schema(description = "菜单 ID，用于去重")
    private String id;

    @Schema(description = "报表名称（来自菜单 name）")
    private String name;

    @Schema(description = "DataEase 仪表板 dvId")
    private String dvId;

    @Schema(description = "固定为 dashboard", example = "dashboard")
    private String busiFlag;

    @Schema(description = "排序（来自菜单 sort）")
    private Integer order;
}
