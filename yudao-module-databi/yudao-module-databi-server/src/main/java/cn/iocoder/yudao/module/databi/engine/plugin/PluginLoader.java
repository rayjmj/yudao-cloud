package cn.iocoder.yudao.module.databi.engine.plugin;

import cn.iocoder.yudao.module.databi.dal.dataobject.plugin.PluginDO;
import cn.iocoder.yudao.module.databi.dal.mysql.plugin.PluginMapper;
import cn.iocoder.yudao.module.databi.engine.chart.ChartOptionBuilderFactory;
import cn.iocoder.yudao.module.databi.engine.dialect.DatabiDialectFactory;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;
import java.util.ServiceLoader;

/**
 * DataBI 插件加载器
 * <p>
 * 从 databi_plugin 表读取插件配置，通过 URLClassLoader 加载 JAR 包，
 * 使用 Java SPI 机制发现并注册数据源/图表插件。
 * <p>
 * 当前为占位实现，实际的动态类加载需要严格的安全审查（沙箱、权限控制等）。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class PluginLoader {

    private final PluginMapper pluginMapper;
    private final ChartOptionBuilderFactory chartOptionBuilderFactory;

    public PluginLoader(PluginMapper pluginMapper,
                        ChartOptionBuilderFactory chartOptionBuilderFactory) {
        this.pluginMapper = pluginMapper;
        this.chartOptionBuilderFactory = chartOptionBuilderFactory;
    }

    /**
     * 加载所有启用的插件
     * <p>
     * 读取 databi_plugin 表中 enabled=true 的记录，
     * 根据插件类型分别注册到方言工厂或图表构建器工厂。
     * <p>
     * ⚠️ 安全警告: 动态加载外部 JAR 包存在安全风险，
     * 生产环境应增加签名校验、沙箱隔离等安全措施。
     */
    public void loadAll() {
        List<PluginDO> plugins = pluginMapper.selectList(
                new LambdaQueryWrapper<PluginDO>()
                        .eq(PluginDO::getEnabled, true));

        if (plugins.isEmpty()) {
            log.info("[DataBI] 无启用的插件需要加载");
            return;
        }

        log.info("[DataBI] 开始加载插件, 共 {} 个", plugins.size());

        for (PluginDO plugin : plugins) {
            try {
                loadPlugin(plugin);
            } catch (Exception e) {
                log.error("[DataBI] 插件加载失败: name={}, type={}, error={}",
                        plugin.getName(), plugin.getType(), e.getMessage(), e);
            }
        }
    }

    /**
     * 加载单个插件
     */
    private void loadPlugin(PluginDO plugin) throws Exception {
        String jarUrl = plugin.getJarUrl();
        if (jarUrl == null || jarUrl.isBlank()) {
            log.warn("[DataBI] 插件未配置 JAR 地址: name={}", plugin.getName());
            return;
        }

        log.info("[DataBI] 加载插件: name={}, type={}, jar={}", plugin.getName(), plugin.getType(), jarUrl);

        // ⚠️ 占位实现: 实际动态类加载在生产环境需要:
        // 1. JAR 包签名校验
        // 2. 安全管理器 (SecurityManager) 或沙箱隔离
        // 3. 自定义 ClassLoader 限制可访问的类
        // 4. 内存泄漏防护（ClassLoader 卸载）

        // 以下代码展示加载流程，但不实际执行以避免安全风险
        if (isProductionEnvironment()) {
            log.warn("[DataBI] 生产环境暂不支持动态插件加载，请联系管理员: name={}", plugin.getName());
            return;
        }

        URL url = new URL(jarUrl);
        try (URLClassLoader classLoader = new URLClassLoader(new URL[]{url}, getClass().getClassLoader())) {
            String type = plugin.getType();

            if ("datasource".equals(type)) {
                loadDatasourcePlugin(classLoader, plugin);
            } else if ("chart".equals(type)) {
                loadChartPlugin(classLoader, plugin);
            } else {
                log.warn("[DataBI] 未知的插件类型: {}", type);
            }
        }
    }

    /**
     * 加载数据源插件
     */
    private void loadDatasourcePlugin(ClassLoader classLoader, PluginDO plugin) {
        ServiceLoader<DatabiSpi.DatabiDatasourcePlugin> loader =
                ServiceLoader.load(DatabiSpi.DatabiDatasourcePlugin.class, classLoader);

        for (DatabiSpi.DatabiDatasourcePlugin dsPlugin : loader) {
            log.info("[DataBI] 注册数据源插件: type={}, pluginName={}", dsPlugin.type(), plugin.getName());
            // 注意: DatabiDialectFactory 使用静态方法，这里需要扩展为支持动态注册
            // DatabiDialectFactory.registerDialect(dsPlugin.type(), dsPlugin.createDialect());
        }
    }

    /**
     * 加载图表插件
     */
    private void loadChartPlugin(ClassLoader classLoader, PluginDO plugin) {
        ServiceLoader<DatabiSpi.DatabiChartPlugin> loader =
                ServiceLoader.load(DatabiSpi.DatabiChartPlugin.class, classLoader);

        for (DatabiSpi.DatabiChartPlugin chartPlugin : loader) {
            log.info("[DataBI] 注册图表插件: chartType={}, pluginName={}", chartPlugin.chartType(), plugin.getName());
            chartOptionBuilderFactory.register(chartPlugin.createBuilder());
        }
    }

    /**
     * 判断是否为生产环境（占位判断）
     */
    private boolean isProductionEnvironment() {
        // 占位: 始终返回 true 以阻止动态加载
        // 实际实现应根据 spring.profiles.active 判断
        return true;
    }

}
