package cn.iocoder.yudao.module.aiquotient.engine.connector;

import cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource.AqDatasourceDO;
import cn.iocoder.yudao.module.aiquotient.engine.parser.AqSqlValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * SQL 执行器
 * 通过 JDBC 动态执行 SQL 查询，结果转为结构化数据
 */
@Component
@Slf4j
public class AqSqlExecutor {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final int DEFAULT_QUERY_TIMEOUT = 30; // 秒

    @Resource
    private AqJdbcConnector jdbcConnector;
    @Resource
    private AqSqlValidator sqlValidator;

    /**
     * 执行 SQL 查询
     *
     * @param datasource 数据源
     * @param sql        SQL 语句（已校验安全）
     * @param limit      最大行数
     * @return 查询结果
     */
    public SqlExecutionResult execute(AqDatasourceDO datasource, String sql, int limit) {
        long startTime = System.currentTimeMillis();

        // 安全校验
        sqlValidator.validateReadOnly(sql);

        // 确保 LIMIT
        String safeSql = sqlValidator.ensureLimit(sql, limit, datasource.getType());

        Connection conn = null;
        try {
            conn = jdbcConnector.getConnection(datasource);
            try (PreparedStatement stmt = conn.prepareStatement(safeSql)) {
                stmt.setQueryTimeout(DEFAULT_QUERY_TIMEOUT);

                try (ResultSet rs = stmt.executeQuery()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    // 提取列信息
                    List<ColumnMeta> columns = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        columns.add(new ColumnMeta(
                                metaData.getColumnLabel(i),
                                metaData.getColumnTypeName(i)
                        ));
                    }

                    // 提取数据行
                    List<Map<String, Object>> rows = new ArrayList<>();
                    int rowCount = 0;
                    while (rs.next() && rowCount < limit) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columnCount; i++) {
                            String colName = metaData.getColumnLabel(i);
                            Object value = convertValue(rs, i, metaData.getColumnType(i));
                            row.put(colName, value);
                        }
                        rows.add(row);
                        rowCount++;
                    }

                    long durationMs = System.currentTimeMillis() - startTime;
                    log.info("[execute] SQL 执行成功: rows={}, columns={}, duration={}ms",
                            rows.size(), columnCount, durationMs);

                    SqlExecutionResult result = new SqlExecutionResult();
                    result.setSuccess(true);
                    result.setColumns(columns);
                    result.setRows(rows);
                    result.setRowCount(rows.size());
                    result.setDurationMs(durationMs);
                    result.setDataJson(OBJECT_MAPPER.writeValueAsString(rows));
                    return result;
                }
            }
        } catch (Exception e) {
            long durationMs = System.currentTimeMillis() - startTime;
            log.error("[execute] SQL 执行失败: sql={}, error={}", safeSql, e.getMessage());

            SqlExecutionResult result = new SqlExecutionResult();
            result.setSuccess(false);
            result.setErrorMsg(e.getMessage());
            result.setDurationMs(durationMs);
            return result;
        } finally {
            jdbcConnector.releaseConnection(conn);
        }
    }

    /**
     * 类型转换：JDBC 类型 → Java 类型
     */
    private Object convertValue(ResultSet rs, int columnIndex, int sqlType) throws SQLException {
        Object value = rs.getObject(columnIndex);
        if (value == null) {
            return null;
        }

        return switch (sqlType) {
            case Types.DATE -> {
                java.sql.Date date = rs.getDate(columnIndex);
                yield date != null ? date.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : null;
            }
            case Types.TIMESTAMP, Types.TIMESTAMP_WITH_TIMEZONE -> {
                Timestamp ts = rs.getTimestamp(columnIndex);
                yield ts != null ? ts.toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null;
            }
            case Types.DECIMAL, Types.NUMERIC -> {
                BigDecimal bd = rs.getBigDecimal(columnIndex);
                yield bd != null ? bd.stripTrailingZeros().toPlainString() : null;
            }
            case Types.FLOAT, Types.DOUBLE, Types.REAL -> rs.getDouble(columnIndex);
            case Types.BIGINT -> rs.getLong(columnIndex);
            case Types.INTEGER, Types.SMALLINT, Types.TINYINT -> rs.getInt(columnIndex);
            case Types.BOOLEAN, Types.BIT -> rs.getBoolean(columnIndex);
            case Types.CLOB -> {
                Clob clob = rs.getClob(columnIndex);
                yield clob != null ? clob.getSubString(1, (int) Math.min(clob.length(), 1000)) : null;
            }
            case Types.BLOB, Types.BINARY, Types.VARBINARY, Types.LONGVARBINARY -> "[BINARY]";
            default -> value.toString();
        };
    }

    // ========== 结果类 ==========

    @Data
    public static class SqlExecutionResult {
        private boolean success;
        private List<ColumnMeta> columns;
        private List<Map<String, Object>> rows;
        private int rowCount;
        private long durationMs;
        private String dataJson;
        private String errorMsg;
    }

    @Data
    public static class ColumnMeta {
        private final String name;
        private final String type;
    }

}
