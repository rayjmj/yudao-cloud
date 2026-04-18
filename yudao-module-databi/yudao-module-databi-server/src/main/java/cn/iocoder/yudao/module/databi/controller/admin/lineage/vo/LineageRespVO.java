package cn.iocoder.yudao.module.databi.controller.admin.lineage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 数据血缘 Response VO")
@Data
public class LineageRespVO {

    @Schema(description = "节点列表")
    private List<LineageNode> nodes;

    @Schema(description = "边列表")
    private List<LineageEdge> edges;

    @Data
    @Schema(description = "血缘节点")
    public static class LineageNode {

        @Schema(description = "节点编号", example = "datasource_1")
        private String id;

        @Schema(description = "节点名称", example = "MySQL数据源")
        private String name;

        @Schema(description = "节点类型", example = "datasource")
        private String type;

        @Schema(description = "扩展属性")
        private Map<String, Object> properties;

    }

    @Data
    @Schema(description = "血缘边")
    public static class LineageEdge {

        @Schema(description = "源节点编号", example = "datasource_1")
        private String source;

        @Schema(description = "目标节点编号", example = "dataset_1")
        private String target;

        @Schema(description = "关系类型", example = "derive")
        private String relation;

    }

}
