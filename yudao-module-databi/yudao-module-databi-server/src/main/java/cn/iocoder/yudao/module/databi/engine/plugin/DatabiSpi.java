package cn.iocoder.yudao.module.databi.engine.plugin;

import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilder;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialect;

/**
 * DataBI SPI 插件接口定义
 * <p>
 * 提供数据源插件和图表插件的扩展点，允许第三方通过 SPI 机制注册自定义实现。
 *
 * @author DataBI
 */
public final class DatabiSpi {

    private DatabiSpi() {
        // 工具类，不允许实例化
    }

    /**
     * 数据源插件 SPI 接口
     * <p>
     * 实现此接口以支持新的数据库类型。
     * 通过 {@link PluginLoader} 动态加载后，会自动注册到 DatabiDialectFactory。
     */
    public interface DatabiDatasourcePlugin {

        /**
         * 数据源类型标识（需唯一，如 "hive", "presto", "mongodb"）
         *
         * @return 类型标识
         */
        String type();

        /**
         * 创建对应的数据库方言实例
         *
         * @return 方言实例
         */
        DatabiDialect createDialect();

        /**
         * 测试连接的 SQL
         *
         * @return SQL 语句
         */
        String testConnectionSql();
    }

    /**
     * 图表插件 SPI 接口
     * <p>
     * 实现此接口以支持新的图表类型。
     * 通过 {@link PluginLoader} 动态加载后，会自动注册到 ChartOptionBuilderFactory。
     */
    public interface DatabiChartPlugin {

        /**
         * 图表类型标识（需唯一，如 "3d_bar", "network_graph"）
         *
         * @return 类型标识
         */
        String chartType();

        /**
         * 创建对应的图表 Option 构建器
         *
         * @return 构建器实例
         */
        ChartOptionBuilder createBuilder();
    }

}
