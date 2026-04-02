package cn.iocoder.yudao.module.crm.service.customer;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDepartmentDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * CRM 客户科室 Service 接口
 *
 * @author yudao
 */
public interface CrmCustomerDepartmentService {

    /**
     * 创建客户科室
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createCustomerDepartment(@Valid CrmCustomerDepartmentSaveReqVO createReqVO);

    /**
     * 更新客户科室
     *
     * @param updateReqVO 更新信息
     */
    void updateCustomerDepartment(@Valid CrmCustomerDepartmentSaveReqVO updateReqVO);

    /**
     * 删除客户科室
     *
     * @param id 编号
     */
    void deleteCustomerDepartment(Long id);

    /**
     * 获得客户科室
     *
     * @param id 编号
     * @return 客户科室
     */
    CrmCustomerDepartmentDO getCustomerDepartment(Long id);

    /**
     * 获得客户科室分页
     *
     * @param pageReqVO 分页查询
     * @return 客户科室分页
     */
    PageResult<CrmCustomerDepartmentDO> getCustomerDepartmentPage(CrmCustomerDepartmentPageReqVO pageReqVO);

    /**
     * 获得指定客户下的科室列表
     *
     * @param customerId 客户编号
     * @return 科室列表
     */
    List<CrmCustomerDepartmentDO> getCustomerDepartmentListByCustomerId(Long customerId);

}
