package cn.iocoder.yudao.module.databi.service.chart;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.mysql.chart.ChartMapper;
import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;
import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilderFactory;
import cn.iocoder.yudao.module.databi.engine.connector.DatabiConnectorManager;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;
import cn.iocoder.yudao.module.databi.engine.executor.DatabiSqlExecutor;
import cn.iocoder.yudao.module.databi.engine.query.QueryBuilder;
import cn.iocoder.yudao.module.databi.enums.ChartTypeEnum;
import cn.iocoder.yudao.module.databi.service.dataset.DatasetService;
import cn.iocoder.yudao.module.databi.service.datasource.DatasourceService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 图表 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class ChartServiceImpl implements ChartService {

    private final ChartMapper chartMapper;
    private final DatasetService datasetService;
    private final DatasourceService datasourceService;
    private final DatabiConnectorManager connectorManager;
    private final QueryBuilder queryBuilder;
    private final ChartOptionBuilderFactory chartOptionBuilderFactory;
    private final DatabiSqlExecutor sqlExecutor;

    @Override
    public Long createChart(ChartDO chart) {
        // 校验名称唯一
        validateChartNameUnique(null, chart.getName());
        // 校验数据集存在
        if (chart.getDatasetId() != null) {
            DatasetDO dataset = datasetService.getDataset(chart.getDatasetId());
            if (dataset == null) {
                throw exception(DATASET_NOT_EXISTS);
            }
        }
        // 插入
        chartMapper.insert(chart);
        return chart.getId();
    }

    @Override
    public void updateChart(ChartDO chart) {
        // 校验存在
        validateChartExists(chart.getId());
        // 校验名称唯一
        validateChartNameUnique(chart.getId(), chart.getName());
        // 更新
        chartMapper.updateById(chart);
    }

    @Override
    public void deleteChart(Long id) {
        // 校验存在
        validateChartExists(id);
        // TODO 校验是否被仪表盘/大屏组件引用（需查 DashboardWidgetDO、ScreenComponentDO）
        // 删除
        chartMapper.deleteById(id);
    }

    @Override
    public ChartDO getChart(Long id) {
        return chartMapper.selectById(id);
    }

    @Override
    public PageResult<ChartDO> getChartPage(PageParam pageParam) {
        return chartMapper.selectPage(pageParam, new LambdaQueryWrapperX<ChartDO>()
                .orderByDesc(ChartDO::getId));
    }

    @Override
    public Map<String, Object> queryData(Long chartId, Map<String, Object> runtimeFilters) {
        ChartDO chart = validateChartExists(chartId);
        return doQueryData(chart, runtimeFilters);
    }

    @Override
    public Map<String, Object> previewData(ChartDO chart, Map<String, Object> runtimeFilters) {
        return doQueryData(chart, runtimeFilters);
    }

    @Override
    public List<String> getChartTypes() {
        return Arrays.stream(ChartTypeEnum.values())
                .map(ChartTypeEnum::getType)
                .collect(Collectors.toList());
    }

    // ========== 内部方法 ==========

    /**
     * 执行图表数据查询的核心逻辑
     */
    private Map<String, Object> doQueryData(ChartDO chart, Map<String, Object> runtimeFilters) {
        try {
            // 获取数据集
            DatasetDO dataset = datasetService.getDataset(chart.getDatasetId());
            if (dataset == null) {
                throw exception(DATASET_NOT_EXISTS);
            }

            // 获取数据源
            DatasourceDO datasource = datasourceService.getDatasource(dataset.getDatasourceId());
            if (datasource == null) {
                throw exception(DATASOURCE_NOT_EXISTS);
            }

            // 通过 QueryBuilder 构建 SQL
            DatabiDialect dialect = connectorManager.getDialect(datasource);
            String sql = queryBuilder.buildSql(dataset, chart, runtimeFilters, dialect);

            // 执行查询
            int limit = chart.getResultLimit() != null ? chart.getResultLimit() : 10000;
            List<Map<String, Object>> rows = sqlExecutor.execute(datasource, sql, limit);

            // 通过 ChartOptionBuilderFactory 构建 ECharts option
            ChartOptionBuilder optionBuilder = chartOptionBuilderFactory.getBuilder(chart.getChartType());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> dimensions = chart.getDimensions() != null ? chart.getDimensions() : Collections.emptyList();
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> metrics = chart.getMetrics() != null ? chart.getMetrics() : Collections.emptyList();
            @SuppressWarnings("unchecked")
            Map<String, Object> styleConfig = chart.getStyleConfig() != null ? chart.getStyleConfig() : Collections.emptyMap();
            @SuppressWarnings("unchecked")
            Map<String, Object> customOption = chart.getCustomOption() != null ? chart.getCustomOption() : Collections.emptyMap();
            Map<String, Object> option = optionBuilder.buildOption(rows, dimensions, metrics, styleConfig, customOption);

            // 组装结果
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("option", option);
            result.put("rows", rows);
            result.put("total", rows.size());
            return result;
        } catch (Exception e) {
            log.error("[doQueryData][图表({}) 查询数据失败]", chart.getId(), e);
            if (e instanceof cn.iocoder.yudao.framework.common.exception.ServiceException) {
                throw e;
            }
            throw exception(CHART_QUERY_FAILED);
        }
    }

    private ChartDO validateChartExists(Long id) {
        ChartDO chart = chartMapper.selectById(id);
        if (chart == null) {
            throw exception(CHART_NOT_EXISTS);
        }
        return chart;
    }

    private void validateChartNameUnique(Long id, String name) {
        ChartDO existing = chartMapper.selectOne(new LambdaQueryWrapper<ChartDO>()
                .eq(ChartDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(CHART_NAME_DUPLICATE);
        }
    }

}
