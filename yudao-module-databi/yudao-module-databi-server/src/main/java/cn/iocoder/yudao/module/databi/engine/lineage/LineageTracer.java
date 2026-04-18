package cn.iocoder.yudao.module.databi.engine.lineage;

import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardWidgetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenComponentDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenDO;
import cn.iocoder.yudao.module.databi.dal.mysql.chart.ChartMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dashboard.DashboardMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dashboard.DashboardWidgetMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.datasource.DatasourceMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.screen.ScreenComponentMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.screen.ScreenMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * DataBI 数据血缘追溯引擎
 * <p>
 * 支持正向（datasource → dataset → chart → dashboard/screen）和
 * 反向（dashboard/screen → chart → dataset → datasource）的数据血缘追溯。
 * <p>
 * 返回节点(nodes)和边(edges)的图结构，便于前端渲染血缘关系图。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class LineageTracer {

    private final DatasourceMapper datasourceMapper;
    private final DatasetMapper datasetMapper;
    private final ChartMapper chartMapper;
    private final DashboardMapper dashboardMapper;
    private final DashboardWidgetMapper dashboardWidgetMapper;
    private final ScreenMapper screenMapper;
    private final ScreenComponentMapper screenComponentMapper;

    public LineageTracer(DatasourceMapper datasourceMapper,
                         DatasetMapper datasetMapper,
                         ChartMapper chartMapper,
                         DashboardMapper dashboardMapper,
                         DashboardWidgetMapper dashboardWidgetMapper,
                         ScreenMapper screenMapper,
                         ScreenComponentMapper screenComponentMapper) {
        this.datasourceMapper = datasourceMapper;
        this.datasetMapper = datasetMapper;
        this.chartMapper = chartMapper;
        this.dashboardMapper = dashboardMapper;
        this.dashboardWidgetMapper = dashboardWidgetMapper;
        this.screenMapper = screenMapper;
        this.screenComponentMapper = screenComponentMapper;
    }

    /**
     * 追溯数据血缘
     *
     * @param resourceType 资源类型: datasource / dataset / chart / dashboard / screen
     * @param resourceId   资源编号
     * @param direction    追溯方向: "forward"（下游）或 "backward"（上游）
     * @return 血缘图结构: {nodes: [{type, id, name}], edges: [{from, to}]}
     */
    public Map<String, Object> trace(String resourceType, Long resourceId, String direction) {
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();
        Set<String> visitedNodes = new HashSet<>();

        if ("forward".equals(direction)) {
            traceForward(resourceType, resourceId, nodes, edges, visitedNodes);
        } else if ("backward".equals(direction)) {
            traceBackward(resourceType, resourceId, nodes, edges, visitedNodes);
        } else {
            throw new IllegalArgumentException("不支持的追溯方向: " + direction + "，仅支持 forward/backward");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("nodes", nodes);
        result.put("edges", edges);

        log.info("[DataBI] 血缘追溯完成: type={}, id={}, direction={}, nodes={}, edges={}",
                resourceType, resourceId, direction, nodes.size(), edges.size());
        return result;
    }

    /**
     * 正向追溯: datasource → datasets → charts → dashboards/screens
     */
    private void traceForward(String resourceType, Long resourceId,
                               List<Map<String, Object>> nodes,
                               List<Map<String, Object>> edges,
                               Set<String> visited) {
        String nodeKey = resourceType + ":" + resourceId;
        if (visited.contains(nodeKey)) {
            return;
        }
        visited.add(nodeKey);

        switch (resourceType) {
            case "datasource" -> {
                DatasourceDO ds = datasourceMapper.selectById(resourceId);
                if (ds == null) return;
                addNode(nodes, "datasource", ds.getId(), ds.getName());

                // 查找引用此数据源的 datasets
                List<DatasetDO> datasets = datasetMapper.selectList(
                        new LambdaQueryWrapper<DatasetDO>().eq(DatasetDO::getDatasourceId, resourceId));
                for (DatasetDO dataset : datasets) {
                    addEdge(edges, "datasource:" + resourceId, "dataset:" + dataset.getId());
                    traceForward("dataset", dataset.getId(), nodes, edges, visited);
                }
            }
            case "dataset" -> {
                DatasetDO dataset = datasetMapper.selectById(resourceId);
                if (dataset == null) return;
                addNode(nodes, "dataset", dataset.getId(), dataset.getName());

                // 查找引用此数据集的 charts
                List<ChartDO> charts = chartMapper.selectList(
                        new LambdaQueryWrapper<ChartDO>().eq(ChartDO::getDatasetId, resourceId));
                for (ChartDO chart : charts) {
                    addEdge(edges, "dataset:" + resourceId, "chart:" + chart.getId());
                    traceForward("chart", chart.getId(), nodes, edges, visited);
                }
            }
            case "chart" -> {
                ChartDO chart = chartMapper.selectById(resourceId);
                if (chart == null) return;
                addNode(nodes, "chart", chart.getId(), chart.getName());

                // 查找引用此图表的 dashboard widgets
                List<DashboardWidgetDO> widgets = dashboardWidgetMapper.selectList(
                        new LambdaQueryWrapper<DashboardWidgetDO>().eq(DashboardWidgetDO::getChartId, resourceId));
                Set<Long> dashboardIds = new HashSet<>();
                for (DashboardWidgetDO widget : widgets) {
                    if (dashboardIds.add(widget.getDashboardId())) {
                        addEdge(edges, "chart:" + resourceId, "dashboard:" + widget.getDashboardId());
                        traceForward("dashboard", widget.getDashboardId(), nodes, edges, visited);
                    }
                }

                // 查找引用此图表的 screen components
                List<ScreenComponentDO> comps = screenComponentMapper.selectList(
                        new LambdaQueryWrapper<ScreenComponentDO>().eq(ScreenComponentDO::getChartId, resourceId));
                Set<Long> screenIds = new HashSet<>();
                for (ScreenComponentDO comp : comps) {
                    if (screenIds.add(comp.getScreenId())) {
                        addEdge(edges, "chart:" + resourceId, "screen:" + comp.getScreenId());
                        traceForward("screen", comp.getScreenId(), nodes, edges, visited);
                    }
                }
            }
            case "dashboard" -> {
                DashboardDO dashboard = dashboardMapper.selectById(resourceId);
                if (dashboard != null) {
                    addNode(nodes, "dashboard", dashboard.getId(), dashboard.getName());
                }
            }
            case "screen" -> {
                ScreenDO screen = screenMapper.selectById(resourceId);
                if (screen != null) {
                    addNode(nodes, "screen", screen.getId(), screen.getName());
                }
            }
            default -> log.warn("[DataBI] 不支持的血缘资源类型: {}", resourceType);
        }
    }

    /**
     * 反向追溯: dashboard/screen → charts → datasets → datasources
     */
    private void traceBackward(String resourceType, Long resourceId,
                                List<Map<String, Object>> nodes,
                                List<Map<String, Object>> edges,
                                Set<String> visited) {
        String nodeKey = resourceType + ":" + resourceId;
        if (visited.contains(nodeKey)) {
            return;
        }
        visited.add(nodeKey);

        switch (resourceType) {
            case "dashboard" -> {
                DashboardDO dashboard = dashboardMapper.selectById(resourceId);
                if (dashboard == null) return;
                addNode(nodes, "dashboard", dashboard.getId(), dashboard.getName());

                // 查找此仪表盘的所有 widgets 中的 chartId
                List<DashboardWidgetDO> widgets = dashboardWidgetMapper.selectList(
                        new LambdaQueryWrapper<DashboardWidgetDO>().eq(DashboardWidgetDO::getDashboardId, resourceId));
                for (DashboardWidgetDO widget : widgets) {
                    if (widget.getChartId() != null) {
                        addEdge(edges, "chart:" + widget.getChartId(), "dashboard:" + resourceId);
                        traceBackward("chart", widget.getChartId(), nodes, edges, visited);
                    }
                }
            }
            case "screen" -> {
                ScreenDO screen = screenMapper.selectById(resourceId);
                if (screen == null) return;
                addNode(nodes, "screen", screen.getId(), screen.getName());

                List<ScreenComponentDO> comps = screenComponentMapper.selectList(
                        new LambdaQueryWrapper<ScreenComponentDO>().eq(ScreenComponentDO::getScreenId, resourceId));
                for (ScreenComponentDO comp : comps) {
                    if (comp.getChartId() != null) {
                        addEdge(edges, "chart:" + comp.getChartId(), "screen:" + resourceId);
                        traceBackward("chart", comp.getChartId(), nodes, edges, visited);
                    }
                }
            }
            case "chart" -> {
                ChartDO chart = chartMapper.selectById(resourceId);
                if (chart == null) return;
                addNode(nodes, "chart", chart.getId(), chart.getName());

                if (chart.getDatasetId() != null) {
                    addEdge(edges, "dataset:" + chart.getDatasetId(), "chart:" + resourceId);
                    traceBackward("dataset", chart.getDatasetId(), nodes, edges, visited);
                }
            }
            case "dataset" -> {
                DatasetDO dataset = datasetMapper.selectById(resourceId);
                if (dataset == null) return;
                addNode(nodes, "dataset", dataset.getId(), dataset.getName());

                if (dataset.getDatasourceId() != null) {
                    addEdge(edges, "datasource:" + dataset.getDatasourceId(), "dataset:" + resourceId);
                    traceBackward("datasource", dataset.getDatasourceId(), nodes, edges, visited);
                }
            }
            case "datasource" -> {
                DatasourceDO ds = datasourceMapper.selectById(resourceId);
                if (ds != null) {
                    addNode(nodes, "datasource", ds.getId(), ds.getName());
                }
            }
            default -> log.warn("[DataBI] 不支持的血缘资源类型: {}", resourceType);
        }
    }

    private void addNode(List<Map<String, Object>> nodes, String type, Long id, String name) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("type", type);
        node.put("id", id);
        node.put("name", name);
        nodes.add(node);
    }

    private void addEdge(List<Map<String, Object>> edges, String from, String to) {
        Map<String, Object> edge = new LinkedHashMap<>();
        edge.put("from", from);
        edge.put("to", to);
        edges.add(edge);
    }

}
