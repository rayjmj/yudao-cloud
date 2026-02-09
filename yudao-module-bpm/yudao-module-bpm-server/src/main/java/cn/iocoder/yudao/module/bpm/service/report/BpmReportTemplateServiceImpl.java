package cn.iocoder.yudao.module.bpm.service.report;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplatePageReqVO;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportTemplateSaveReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportTemplateDO;
import cn.iocoder.yudao.module.bpm.dal.mysql.report.BpmReportTemplateMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.bpm.enums.ErrorCodeConstants.REPORT_TEMPLATE_NOT_EXISTS;

/**
 * 汇报模板 Service 实现类
 */
@Service
@Validated
public class BpmReportTemplateServiceImpl implements BpmReportTemplateService {

    /** 状态：启用 */
    private static final int STATUS_ENABLE = 0;

    @Resource
    private BpmReportTemplateMapper reportTemplateMapper;

    @Override
    public Long createTemplate(BpmReportTemplateSaveReqVO createReqVO) {
        BpmReportTemplateDO template = BeanUtils.toBean(createReqVO, BpmReportTemplateDO.class);
        reportTemplateMapper.insert(template);
        return template.getId();
    }

    @Override
    public void updateTemplate(BpmReportTemplateSaveReqVO updateReqVO) {
        // 校验存在
        validateTemplateExists(updateReqVO.getId());
        // 更新
        BpmReportTemplateDO updateObj = BeanUtils.toBean(updateReqVO, BpmReportTemplateDO.class);
        reportTemplateMapper.updateById(updateObj);
    }

    @Override
    public void deleteTemplate(Long id) {
        // 校验存在
        validateTemplateExists(id);
        // 删除
        reportTemplateMapper.deleteById(id);
    }

    private BpmReportTemplateDO validateTemplateExists(Long id) {
        BpmReportTemplateDO template = reportTemplateMapper.selectById(id);
        if (template == null) {
            throw exception(REPORT_TEMPLATE_NOT_EXISTS);
        }
        return template;
    }

    @Override
    public BpmReportTemplateDO getTemplate(Long id) {
        return reportTemplateMapper.selectById(id);
    }

    @Override
    public PageResult<BpmReportTemplateDO> getTemplatePage(BpmReportTemplatePageReqVO pageReqVO) {
        return reportTemplateMapper.selectPage(pageReqVO);
    }

    @Override
    public List<BpmReportTemplateDO> getTemplateSimpleList() {
        return reportTemplateMapper.selectListByStatus(STATUS_ENABLE);
    }

}
