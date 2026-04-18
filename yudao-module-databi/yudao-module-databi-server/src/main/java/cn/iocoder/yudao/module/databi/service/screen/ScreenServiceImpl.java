package cn.iocoder.yudao.module.databi.service.screen;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenComponentDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenDO;
import cn.iocoder.yudao.module.databi.dal.mysql.screen.ScreenComponentMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.screen.ScreenMapper;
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
 * DataBI 数据大屏 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class ScreenServiceImpl implements ScreenService {

    private final ScreenMapper screenMapper;
    private final ScreenComponentMapper screenComponentMapper;
    private final ObjectMapper objectMapper;

    @Override
    public Long createScreen(ScreenDO screen) {
        // 校验名称唯一
        validateScreenNameUnique(null, screen.getName());
        // 默认状态为草稿
        if (screen.getStatus() == null) {
            screen.setStatus("draft");
        }
        // 插入
        screenMapper.insert(screen);
        return screen.getId();
    }

    @Override
    public void updateScreen(ScreenDO screen) {
        // 校验存在
        validateScreenExists(screen.getId());
        // 校验名称唯一
        validateScreenNameUnique(screen.getId(), screen.getName());
        // 更新
        screenMapper.updateById(screen);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteScreen(Long id) {
        // 校验存在
        validateScreenExists(id);
        // 删除关联组件
        screenComponentMapper.delete(new LambdaQueryWrapper<ScreenComponentDO>()
                .eq(ScreenComponentDO::getScreenId, id));
        // 删除大屏
        screenMapper.deleteById(id);
    }

    @Override
    public ScreenDO getScreen(Long id) {
        return screenMapper.selectById(id);
    }

    @Override
    public PageResult<ScreenDO> getScreenPage(PageParam pageParam) {
        return screenMapper.selectPage(pageParam, new LambdaQueryWrapperX<ScreenDO>()
                .orderByDesc(ScreenDO::getId));
    }

    @Override
    public Map<String, Object> getDetail(Long id) {
        ScreenDO screen = validateScreenExists(id);
        List<ScreenComponentDO> components = getComponents(id);
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("screen", screen);
        detail.put("components", components);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id, boolean publish) {
        ScreenDO screen = validateScreenExists(id);
        if (publish) {
            // 发布：将当前组件配置序列化为 publishedSnapshot
            try {
                List<ScreenComponentDO> components = getComponents(id);
                Map<String, Object> snapshotData = new LinkedHashMap<>();
                snapshotData.put("backgroundConfig", screen.getBackgroundConfig());
                snapshotData.put("globalStyle", screen.getGlobalStyle());
                snapshotData.put("canvasWidth", screen.getCanvasWidth());
                snapshotData.put("canvasHeight", screen.getCanvasHeight());
                snapshotData.put("components", components);
                String snapshot = objectMapper.writeValueAsString(snapshotData);
                screen.setPublishedSnapshot(snapshot);
                screen.setStatus("published");
            } catch (JsonProcessingException e) {
                log.error("[publish][大屏({}) 序列化快照失败]", id, e);
                throw exception(SCREEN_NOT_PUBLISHED);
            }
        } else {
            // 取消发布
            screen.setPublishedSnapshot(null);
            screen.setStatus("draft");
        }
        screenMapper.updateById(screen);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revert(Long id) {
        ScreenDO screen = validateScreenExists(id);
        // 校验有已发布快照
        if (screen.getPublishedSnapshot() == null) {
            throw exception(SCREEN_REVERT_NO_SNAPSHOT);
        }
        // 将 publishedSnapshot 解析回配置
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> snapshot = objectMapper.readValue(screen.getPublishedSnapshot(), Map.class);
            // 还原大屏属性
            if (snapshot.containsKey("canvasWidth")) {
                screen.setCanvasWidth((Integer) snapshot.get("canvasWidth"));
            }
            if (snapshot.containsKey("canvasHeight")) {
                screen.setCanvasHeight((Integer) snapshot.get("canvasHeight"));
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> bgConfig = (Map<String, Object>) snapshot.get("backgroundConfig");
            screen.setBackgroundConfig(bgConfig);
            @SuppressWarnings("unchecked")
            Map<String, Object> globalStyle = (Map<String, Object>) snapshot.get("globalStyle");
            screen.setGlobalStyle(globalStyle);
            screenMapper.updateById(screen);
            // TODO 还原组件列表（从快照中 components 重建 ScreenComponentDO）
        } catch (JsonProcessingException e) {
            log.error("[revert][大屏({}) 反序列化快照失败]", id, e);
            throw exception(SCREEN_REVERT_NO_SNAPSHOT);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveComponentsBatch(Long screenId, List<ScreenComponentDO> components) {
        validateScreenExists(screenId);
        // 删除旧组件
        screenComponentMapper.delete(new LambdaQueryWrapper<ScreenComponentDO>()
                .eq(ScreenComponentDO::getScreenId, screenId));
        // 批量插入新组件
        if (components != null && !components.isEmpty()) {
            int ordinal = 0;
            for (ScreenComponentDO component : components) {
                component.setScreenId(screenId);
                component.setOrdinal(ordinal++);
                screenComponentMapper.insert(component);
            }
        }
    }

    @Override
    public List<ScreenComponentDO> getComponents(Long screenId) {
        return screenComponentMapper.selectList(new LambdaQueryWrapper<ScreenComponentDO>()
                .eq(ScreenComponentDO::getScreenId, screenId)
                .orderByAsc(ScreenComponentDO::getOrdinal));
    }

    // ========== 校验方法 ==========

    private ScreenDO validateScreenExists(Long id) {
        ScreenDO screen = screenMapper.selectById(id);
        if (screen == null) {
            throw exception(SCREEN_NOT_EXISTS);
        }
        return screen;
    }

    private void validateScreenNameUnique(Long id, String name) {
        ScreenDO existing = screenMapper.selectOne(new LambdaQueryWrapper<ScreenDO>()
                .eq(ScreenDO::getName, name));
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(SCREEN_NAME_DUPLICATE);
        }
    }

}
