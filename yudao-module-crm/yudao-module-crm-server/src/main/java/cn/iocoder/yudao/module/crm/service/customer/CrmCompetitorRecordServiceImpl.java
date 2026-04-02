package cn.iocoder.yudao.module.crm.service.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCompetitorRecordDO;
import cn.iocoder.yudao.module.crm.dal.mysql.customer.CrmCompetitorRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.COMPETITOR_RECORD_NOT_EXISTS;

/**
 * CRM 竞品动态 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class CrmCompetitorRecordServiceImpl implements CrmCompetitorRecordService {

    @Resource
    private CrmCompetitorRecordMapper competitorRecordMapper;

    @Override
    public Long createCompetitorRecord(CrmCompetitorRecordSaveReqVO createReqVO) {
        CrmCompetitorRecordDO record = BeanUtils.toBean(createReqVO, CrmCompetitorRecordDO.class);
        competitorRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateCompetitorRecord(CrmCompetitorRecordSaveReqVO updateReqVO) {
        validateCompetitorRecordExists(updateReqVO.getId());
        CrmCompetitorRecordDO updateObj = BeanUtils.toBean(updateReqVO, CrmCompetitorRecordDO.class);
        competitorRecordMapper.updateById(updateObj);
    }

    @Override
    public void deleteCompetitorRecord(Long id) {
        validateCompetitorRecordExists(id);
        competitorRecordMapper.deleteById(id);
    }

    @Override
    public CrmCompetitorRecordDO getCompetitorRecord(Long id) {
        return competitorRecordMapper.selectById(id);
    }

    @Override
    public PageResult<CrmCompetitorRecordDO> getCompetitorRecordPage(CrmCompetitorRecordPageReqVO pageReqVO) {
        return competitorRecordMapper.selectPage(pageReqVO);
    }

    private CrmCompetitorRecordDO validateCompetitorRecordExists(Long id) {
        CrmCompetitorRecordDO record = competitorRecordMapper.selectById(id);
        if (record == null) {
            throw exception(COMPETITOR_RECORD_NOT_EXISTS);
        }
        return record;
    }

}
