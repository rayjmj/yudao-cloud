package cn.iocoder.yudao.module.crm.controller.admin.customer;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.department.CrmCustomerDepartmentSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDepartmentDO;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerDepartmentService;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - CRM 客户科室")
@RestController
@RequestMapping("/crm/customer-department")
@Validated
public class CrmCustomerDepartmentController {

    @Resource
    private CrmCustomerDepartmentService customerDepartmentService;

    @Resource
    private CrmCustomerService customerService;

    @PostMapping("/create")
    @Operation(summary = "创建客户科室")
    @PreAuthorize("@ss.hasPermission('crm:customer-department:create')")
    public CommonResult<Long> createCustomerDepartment(@Valid @RequestBody CrmCustomerDepartmentSaveReqVO createReqVO) {
        return success(customerDepartmentService.createCustomerDepartment(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新客户科室")
    @PreAuthorize("@ss.hasPermission('crm:customer-department:update')")
    public CommonResult<Boolean> updateCustomerDepartment(@Valid @RequestBody CrmCustomerDepartmentSaveReqVO updateReqVO) {
        customerDepartmentService.updateCustomerDepartment(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除客户科室")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:customer-department:delete')")
    public CommonResult<Boolean> deleteCustomerDepartment(@RequestParam("id") Long id) {
        customerDepartmentService.deleteCustomerDepartment(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得客户科室")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:customer-department:query')")
    public CommonResult<CrmCustomerDepartmentRespVO> getCustomerDepartment(@RequestParam("id") Long id) {
        CrmCustomerDepartmentDO department = customerDepartmentService.getCustomerDepartment(id);
        CrmCustomerDepartmentRespVO respVO = BeanUtils.toBean(department, CrmCustomerDepartmentRespVO.class);
        // 拼接客户名称
        if (department != null && department.getCustomerId() != null) {
            CrmCustomerDO customer = customerService.getCustomer(department.getCustomerId());
            if (customer != null) {
                respVO.setCustomerName(customer.getName());
            }
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得客户科室分页")
    @PreAuthorize("@ss.hasPermission('crm:customer-department:query')")
    public CommonResult<PageResult<CrmCustomerDepartmentRespVO>> getCustomerDepartmentPage(
            @Valid CrmCustomerDepartmentPageReqVO pageVO) {
        PageResult<CrmCustomerDepartmentDO> pageResult = customerDepartmentService.getCustomerDepartmentPage(pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        // 拼接客户名称
        Set<Long> customerIds = pageResult.getList().stream()
                .map(CrmCustomerDepartmentDO::getCustomerId).collect(Collectors.toSet());
        Map<Long, CrmCustomerDO> customerMap = customerService.getCustomerMap(customerIds);
        return success(BeanUtils.toBean(pageResult, CrmCustomerDepartmentRespVO.class, respVO -> {
            CrmCustomerDO customer = customerMap.get(respVO.getCustomerId());
            if (customer != null) {
                respVO.setCustomerName(customer.getName());
            }
        }));
    }

}
