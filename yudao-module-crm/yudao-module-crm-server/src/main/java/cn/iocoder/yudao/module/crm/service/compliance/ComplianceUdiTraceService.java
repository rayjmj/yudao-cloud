package cn.iocoder.yudao.module.crm.service.compliance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTracePageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.uditrace.ComplianceUdiTraceSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceUdiTraceDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * CRM UDI 追溯 Service 接口
 *
 * @author yudao
 */
public interface ComplianceUdiTraceService {

    /**
     * 创建 UDI 追溯记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createUdiTrace(@Valid ComplianceUdiTraceSaveReqVO createReqVO);

    /**
     * 更新 UDI 追溯记录
     *
     * @param updateReqVO 更新信息
     */
    void updateUdiTrace(@Valid ComplianceUdiTraceSaveReqVO updateReqVO);

    /**
     * 删除 UDI 追溯记录
     *
     * @param id 编号
     */
    void deleteUdiTrace(Long id);

    /**
     * 获得 UDI 追溯记录
     *
     * @param id 编号
     * @return UDI 追溯记录
     */
    ComplianceUdiTraceDO getUdiTrace(Long id);

    /**
     * 获得 UDI 追溯分页
     *
     * @param pageReqVO 分页查询
     * @return UDI 追溯分页
     */
    PageResult<ComplianceUdiTraceDO> getUdiTracePage(ComplianceUdiTracePageReqVO pageReqVO);

    /**
     * 根据批次号查询 UDI 追溯列表
     *
     * @param batchNo 批次号
     * @return UDI 追溯列表
     */
    List<ComplianceUdiTraceDO> getUdiTraceListByBatchNo(String batchNo);

}
