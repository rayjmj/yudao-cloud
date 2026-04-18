package cn.iocoder.yudao.module.databi.engine.alert;

import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertRuleDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetFieldDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetFieldMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dataset.DatasetMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.datasource.DatasourceMapper;
import cn.iocoder.yudao.module.databi.engine.executor.DatabiSqlExecutor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * DataBI 告警检查引擎
 * <p>
 * 根据告警规则配置，构建聚合 SQL 查询当前指标值，
 * 并与阈值比较以判断是否触发告警。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class AlertCheckEngine {

    private final DatasetMapper datasetMapper;
    private final DatasetFieldMapper datasetFieldMapper;
    private final DatasourceMapper datasourceMapper;
    private final DatabiSqlExecutor sqlExecutor;

    public AlertCheckEngine(DatasetMapper datasetMapper,
                            DatasetFieldMapper datasetFieldMapper,
                            DatasourceMapper datasourceMapper,
                            DatabiSqlExecutor sqlExecutor) {
        this.datasetMapper = datasetMapper;
        this.datasetFieldMapper = datasetFieldMapper;
        this.datasourceMapper = datasourceMapper;
        this.sqlExecutor = sqlExecutor;
    }

    /**
     * 检查告警规则
     *
     * @param rule 告警规则
     * @return 检查结果
     */
    public AlertCheckResult check(AlertRuleDO rule) {
        try {
            // 1. 获取数据集和指标字段
            DatasetDO dataset = datasetMapper.selectById(rule.getDatasetId());
            if (dataset == null) {
                log.error("[DataBI] 告警检查失败: 数据集不存在, datasetId={}", rule.getDatasetId());
                return AlertCheckResult.error("数据集不存在");
            }

            DatasetFieldDO metricField = datasetFieldMapper.selectById(rule.getMetricFieldId());
            if (metricField == null) {
                log.error("[DataBI] 告警检查失败: 指标字段不存在, fieldId={}", rule.getMetricFieldId());
                return AlertCheckResult.error("指标字段不存在");
            }

            DatasourceDO datasource = datasourceMapper.selectById(dataset.getDatasourceId());
            if (datasource == null) {
                log.error("[DataBI] 告警检查失败: 数据源不存在, datasourceId={}", dataset.getDatasourceId());
                return AlertCheckResult.error("数据源不存在");
            }

            // 2. 构建聚合查询 SQL
            String aggregation = rule.getAggregation() != null ? rule.getAggregation().toUpperCase() : "SUM";
            String fieldName = metricField.getOriginName();
            String baseSql = dataset.getSqlContent();

            String aggSql = String.format("SELECT %s(`%s`) AS agg_value FROM (%s) AS _alert_src",
                    aggregation, fieldName, baseSql.replaceAll(";$", ""));

            // 3. 执行查询
            List<Map<String, Object>> result = sqlExecutor.execute(datasource, aggSql, 1);
            if (result.isEmpty()) {
                return AlertCheckResult.noData();
            }

            // 4. 获取聚合值
            Object aggObj = result.get(0).get("agg_value");
            BigDecimal currentValue;
            if (aggObj instanceof Number) {
                currentValue = new BigDecimal(aggObj.toString());
            } else if (aggObj != null) {
                try {
                    currentValue = new BigDecimal(aggObj.toString());
                } catch (NumberFormatException e) {
                    log.error("[DataBI] 告警检查: 聚合结果无法转换为数字: {}", aggObj);
                    return AlertCheckResult.error("聚合结果无法转换为数字");
                }
            } else {
                return AlertCheckResult.noData();
            }

            // 5. 与阈值比较
            BigDecimal threshold = rule.getThreshold();
            String conditionOp = rule.getConditionOp();
            boolean triggered = compareValue(currentValue, conditionOp, threshold);

            log.info("[DataBI] 告警检查完成: rule={}, currentValue={}, threshold={}, op={}, triggered={}",
                    rule.getName(), currentValue, threshold, conditionOp, triggered);

            return new AlertCheckResult(triggered, currentValue, threshold, null);

        } catch (Exception e) {
            log.error("[DataBI] 告警检查异常: rule={}, error={}", rule.getName(), e.getMessage(), e);
            return AlertCheckResult.error(e.getMessage());
        }
    }

    /**
     * 比较当前值与阈值
     */
    private boolean compareValue(BigDecimal currentValue, String conditionOp, BigDecimal threshold) {
        if (currentValue == null || threshold == null || conditionOp == null) {
            return false;
        }

        int cmp = currentValue.compareTo(threshold);
        return switch (conditionOp) {
            case "gt" -> cmp > 0;
            case "gte" -> cmp >= 0;
            case "lt" -> cmp < 0;
            case "lte" -> cmp <= 0;
            case "eq" -> cmp == 0;
            case "ne" -> cmp != 0;
            default -> {
                log.warn("[DataBI] 未知的告警条件运算符: {}", conditionOp);
                yield false;
            }
        };
    }

    // ================ 检查结果 ================

    /**
     * 告警检查结果
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertCheckResult {

        /**
         * 是否触发告警
         */
        private boolean triggered;

        /**
         * 当前指标值
         */
        private BigDecimal currentValue;

        /**
         * 阈值
         */
        private BigDecimal threshold;

        /**
         * 错误信息（检查失败时）
         */
        private String errorMessage;

        /**
         * 构建错误结果
         */
        public static AlertCheckResult error(String message) {
            AlertCheckResult result = new AlertCheckResult();
            result.setTriggered(false);
            result.setErrorMessage(message);
            return result;
        }

        /**
         * 构建无数据结果
         */
        public static AlertCheckResult noData() {
            AlertCheckResult result = new AlertCheckResult();
            result.setTriggered(false);
            result.setErrorMessage("聚合查询无数据");
            return result;
        }

        /**
         * 是否检查成功（无错误）
         */
        public boolean isSuccess() {
            return errorMessage == null;
        }
    }

}
