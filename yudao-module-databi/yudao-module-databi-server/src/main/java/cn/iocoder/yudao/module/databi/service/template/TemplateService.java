package cn.iocoder.yudao.module.databi.service.template;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.template.TemplateDO;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * DataBI 模板 Service 接口
 *
 * @author DataBI
 */
public interface TemplateService {

    /**
     * 创建模板
     *
     * @param template 模板信息
     * @return 编号
     */
    Long createTemplate(@Valid TemplateDO template);

    /**
     * 更新模板
     *
     * @param template 更新信息
     */
    void updateTemplate(@Valid TemplateDO template);

    /**
     * 删除模板
     *
     * @param id 编号
     */
    void deleteTemplate(Long id);

    /**
     * 获得模板
     *
     * @param id 编号
     * @return 模板
     */
    TemplateDO getTemplate(Long id);

    /**
     * 获得模板分页
     *
     * @param pageParam 分页参数
     * @return 模板分页
     */
    PageResult<TemplateDO> getTemplatePage(PageParam pageParam);

    /**
     * 从仪表盘导出为模板
     *
     * @param dashboardId 仪表盘编号
     * @return 模板编号
     */
    Long exportFromDashboard(Long dashboardId);

    /**
     * 从数据大屏导出为模板
     *
     * @param screenId 大屏编号
     * @return 模板编号
     */
    Long exportFromScreen(Long screenId);

    /**
     * 应用模板，创建新的仪表盘/大屏
     *
     * @param templateId 模板编号
     * @param datasourceId 新数据源编号
     * @param fieldMapping 字段映射（旧字段名 → 新字段名）
     * @return 新资源编号
     */
    Long applyTemplate(Long templateId, Long datasourceId, Map<String, String> fieldMapping);

}
