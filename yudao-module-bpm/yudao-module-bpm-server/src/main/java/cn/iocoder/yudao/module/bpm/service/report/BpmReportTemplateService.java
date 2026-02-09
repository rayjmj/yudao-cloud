package cn.iocoder.yudao.module.bpm.service.report;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplatePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplateSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 汇报模板 Service 接口
 */
public interface BpmReportTemplateService {

    /**
     * 创建汇报模板
     */
    Long createTemplate(@Valid BpmReportTemplateSaveReqVO createReqVO);

    /**
     * 更新汇报模板
     */
    void updateTemplate(@Valid BpmReportTemplateSaveReqVO updateReqVO);

    /**
     * 删除汇报模板
     */
    void deleteTemplate(Long id);

    /**
     * 获得汇报模板
     */
    BpmReportTemplateDO getTemplate(Long id);

    /**
     * 获得汇报模板分页
     */
    PageResult<BpmReportTemplateDO> getTemplatePage(BpmReportTemplatePageReqVO pageReqVO);

    /**
     * 获得启用的汇报模板列表（App 用）
     */
    List<BpmReportTemplateDO> getTemplateSimpleList();

}
