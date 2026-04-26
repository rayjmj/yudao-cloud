package cn.iocoder.yudao.module.system.service.hr;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.hr.HrEmployeeTransferDO;

public interface HrEmployeeTransferService {

    Long createTransfer(HrEmployeeTransferDO transfer);

    void updateTransfer(HrEmployeeTransferDO transfer);

    void deleteTransfer(Long id);

    HrEmployeeTransferDO getTransfer(Long id);

    PageResult<HrEmployeeTransferDO> getTransferPage(PageParam pageParam, Long employeeId, Integer transferType, Integer status);

    /**
     * 生效异动：更新员工档案对应字段
     */
    void effectTransfer(Long id);

    /**
     * 提交异动审批
     */
    void submitTransfer(Long id);

    /**
     * 更新异动状态（BPM 回调使用）
     */
    void updateTransferStatus(Long id, Integer status);
}
