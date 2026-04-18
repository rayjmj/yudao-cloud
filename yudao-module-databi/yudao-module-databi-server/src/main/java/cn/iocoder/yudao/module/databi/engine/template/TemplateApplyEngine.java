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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * DataBI 模板应用引擎
 * <p>
 * 根据快照模板创建新的资源（dataset/chart/dashboard/screen），
 * 支持字段名映射重定向。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class TemplateApplyEngine {

    private final DashboardMapper dashboardMapper;
    private final DashboardWidgetMapper dashboardWidgetMapper;
    private final ScreenMapper screenMapper;
    private final ScreenComponentMapper screenComponentMapper;
    private final ChartMapper chartMapper;
    private final DatasetMapper datasetMapper;
    private final DatasetFieldMapper datasetFieldMapper;

    public TemplateApplyEngine(DashboardMapper dashboardMapper,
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
     * 应用模板快照，创建新资源
     *
     * @param snapshot     快照数据（由 {@link TemplateSnapshotBuilder} 导出）
     * @param datasourceId 目标数据源编号
     * @param fieldMapping 字段名映射: 模板中的 originName → 目标数据源的实际字段名；可为空则不做映射
     * @return 新创建的仪表盘或大屏编号
     */
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public Long applyTemplate(Map<String, Object> snapshot, Long datasourceId, Map<String, String> fieldMapping) {
        if (snapshot == null) {
            throw new IllegalArgumentException("快照数据不能为空");
        }

        String type = (String) snapshot.get("type");
        if (type == null) {
            throw new IllegalArgumentException("快照缺少 type 字段");
        }

        // 1. 创建 datasets，建立 oldDatasetId → newDatasetId 映射
        Map<Long, Long> datasetIdMapping = new HashMap<>();
        List<Map<String, Object>> datasetSnapshots = (List<Map<String, Object>>) snapshot.getOrDefault("datasets", Collections.emptyList());
        for (Map<String, Object> dss : datasetSnapshots) {
            Long oldId = toLong(dss.get("id"));
            DatasetDO dataset = DatasetDO.builder()
                    .name((String) dss.get("name"))
                    .type(toInt(dss.get("type")))
                    .datasourceId(datasourceId)
                    .sqlContent((String) dss.get("sqlContent"))
                    .sqlParams((List<Map<String, Object>>) dss.get("sqlParams"))
                    .joinConfig((Map<String, Object>) dss.get("joinConfig"))
                    .status(0) // 正常
                    .build();
            datasetMapper.insert(dataset);
            datasetIdMapping.put(oldId, dataset.getId());

            // 创建字段
            List<Map<String, Object>> fieldSnapshots = (List<Map<String, Object>>) dss.getOrDefault("fields", Collections.emptyList());
            for (Map<String, Object> fs : fieldSnapshots) {
                String originName = (String) fs.get("originName");
                // 应用字段映射
                String mappedName = (fieldMapping != null && fieldMapping.containsKey(originName))
                        ? fieldMapping.get(originName) : originName;

                DatasetFieldDO field = DatasetFieldDO.builder()
                        .datasetId(dataset.getId())
                        .originName(mappedName)
                        .alias((String) fs.get("alias"))
                        .fieldType((String) fs.get("fieldType"))
                        .role((String) fs.get("role"))
                        .isComputed(toBoolean(fs.get("isComputed")))
                        .computedExpr((String) fs.get("computedExpr"))
                        .dateFormat((String) fs.get("dateFormat"))
                        .ordinal(toInt(fs.get("ordinal")))
                        .groupConfig((Map<String, Object>) fs.get("groupConfig"))
                        .build();
                datasetFieldMapper.insert(field);
            }
        }

        // 2. 创建 charts，建立 oldChartId → newChartId 映射
        Map<Long, Long> chartIdMapping = new HashMap<>();
        List<Map<String, Object>> chartSnapshots = (List<Map<String, Object>>) snapshot.getOrDefault("charts", Collections.emptyList());
        for (Map<String, Object> cs : chartSnapshots) {
            Long oldId = toLong(cs.get("id"));
            Long oldDatasetId = toLong(cs.get("datasetId"));
            Long newDatasetId = datasetIdMapping.getOrDefault(oldDatasetId, oldDatasetId);

            ChartDO chart = ChartDO.builder()
                    .name((String) cs.get("name"))
                    .chartType((String) cs.get("chartType"))
                    .datasetId(newDatasetId)
                    .dimensions((List<Map<String, Object>>) cs.get("dimensions"))
                    .metrics((List<Map<String, Object>>) cs.get("metrics"))
                    .filters((List<Map<String, Object>>) cs.get("filters"))
                    .sorts((List<Map<String, Object>>) cs.get("sorts"))
                    .styleConfig((Map<String, Object>) cs.get("styleConfig"))
                    .customOption((Map<String, Object>) cs.get("customOption"))
                    .referenceLines((List<Map<String, Object>>) cs.get("referenceLines"))
                    .conditionalStyles((List<Map<String, Object>>) cs.get("conditionalStyles"))
                    .nullHandling((String) cs.get("nullHandling"))
                    .refreshInterval(toInt(cs.get("refreshInterval")))
                    .drillFields((List<Map<String, Object>>) cs.get("drillFields"))
                    .linkageConfig((Map<String, Object>) cs.get("linkageConfig"))
                    .resultLimit(toInt(cs.get("resultLimit")))
                    .build();
            chartMapper.insert(chart);
            chartIdMapping.put(oldId, chart.getId());
        }

        // 3. 创建 dashboard 或 screen
        if ("dashboard".equals(type)) {
            return applyDashboard(snapshot, chartIdMapping);
        } else if ("screen".equals(type)) {
            return applyScreen(snapshot, chartIdMapping);
        } else {
            throw new IllegalArgumentException("不支持的快照类型: " + type);
        }
    }

    @SuppressWarnings("unchecked")
    private Long applyDashboard(Map<String, Object> snapshot, Map<Long, Long> chartIdMapping) {
        DashboardDO dashboard = DashboardDO.builder()
                .name((String) snapshot.get("name"))
                .status("draft")
                .layoutConfig((Map<String, Object>) snapshot.get("layoutConfig"))
                .globalStyle((Map<String, Object>) snapshot.get("globalStyle"))
                .watermarkEnabled(toBoolean(snapshot.get("watermarkEnabled")))
                .watermarkContent((String) snapshot.get("watermarkContent"))
                .externalParams((List<Map<String, Object>>) snapshot.get("externalParams"))
                .build();
        dashboardMapper.insert(dashboard);

        // 创建 widgets
        List<Map<String, Object>> widgetSnapshots = (List<Map<String, Object>>) snapshot.getOrDefault("widgets", Collections.emptyList());
        for (Map<String, Object> ws : widgetSnapshots) {
            Long oldChartId = toLong(ws.get("chartId"));
            Long newChartId = oldChartId != null ? chartIdMapping.getOrDefault(oldChartId, oldChartId) : null;

            DashboardWidgetDO widget = DashboardWidgetDO.builder()
                    .dashboardId(dashboard.getId())
                    .widgetType((String) ws.get("widgetType"))
                    .chartId(newChartId)
                    .title((String) ws.get("title"))
                    .gridX(toInt(ws.get("gridX")))
                    .gridY(toInt(ws.get("gridY")))
                    .gridW(toInt(ws.get("gridW")))
                    .gridH(toInt(ws.get("gridH")))
                    .config((Map<String, Object>) ws.get("config"))
                    .styleConfig((Map<String, Object>) ws.get("styleConfig"))
                    .ordinal(toInt(ws.get("ordinal")))
                    .build();
            dashboardWidgetMapper.insert(widget);
        }

        log.info("[DataBI] 模板应用完成: 创建仪表盘 id={}, widgets={}", dashboard.getId(), widgetSnapshots.size());
        return dashboard.getId();
    }

    @SuppressWarnings("unchecked")
    private Long applyScreen(Map<String, Object> snapshot, Map<Long, Long> chartIdMapping) {
        ScreenDO screen = ScreenDO.builder()
                .name((String) snapshot.get("name"))
                .canvasWidth(toInt(snapshot.get("canvasWidth")))
                .canvasHeight(toInt(snapshot.get("canvasHeight")))
                .backgroundConfig((Map<String, Object>) snapshot.get("backgroundConfig"))
                .globalStyle((Map<String, Object>) snapshot.get("globalStyle"))
                .status("draft")
                .watermarkEnabled(toBoolean(snapshot.get("watermarkEnabled")))
                .externalParams((List<Map<String, Object>>) snapshot.get("externalParams"))
                .build();
        screenMapper.insert(screen);

        // 创建 components
        List<Map<String, Object>> compSnapshots = (List<Map<String, Object>>) snapshot.getOrDefault("components", Collections.emptyList());
        for (Map<String, Object> cs : compSnapshots) {
            Long oldChartId = toLong(cs.get("chartId"));
            Long newChartId = oldChartId != null ? chartIdMapping.getOrDefault(oldChartId, oldChartId) : null;

            ScreenComponentDO comp = ScreenComponentDO.builder()
                    .screenId(screen.getId())
                    .componentType((String) cs.get("componentType"))
                    .chartId(newChartId)
                    .title((String) cs.get("title"))
                    .posX(toInt(cs.get("posX")))
                    .posY(toInt(cs.get("posY")))
                    .width(toInt(cs.get("width")))
                    .height(toInt(cs.get("height")))
                    .rotation(toInt(cs.get("rotation")))
                    .zIndex(toInt(cs.get("zIndex")))
                    .locked(toBoolean(cs.get("locked")))
                    .hidden(toBoolean(cs.get("hidden")))
                    .config((Map<String, Object>) cs.get("config"))
                    .styleConfig((Map<String, Object>) cs.get("styleConfig"))
                    .animationConfig((Map<String, Object>) cs.get("animationConfig"))
                    .ordinal(toInt(cs.get("ordinal")))
                    .build();
            screenComponentMapper.insert(comp);
        }

        log.info("[DataBI] 模板应用完成: 创建大屏 id={}, components={}", screen.getId(), compSnapshots.size());
        return screen.getId();
    }

    // ===== 类型转换工具 =====

    private Long toLong(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            return ((Number) val).longValue();
        }
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer toInt(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        try {
            return Integer.parseInt(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Boolean toBoolean(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Boolean) {
            return (Boolean) val;
        }
        return Boolean.parseBoolean(val.toString());
    }

}
