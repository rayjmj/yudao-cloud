package cn.iocoder.yudao.module.databi.service.chart;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.chart.ChartDO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * DataBI 图表 Service 接口
 *
 * @author DataBI
 */
public interface ChartService {

    /**
     * 创建图表
     *
     * @param chart 图表信息
     * @return 编号
     */
    Long createChart(@Valid ChartDO chart);

    /**
     * 更新图表
     *
     * @param chart 更新信息
     */
    void updateChart(@Valid ChartDO chart);

    /**
     * 删除图表
     *
     * @param id 编号
     */
    void deleteChart(Long id);

    /**
     * 获得图表
     *
     * @param id 编号
     * @return 图表
     */
    ChartDO getChart(Long id);

    /**
     * 获得图表分页
     *
     * @param pageParam 分页参数
     * @return 图表分页
     */
    PageResult<ChartDO> getChartPage(PageParam pageParam);

    /**
     * 查询图表数据（返回 ECharts option）
     *
     * @param chartId 图表编号
     * @param runtimeFilters 运行时过滤条件
     * @return ECharts option 数据
     */
    Map<String, Object> queryData(Long chartId, Map<String, Object> runtimeFilters);

    /**
     * 预览图表数据（设计时使用，不需要已保存的图表）
     *
     * @param chart 图表配置
     * @param runtimeFilters 运行时过滤条件
     * @return ECharts option 数据
     */
    Map<String, Object> previewData(ChartDO chart, Map<String, Object> runtimeFilters);

    /**
     * 获得所有支持的图表类型
     *
     * @return 图表类型列表
     */
    List<String> getChartTypes();

}
