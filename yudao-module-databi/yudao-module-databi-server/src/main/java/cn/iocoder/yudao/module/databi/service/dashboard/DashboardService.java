package cn.iocoder.yudao.module.databi.service.dashboard;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardWidgetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.mobile.MobileLayoutDO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * DataBI 仪表盘 Service 接口
 *
 * @author DataBI
 */
public interface DashboardService {

    /**
     * 创建仪表盘
     *
     * @param dashboard 仪表盘信息
     * @return 编号
     */
    Long createDashboard(@Valid DashboardDO dashboard);

    /**
     * 更新仪表盘
     *
     * @param dashboard 更新信息
     */
    void updateDashboard(@Valid DashboardDO dashboard);

    /**
     * 删除仪表盘
     *
     * @param id 编号
     */
    void deleteDashboard(Long id);

    /**
     * 获得仪表盘
     *
     * @param id 编号
     * @return 仪表盘
     */
    DashboardDO getDashboard(Long id);

    /**
     * 获得仪表盘分页
     *
     * @param pageParam 分页参数
     * @return 仪表盘分页
     */
    PageResult<DashboardDO> getDashboardPage(PageParam pageParam);

    /**
     * 获得仪表盘详情（包含组件列表）
     *
     * @param id 编号
     * @return 仪表盘详情，key 为 dashboard 和 widgets
     */
    Map<String, Object> getDetail(Long id);

    /**
     * 发布/取消发布仪表盘
     *
     * @param id 仪表盘编号
     * @param publish true=发布，false=取消发布
     */
    void publish(Long id, boolean publish);

    /**
     * 回滚仪表盘到已发布快照
     *
     * @param id 仪表盘编号
     */
    void revert(Long id);

    /**
     * 批量保存仪表盘组件
     *
     * @param dashboardId 仪表盘编号
     * @param widgets 组件列表
     */
    void saveWidgetsBatch(Long dashboardId, List<DashboardWidgetDO> widgets);

    /**
     * 获得仪表盘组件列表
     *
     * @param dashboardId 仪表盘编号
     * @return 组件列表
     */
    List<DashboardWidgetDO> getWidgets(Long dashboardId);

    /**
     * 获得移动端布局
     *
     * @param dashboardId 仪表盘编号
     * @return 移动端布局
     */
    MobileLayoutDO getMobileLayout(Long dashboardId);

    /**
     * 保存移动端布局
     *
     * @param layout 移动端布局
     */
    void saveMobileLayout(MobileLayoutDO layout);

}
