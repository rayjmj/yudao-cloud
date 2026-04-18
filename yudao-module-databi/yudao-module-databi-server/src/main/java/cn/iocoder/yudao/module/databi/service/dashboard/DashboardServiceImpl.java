package cn.iocoder.yudao.module.databi.service.dashboard;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardWidgetDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.mobile.MobileLayoutDO;
import cn.iocoder.yudao.module.databi.dal.mysql.dashboard.DashboardMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.dashboard.DashboardWidgetMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.mobile.MobileLayoutMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 仪表盘 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;
    private final DashboardWidgetMapper dashboardWidgetMapper;
    private final MobileLayoutMapper mobileLayoutMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Long createDashboard(DashboardDO dashboard) {
        // 校验名称唯一
        validateDashboardNameUnique(null, dashboard.getName());
        // 默认状态为草稿
        if (dashboard.getStatus() == null) {
            dashboard.setStatus("draft");
        }
        // 插入
        dashboardMapper.insert(dashboard);
        return dashboard.getId();
    }

    @Override
    public void updateDashboard(DashboardDO dashboard) {
        // 校验存在
        validateDashboardExists(dashboard.getId());
        // 校验名称唯一
        validateDashboardNameUnique(dashboard.getId(), dashboard.getName());
        // 更新
        dashboardMapper.updateById(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDashboard(Long id) {
        // 校验存在
        validateDashboardExists(id);
        // 删除关联组件
        dashboardWidgetMapper.delete(new LambdaQueryWrapper<DashboardWidgetDO>()
                .eq(DashboardWidgetDO::getDashboardId, id));
        // 删除仪表盘
        dashboardMapper.deleteById(id);
    }

    @Override
    public DashboardDO getDashboard(Long id) {
        return dashboardMapper.selectById(id);
    }

    @Override
    public PageResult<DashboardDO> getDashboardPage(PageParam pageParam) {
        return dashboardMapper.selectPage(pageParam, new LambdaQueryWrapperX<DashboardDO>()
                .orderByDesc(DashboardDO::getId));
    }

    @Override
    public Map<String, Object> getDetail(Long id) {
        DashboardDO dashboard = validateDashboardExists(id);
        List<DashboardWidgetDO> widgets = getWidgets(id);
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("dashboard", dashboard);
        detail.put("widgets", widgets);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id, boolean publish) {
        DashboardDO dashboard = validateDashboardExists(id);
        if (publish) {
            // 发布：将 layoutConfig 序列化为 publishedSnapshot
            try {
                String snapshot = objectMapper.writeValueAsString(dashboard.getLayoutConfig());
                dashboard.setPublishedSnapshot(snapshot);
                dashboard.setStatus("published");
            } catch (JsonProcessingException e) {
                log.error("[publish][仪表盘({}) 序列化快照失败]", id, e);
                throw exception(DASHBOARD_NOT_PUBLISHED);
            }
        } else {
            // 取消发布
            dashboard.setPublishedSnapshot(null);
            dashboard.setStatus("draft");
        }
        dashboardMapper.updateById(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revert(Long id) {
        DashboardDO dashboard = validateDashboardExists(id);
        // 校验有已发布快照
        if (dashboard.getPublishedSnapshot() == null) {
            throw exception(DASHBOARD_REVERT_NO_SNAPSHOT);
        }
        // 将 publishedSnapshot 解析回 layoutConfig
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> layoutConfig = objectMapper.readValue(dashboard.getPublishedSnapshot(), Map.class);
            dashboard.setLayoutConfig(layoutConfig);
            dashboardMapper.updateById(dashboard);
        } catch (JsonProcessingException e) {
            log.error("[revert][仪表盘({}) 反序列化快照失败]", id, e);
            throw exception(DASHBOARD_REVERT_NO_SNAPSHOT);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveWidgetsBatch(Long dashboardId, List<DashboardWidgetDO> widgets) {
        validateDashboardExists(dashboardId);
        // 删除旧组件
        dashboardWidgetMapper.delete(new LambdaQueryWrapper<DashboardWidgetDO>()
                .eq(DashboardWidgetDO::getDashboardId, dashboardId));
        // 批量插入新组件
        if (widgets != null && !widgets.isEmpty()) {
            int ordinal = 0;
            for (DashboardWidgetDO widget : widgets) {
                widget.setDashboardId(dashboardId);
                widget.setOrdinal(ordinal++);
                dashboardWidgetMapper.insert(widget);
            }
        }
    }

    @Override
    public List<DashboardWidgetDO> getWidgets(Long dashboardId) {
        return dashboardWidgetMapper.selectList(new LambdaQueryWrapper<DashboardWidgetDO>()
                .eq(DashboardWidgetDO::getDashboardId, dashboardId)
                .orderByAsc(DashboardWidgetDO::getOrdinal));
    }

    @Override
    public MobileLayoutDO getMobileLayout(Long dashboardId) {
        return mobileLayoutMapper.selectOne(new LambdaQueryWrapper<MobileLayoutDO>()
                .eq(MobileLayoutDO::getDashboardId, dashboardId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveMobileLayout(MobileLayoutDO layout) {
        MobileLayoutDO existing = getMobileLayout(layout.getDashboardId());
        if (existing != null) {
            layout.setId(existing.getId());
            mobileLayoutMapper.updateById(layout);
        } else {
            mobileLayoutMapper.insert(layout);
        }
    }

    // ========== 校验方法 ==========

    private DashboardDO validateDashboardExists(Long id) {
        DashboardDO dashboard = dashboardMapper.selectById(id);
        if (dashboard == null) {
            throw exception(DASHBOARD_NOT_EXISTS);
        }
        return dashboard;
    }

    private void validateDashboardNameUnique(Long id, String name) {
        DashboardDO existing = dashboardMapper.selectOne(new LambdaQueryWrapper<DashboardDO>()
                .eq(DashboardDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(DASHBOARD_NAME_DUPLICATE);
        }
    }

}
