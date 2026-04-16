package cn.iocoder.yudao.module.aiquotient.service.dashboard;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardWidgetSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardWidgetDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 智能问数 仪表板 Service 接口
 */
public interface AqDashboardService {

    /**
     * 创建仪表板
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDashboard(@Valid AqDashboardSaveReqVO createReqVO);

    /**
     * 更新仪表板
     *
     * @param updateReqVO 更新信息
     */
    void updateDashboard(@Valid AqDashboardSaveReqVO updateReqVO);

    /**
     * 删除仪表板
     *
     * @param id 编号
     */
    void deleteDashboard(Long id);

    /**
     * 获得仪表板
     *
     * @param id 编号
     * @return 仪表板
     */
    AqDashboardDO getDashboard(Long id);

    /**
     * 获得仪表板分页
     *
     * @param pageReqVO 分页查询
     * @return 仪表板分页
     */
    PageResult<AqDashboardDO> getDashboardPage(AqDashboardPageReqVO pageReqVO);

    /**
     * 批量保存仪表板组件
     *
     * @param dashboardId 仪表板编号
     * @param widgets     组件列表
     */
    void saveWidgetList(Long dashboardId, @Valid List<AqDashboardWidgetSaveReqVO> widgets);

    /**
     * 获得仪表板的组件列表
     *
     * @param dashboardId 仪表板编号
     * @return 组件列表
     */
    List<AqDashboardWidgetDO> getWidgetListByDashboardId(Long dashboardId);

}
