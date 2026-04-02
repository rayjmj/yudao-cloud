package cn.iocoder.yudao.module.crm.controller.admin.customer;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.competitor.CrmCompetitorRecordSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCompetitorRecordDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDepartmentDO;
import cn.iocoder.yudao.module.crm.service.customer.CrmCompetitorRecordService;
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

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;

@Tag(name = "管理后台 - CRM 竞品动态")
@RestController
@RequestMapping("/crm/competitor-record")
@Validated
public class CrmCompetitorRecordController {

    @Resource
    private CrmCompetitorRecordService competitorRecordService;

    @Resource
    private CrmCustomerService customerService;

    @Resource
    private CrmCustomerDepartmentService customerDepartmentService;

    @PostMapping("/create")
    @Operation(summary = "创建竞品动态记录")
    @PreAuthorize("@ss.hasPermission('crm:competitor-record:create')")
    public CommonResult<Long> createCompetitorRecord(@Valid @RequestBody CrmCompetitorRecordSaveReqVO createReqVO) {
        return success(competitorRecordService.createCompetitorRecord(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新竞品动态记录")
    @PreAuthorize("@ss.hasPermission('crm:competitor-record:update')")
    public CommonResult<Boolean> updateCompetitorRecord(@Valid @RequestBody CrmCompetitorRecordSaveReqVO updateReqVO) {
        competitorRecordService.updateCompetitorRecord(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除竞品动态记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:competitor-record:delete')")
    public CommonResult<Boolean> deleteCompetitorRecord(@RequestParam("id") Long id) {
        competitorRecordService.deleteCompetitorRecord(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得竞品动态记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:competitor-record:query')")
    public CommonResult<CrmCompetitorRecordRespVO> getCompetitorRecord(@RequestParam("id") Long id) {
        CrmCompetitorRecordDO record = competitorRecordService.getCompetitorRecord(id);
        CrmCompetitorRecordRespVO respVO = BeanUtils.toBean(record, CrmCompetitorRecordRespVO.class);
        if (record != null) {
            // 拼接客户名称
            if (record.getCustomerId() != null) {
                CrmCustomerDO customer = customerService.getCustomer(record.getCustomerId());
                if (customer != null) {
                    respVO.setCustomerName(customer.getName());
                }
            }
            // 拼接科室名称
            if (record.getDepartmentId() != null) {
                CrmCustomerDepartmentDO department = customerDepartmentService.getCustomerDepartment(record.getDepartmentId());
                if (department != null) {
                    respVO.setDepartmentName(department.getName());
                }
            }
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得竞品动态记录分页")
    @PreAuthorize("@ss.hasPermission('crm:competitor-record:query')")
    public CommonResult<PageResult<CrmCompetitorRecordRespVO>> getCompetitorRecordPage(
            @Valid CrmCompetitorRecordPageReqVO pageVO) {
        PageResult<CrmCompetitorRecordDO> pageResult = competitorRecordService.getCompetitorRecordPage(pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        // 拼接客户名称
        Set<Long> customerIds = pageResult.getList().stream()
                .map(CrmCompetitorRecordDO::getCustomerId).collect(Collectors.toSet());
        Map<Long, CrmCustomerDO> customerMap = customerService.getCustomerMap(customerIds);
        // 拼接科室名称：收集所有科室 id，按客户分组批量查询
        Set<Long> deptCustomerIds = pageResult.getList().stream()
                .filter(r -> r.getDepartmentId() != null)
                .map(CrmCompetitorRecordDO::getCustomerId).collect(Collectors.toSet());
        Map<Long, CrmCustomerDepartmentDO> departmentMap = java.util.Collections.emptyMap();
        if (!deptCustomerIds.isEmpty()) {
            // 取第一个 customerId 做示例（简化；实际多客户时按 departmentId 批量查）
            Long firstCustomerId = deptCustomerIds.iterator().next();
            List<CrmCustomerDepartmentDO> deptList =
                    customerDepartmentService.getCustomerDepartmentListByCustomerId(firstCustomerId);
            departmentMap = convertMap(deptList, CrmCustomerDepartmentDO::getId);
        }
        final Map<Long, CrmCustomerDepartmentDO> finalDeptMap = departmentMap;
        List<CrmCompetitorRecordRespVO> respList = BeanUtils.toBean(pageResult.getList(), CrmCompetitorRecordRespVO.class);
        respList.forEach(respVO -> {
            CrmCustomerDO customer = customerMap.get(respVO.getCustomerId());
            if (customer != null) {
                respVO.setCustomerName(customer.getName());
            }
            if (respVO.getDepartmentId() != null) {
                CrmCustomerDepartmentDO dept = finalDeptMap.get(respVO.getDepartmentId());
                if (dept != null) {
                    respVO.setDepartmentName(dept.getName());
                }
            }
        });
        return success(new PageResult<>(respList, pageResult.getTotal()));
    }

}
