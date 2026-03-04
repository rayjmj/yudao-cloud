package cn.iocoder.yudao.module.system.controller.admin.dataease.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - DataEase 仪表板/大屏项 VO")
@Data
public class DataEaseDashboardItemVO {

    @Schema(description = "DataEase 仪表板/大屏 ID（dvId，用于 path 中的 dvId 参数）")
    private String id;

    @Schema(description = "名称")
    private String name;

    @Schema(description = "类型：dashboard=仪表板，dataV=数据大屏")
    private String busiFlag;

    @Schema(description = "子节点（文件夹下的仪表板/大屏）")
    private List<DataEaseDashboardItemVO> children;
}
