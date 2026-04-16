package cn.iocoder.yudao.module.aiquotient.service.dashboard;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.dashboard.vo.AqDashboardWidgetSaveReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.dashboard.AqDashboardWidgetDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.dashboard.AqDashboardMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.dashboard.AqDashboardWidgetMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.*;

/**
 * 智能问数 仪表板 Service 实现类
 */
@Service
@Validated
@Slf4j
public class AqDashboardServiceImpl implements AqDashboardService {

    @Resource
    private AqDashboardMapper dashboardMapper;
    @Resource
    private AqDashboardWidgetMapper widgetMapper;

    @Override
    public Long createDashboard(AqDashboardSaveReqVO createReqVO) {
        AqDashboardDO dashboard = BeanUtils.toBean(createReqVO, AqDashboardDO.class);
        dashboardMapper.insert(dashboard);
        return dashboard.getId();
    }

    @Override
    public void updateDashboard(AqDashboardSaveReqVO updateReqVO) {
        // 校验存在
        validateDashboardExists(updateReqVO.getId());
        // 更新
        AqDashboardDO updateObj = BeanUtils.toBean(updateReqVO, AqDashboardDO.class);
        dashboardMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDashboard(Long id) {
        // 校验存在
        validateDashboardExists(id);
        // 删除仪表板
        dashboardMapper.deleteById(id);
        // 级联删除组件
        widgetMapper.deleteByDashboardId(id);
    }

    @Override
    public AqDashboardDO getDashboard(Long id) {
        return dashboardMapper.selectById(id);
    }

    @Override
    public PageResult<AqDashboardDO> getDashboardPage(AqDashboardPageReqVO pageReqVO) {
        return dashboardMapper.selectPage(pageReqVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveWidgetList(Long dashboardId, List<AqDashboardWidgetSaveReqVO> widgets) {
        // 校验仪表板存在
        validateDashboardExists(dashboardId);
        // 先删除旧组件
        widgetMapper.deleteByDashboardId(dashboardId);
        // 批量插入新组件
        if (widgets != null && !widgets.isEmpty()) {
            for (AqDashboardWidgetSaveReqVO widgetVO : widgets) {
                AqDashboardWidgetDO widgetDO = BeanUtils.toBean(widgetVO, AqDashboardWidgetDO.class);
                widgetDO.setId(null); // 确保新插入
                widgetDO.setDashboardId(dashboardId);
                widgetMapper.insert(widgetDO);
            }
        }
    }

    @Override
    public List<AqDashboardWidgetDO> getWidgetListByDashboardId(Long dashboardId) {
        return widgetMapper.selectListByDashboardId(dashboardId);
    }

    private void validateDashboardExists(Long id) {
        AqDashboardDO dashboard = dashboardMapper.selectById(id);
        if (dashboard == null) {
            throw exception(AQ_DASHBOARD_NOT_EXISTS);
        }
    }

}
