package cn.iocoder.yudao.module.databi.engine.template;

import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardWidgetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetFieldDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenComponentDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenDO;
import cn.iocoder.yudao.module.databi.dal.mysql.chart.ChartMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dashboard.DashboardMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dashboard.DashboardWidgetMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetFieldMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.screen.ScreenComponentMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.screen.ScreenMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * DataBI 模板快照构建器
 * <p>
 * 将仪表盘/大屏递归导出为 JSON 快照模板，包含 widgets/charts/datasets/fields 等全部关联数据，
 * 并剥离 datasourceId 以解耦具体数据源。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class TemplateSnapshotBuilder {

    private final DashboardMapper dashboardMapper;
    private final DashboardWidgetMapper dashboardWidgetMapper;
    private final ScreenMapper screenMapper;
    private final ScreenComponentMapper screenComponentMapper;
    private final ChartMapper chartMapper;
    private final DatasetMapper datasetMapper;
    private final DatasetFieldMapper datasetFieldMapper;

    public TemplateSnapshotBuilder(DashboardMapper dashboardMapper,
                                   DashboardWidgetMapper dashboardWidgetMapper,
                                   ScreenMapper screenMapper,
                                   ScreenComponentMapper screenComponentMapper,
                                   ChartMapper chartMapper,
                                   DatasetMapper datasetMapper,
                                   DatasetFieldMapper datasetFieldMapper) {
        this.dashboardMapper = dashboardMapper;
        this.dashboardWidgetMapper = dashboardWidgetMapper;
        this.screenMapper = screenMapper;
        this.screenComponentMapper = screenComponentMapper;
        this.chartMapper = chartMapper;
        this.datasetMapper = datasetMapper;
        this.datasetFieldMapper = datasetFieldMapper;
    }

    /**
     * 导出仪表盘快照模板
     * <p>
     * 递归收集 dashboard → widgets → charts → datasets → fields，
     * 返回 JSON 可序列化的 Map
     *
     * @param dashboardId 仪表盘编号
     * @return 快照 Map
     */
    public Map<String, Object> exportDashboardSnapshot(Long dashboardId) {
        DashboardDO dashboard = dashboardMapper.selectById(dashboardId);
        if (dashboard == null) {
            throw new IllegalArgumentException("仪表盘不存在: " + dashboardId);
        }

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("type", "dashboard");
        snapshot.put("name", dashboard.getName());
        snapshot.put("layoutConfig", dashboard.getLayoutConfig());
        snapshot.put("globalStyle", dashboard.getGlobalStyle());
        snapshot.put("watermarkEnabled", dashboard.getWatermarkEnabled());
        snapshot.put("watermarkContent", dashboard.getWatermarkContent());
        snapshot.put("externalParams", dashboard.getExternalParams());

        // 收集 widgets
        List<DashboardWidgetDO> widgets = dashboardWidgetMapper.selectList(
                new LambdaQueryWrapper<DashboardWidgetDO>()
                        .eq(DashboardWidgetDO::getDashboardId, dashboardId)
                        .orderByAsc(DashboardWidgetDO::getOrdinal));

        Set<Long> chartIds = new LinkedHashSet<>();
        List<Map<String, Object>> widgetSnapshots = new ArrayList<>();
        for (DashboardWidgetDO widget : widgets) {
            Map<String, Object> ws = new LinkedHashMap<>();
            ws.put("widgetType", widget.getWidgetType());
            ws.put("chartId", widget.getChartId()); // 临时引用，用于关联
            ws.put("title", widget.getTitle());
            ws.put("gridX", widget.getGridX());
            ws.put("gridY", widget.getGridY());
            ws.put("gridW", widget.getGridW());
            ws.put("gridH", widget.getGridH());
            ws.put("config", widget.getConfig());
            ws.put("styleConfig", widget.getStyleConfig());
            ws.put("ordinal", widget.getOrdinal());
            widgetSnapshots.add(ws);

            if (widget.getChartId() != null) {
                chartIds.add(widget.getChartId());
            }
        }
        snapshot.put("widgets", widgetSnapshots);

        // 收集 charts 和 datasets
        Map<String, Object> chartsAndDatasets = collectChartsAndDatasets(chartIds);
        snapshot.put("charts", chartsAndDatasets.get("charts"));
        snapshot.put("datasets", chartsAndDatasets.get("datasets"));

        log.info("[DataBI] 导出仪表盘快照: dashboardId={}, widgets={}, charts={}, datasets={}",
                dashboardId, widgetSnapshots.size(),
                ((List<?>) chartsAndDatasets.get("charts")).size(),
                ((List<?>) chartsAndDatasets.get("datasets")).size());
        return snapshot;
    }

    /**
     * 导出大屏快照模板
     *
     * @param screenId 大屏编号
     * @return 快照 Map
     */
    public Map<String, Object> exportScreenSnapshot(Long screenId) {
        ScreenDO screen = screenMapper.selectById(screenId);
        if (screen == null) {
            throw new IllegalArgumentException("大屏不存在: " + screenId);
        }

        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("type", "screen");
        snapshot.put("name", screen.getName());
        snapshot.put("canvasWidth", screen.getCanvasWidth());
        snapshot.put("canvasHeight", screen.getCanvasHeight());
        snapshot.put("backgroundConfig", screen.getBackgroundConfig());
        snapshot.put("globalStyle", screen.getGlobalStyle());
        snapshot.put("watermarkEnabled", screen.getWatermarkEnabled());
        snapshot.put("externalParams", screen.getExternalParams());

        // 收集 components
        List<ScreenComponentDO> components = screenComponentMapper.selectList(
                new LambdaQueryWrapper<ScreenComponentDO>()
                        .eq(ScreenComponentDO::getScreenId, screenId)
                        .orderByAsc(ScreenComponentDO::getOrdinal));

        Set<Long> chartIds = new LinkedHashSet<>();
        List<Map<String, Object>> componentSnapshots = new ArrayList<>();
        for (ScreenComponentDO comp : components) {
            Map<String, Object> cs = new LinkedHashMap<>();
            cs.put("componentType", comp.getComponentType());
            cs.put("chartId", comp.getChartId());
            cs.put("title", comp.getTitle());
            cs.put("posX", comp.getPosX());
            cs.put("posY", comp.getPosY());
            cs.put("width", comp.getWidth());
            cs.put("height", comp.getHeight());
            cs.put("rotation", comp.getRotation());
            cs.put("zIndex", comp.getZIndex());
            cs.put("locked", comp.getLocked());
            cs.put("hidden", comp.getHidden());
            cs.put("config", comp.getConfig());
            cs.put("styleConfig", comp.getStyleConfig());
            cs.put("animationConfig", comp.getAnimationConfig());
            cs.put("ordinal", comp.getOrdinal());
            componentSnapshots.add(cs);

            if (comp.getChartId() != null) {
                chartIds.add(comp.getChartId());
            }
        }
        snapshot.put("components", componentSnapshots);

        // 收集 charts 和 datasets
        Map<String, Object> chartsAndDatasets = collectChartsAndDatasets(chartIds);
        snapshot.put("charts", chartsAndDatasets.get("charts"));
        snapshot.put("datasets", chartsAndDatasets.get("datasets"));

        log.info("[DataBI] 导出大屏快照: screenId={}, components={}, charts={}, datasets={}",
                screenId, componentSnapshots.size(),
                ((List<?>) chartsAndDatasets.get("charts")).size(),
                ((List<?>) chartsAndDatasets.get("datasets")).size());
        return snapshot;
    }

    /**
     * 收集图表和数据集（含字段），剥离 datasourceId
     */
    private Map<String, Object> collectChartsAndDatasets(Set<Long> chartIds) {
        Map<String, Object> result = new LinkedHashMap<>();

        List<Map<String, Object>> chartSnapshots = new ArrayList<>();
        Set<Long> datasetIds = new LinkedHashSet<>();

        if (!chartIds.isEmpty()) {
            List<ChartDO> charts = chartMapper.selectBatchIds(chartIds);
            for (ChartDO chart : charts) {
                Map<String, Object> cs = new LinkedHashMap<>();
                cs.put("id", chart.getId()); // 用于 widget 关联
                cs.put("name", chart.getName());
                cs.put("chartType", chart.getChartType());
                cs.put("datasetId", chart.getDatasetId()); // 用于 dataset 关联
                cs.put("dimensions", chart.getDimensions());
                cs.put("metrics", chart.getMetrics());
                cs.put("filters", chart.getFilters());
                cs.put("sorts", chart.getSorts());
                cs.put("styleConfig", chart.getStyleConfig());
                cs.put("customOption", chart.getCustomOption());
                cs.put("referenceLines", chart.getReferenceLines());
                cs.put("conditionalStyles", chart.getConditionalStyles());
                cs.put("nullHandling", chart.getNullHandling());
                cs.put("refreshInterval", chart.getRefreshInterval());
                cs.put("drillFields", chart.getDrillFields());
                cs.put("linkageConfig", chart.getLinkageConfig());
                cs.put("resultLimit", chart.getResultLimit());
                chartSnapshots.add(cs);

                if (chart.getDatasetId() != null) {
                    datasetIds.add(chart.getDatasetId());
                }
            }
        }

        // 收集 datasets（剥离 datasourceId）
        List<Map<String, Object>> datasetSnapshots = new ArrayList<>();
        if (!datasetIds.isEmpty()) {
            List<DatasetDO> datasets = datasetMapper.selectBatchIds(datasetIds);
            for (DatasetDO ds : datasets) {
                Map<String, Object> dss = new LinkedHashMap<>();
                dss.put("id", ds.getId()); // 用于 chart 关联
                dss.put("name", ds.getName());
                dss.put("type", ds.getType());
                // 注意: 不包含 datasourceId，模板导入时由用户指定
                dss.put("sqlContent", ds.getSqlContent());
                dss.put("sqlParams", ds.getSqlParams());
                dss.put("joinConfig", ds.getJoinConfig());

                // 收集字段，使用 originName 标识
                List<DatasetFieldDO> fields = datasetFieldMapper.selectList(
                        new LambdaQueryWrapper<DatasetFieldDO>()
                                .eq(DatasetFieldDO::getDatasetId, ds.getId())
                                .orderByAsc(DatasetFieldDO::getOrdinal));
                List<Map<String, Object>> fieldSnapshots = fields.stream().map(f -> {
                    Map<String, Object> fs = new LinkedHashMap<>();
                    fs.put("originName", f.getOriginName());
                    fs.put("alias", f.getAlias());
                    fs.put("fieldType", f.getFieldType());
                    fs.put("role", f.getRole());
                    fs.put("isComputed", f.getIsComputed());
                    fs.put("computedExpr", f.getComputedExpr());
                    fs.put("dateFormat", f.getDateFormat());
                    fs.put("ordinal", f.getOrdinal());
                    fs.put("groupConfig", f.getGroupConfig());
                    return fs;
                }).collect(Collectors.toList());
                dss.put("fields", fieldSnapshots);

                datasetSnapshots.add(dss);
            }
        }

        result.put("charts", chartSnapshots);
        result.put("datasets", datasetSnapshots);
        return result;
    }

}
