package cn.iocoder.yudao.module.databi.service.template;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.template.TemplateDO;
import cn.iocoder.yudao.module.databi.dal.mysql.template.TemplateMapper;
import cn.iocoder.yudao.module.databi.engine.template.TemplateApplyEngine;
import cn.iocoder.yudao.module.databi.engine.template.TemplateSnapshotBuilder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 模板 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class TemplateServiceImpl implements TemplateService {

    private final TemplateMapper templateMapper;
    private final TemplateSnapshotBuilder snapshotBuilder;
    private final TemplateApplyEngine applyEngine;
    private final ObjectMapper objectMapper;

    @Override
    public Long createTemplate(TemplateDO template) {
        // 默认值
        if (template.getUseCount() == null) {
            template.setUseCount(0);
        }
        if (template.getIsBuiltin() == null) {
            template.setIsBuiltin(false);
        }
        // 插入
        templateMapper.insert(template);
        return template.getId();
    }

    @Override
    public void updateTemplate(TemplateDO template) {
        // 校验存在
        validateTemplateExists(template.getId());
        // 更新
        templateMapper.updateById(template);
    }

    @Override
    public void deleteTemplate(Long id) {
        // 校验存在
        validateTemplateExists(id);
        // 删除
        templateMapper.deleteById(id);
    }

    @Override
    public TemplateDO getTemplate(Long id) {
        return templateMapper.selectById(id);
    }

    @Override
    public PageResult<TemplateDO> getTemplatePage(PageParam pageParam) {
        return templateMapper.selectPage(pageParam, new LambdaQueryWrapperX<TemplateDO>()
                .orderByDesc(TemplateDO::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long exportFromDashboard(Long dashboardId) {
        try {
            // 通过快照构建器从仪表盘生成快照数据
            Map<String, Object> snapshot = snapshotBuilder.exportDashboardSnapshot(dashboardId);
            String snapshotData = objectMapper.writeValueAsString(snapshot);
            // 创建模板
            TemplateDO template = TemplateDO.builder()
                    .name("仪表盘模板_" + dashboardId)
                    .category("dashboard")
                    .snapshotData(snapshotData)
                    .useCount(0)
                    .isBuiltin(false)
                    .status(1)
                    .build();
            templateMapper.insert(template);
            return template.getId();
        } catch (Exception e) {
            log.error("[exportFromDashboard][仪表盘({}) 导出模板失败]", dashboardId, e);
            throw exception(TEMPLATE_EXPORT_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long exportFromScreen(Long screenId) {
        try {
            // 通过快照构建器从大屏生成快照数据
            Map<String, Object> snapshot = snapshotBuilder.exportScreenSnapshot(screenId);
            String snapshotData = objectMapper.writeValueAsString(snapshot);
            // 创建模板
            TemplateDO template = TemplateDO.builder()
                    .name("大屏模板_" + screenId)
                    .category("screen")
                    .snapshotData(snapshotData)
                    .useCount(0)
                    .isBuiltin(false)
                    .status(1)
                    .build();
            templateMapper.insert(template);
            return template.getId();
        } catch (Exception e) {
            log.error("[exportFromScreen][大屏({}) 导出模板失败]", screenId, e);
            throw exception(TEMPLATE_EXPORT_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long applyTemplate(Long templateId, Long datasourceId, Map<String, String> fieldMapping) {
        TemplateDO template = validateTemplateExists(templateId);
        try {
            // 通过模板应用引擎创建新资源
            @SuppressWarnings("unchecked")
            Map<String, Object> snapshotMap = objectMapper.readValue(template.getSnapshotData(), Map.class);
            Long newResourceId = applyEngine.applyTemplate(snapshotMap, datasourceId, fieldMapping);
            // 增加使用次数
            template.setUseCount(template.getUseCount() + 1);
            templateMapper.updateById(template);
            return newResourceId;
        } catch (Exception e) {
            log.error("[applyTemplate][模板({}) 应用失败]", templateId, e);
            if (e instanceof cn.iocoder.yudao.framework.common.exception.ServiceException) {
                throw (cn.iocoder.yudao.framework.common.exception.ServiceException) e;
            }
            throw exception(TEMPLATE_APPLY_FAILED);
        }
    }

    // ========== 校验方法 ==========

    private TemplateDO validateTemplateExists(Long id) {
        TemplateDO template = templateMapper.selectById(id);
        if (template == null) {
            throw exception(TEMPLATE_NOT_EXISTS);
        }
        return template;
    }

}
