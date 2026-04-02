package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTracePageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTraceSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceUdiTraceDO;
import cn.iocoder.yudao.module.crm.dal.mysql.compliance.ComplianceUdiTraceMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.crm.enums.ErrorCodeConstants.*;

/**
 * CRM UDI 追溯 Service 实现类
 *
 * @author yudao
 */
@Service
@Validated
public class ComplianceUdiTraceServiceImpl implements ComplianceUdiTraceService {

    @Resource
    private ComplianceUdiTraceMapper udiTraceMapper;

    @Override
    public Long createUdiTrace(ComplianceUdiTraceSaveReqVO createReqVO) {
        // 校验 UDI 码唯一性
        validateUdiCodeDuplicate(null, createReqVO.getUdiCode());

        // 插入
        ComplianceUdiTraceDO udiTrace = BeanUtils.toBean(createReqVO, ComplianceUdiTraceDO.class);
        udiTraceMapper.insert(udiTrace);
        return udiTrace.getId();
    }

    @Override
    public void updateUdiTrace(ComplianceUdiTraceSaveReqVO updateReqVO) {
        // 校验存在
        validateUdiTraceExists(updateReqVO.getId());
        // 校验 UDI 码唯一性
        validateUdiCodeDuplicate(updateReqVO.getId(), updateReqVO.getUdiCode());

        // 更新
        ComplianceUdiTraceDO updateObj = BeanUtils.toBean(updateReqVO, ComplianceUdiTraceDO.class);
        udiTraceMapper.updateById(updateObj);
    }

    @Override
    public void deleteUdiTrace(Long id) {
        // 校验存在
        validateUdiTraceExists(id);
        // 删除
        udiTraceMapper.deleteById(id);
    }

    @Override
    public ComplianceUdiTraceDO getUdiTrace(Long id) {
        return udiTraceMapper.selectById(id);
    }

    @Override
    public PageResult<ComplianceUdiTraceDO> getUdiTracePage(ComplianceUdiTracePageReqVO pageReqVO) {
        return udiTraceMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ComplianceUdiTraceDO> getUdiTraceListByBatchNo(String batchNo) {
        return udiTraceMapper.selectListByBatchNo(batchNo);
    }

    private ComplianceUdiTraceDO validateUdiTraceExists(Long id) {
        ComplianceUdiTraceDO udiTrace = udiTraceMapper.selectById(id);
        if (udiTrace == null) {
            throw exception(UDI_TRACE_NOT_EXISTS);
        }
        return udiTrace;
    }

    private void validateUdiCodeDuplicate(Long id, String udiCode) {
        if (udiCode == null) {
            return;
        }
        ComplianceUdiTraceDO udiTrace = udiTraceMapper.selectByUdiCode(udiCode);
        if (udiTrace == null || udiTrace.getId().equals(id)) {
            return;
        }
        throw exception(UDI_TRACE_CODE_DUPLICATE, udiCode);
    }

}
