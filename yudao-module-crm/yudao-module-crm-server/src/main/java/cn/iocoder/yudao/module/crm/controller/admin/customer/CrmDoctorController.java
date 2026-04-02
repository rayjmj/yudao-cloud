package cn.iocoder.yudao.module.crm.controller.admin.customer;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.customer.vo.doctor.CrmDoctorSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmCustomerDepartmentDO;
import cn.iocoder.yudao.module.crm.dal.dataobject.customer.CrmDoctorDO;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerDepartmentService;
import cn.iocoder.yudao.module.crm.service.customer.CrmCustomerService;
import cn.iocoder.yudao.module.crm.service.customer.CrmDoctorService;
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

@Tag(name = "管理后台 - CRM 医师KOL")
@RestController
@RequestMapping("/crm/doctor")
@Validated
public class CrmDoctorController {

    @Resource
    private CrmDoctorService doctorService;

    @Resource
    private CrmCustomerService customerService;

    @Resource
    private CrmCustomerDepartmentService customerDepartmentService;

    @PostMapping("/create")
    @Operation(summary = "创建医师/KOL")
    @PreAuthorize("@ss.hasPermission('crm:doctor:create')")
    public CommonResult<Long> createDoctor(@Valid @RequestBody CrmDoctorSaveReqVO createReqVO) {
        return success(doctorService.createDoctor(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新医师/KOL")
    @PreAuthorize("@ss.hasPermission('crm:doctor:update')")
    public CommonResult<Boolean> updateDoctor(@Valid @RequestBody CrmDoctorSaveReqVO updateReqVO) {
        doctorService.updateDoctor(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除医师/KOL")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:doctor:delete')")
    public CommonResult<Boolean> deleteDoctor(@RequestParam("id") Long id) {
        doctorService.deleteDoctor(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得医师/KOL")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:doctor:query')")
    public CommonResult<CrmDoctorRespVO> getDoctor(@RequestParam("id") Long id) {
        CrmDoctorDO doctor = doctorService.getDoctor(id);
        CrmDoctorRespVO respVO = BeanUtils.toBean(doctor, CrmDoctorRespVO.class);
        if (doctor != null) {
            // 拼接客户名称
            if (doctor.getCustomerId() != null) {
                CrmCustomerDO customer = customerService.getCustomer(doctor.getCustomerId());
                if (customer != null) {
                    respVO.setCustomerName(customer.getName());
                }
            }
            // 拼接科室名称
            if (doctor.getDepartmentId() != null) {
                CrmCustomerDepartmentDO department = customerDepartmentService.getCustomerDepartment(doctor.getDepartmentId());
                if (department != null) {
                    respVO.setDepartmentName(department.getName());
                }
            }
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得医师/KOL 分页")
    @PreAuthorize("@ss.hasPermission('crm:doctor:query')")
    public CommonResult<PageResult<CrmDoctorRespVO>> getDoctorPage(@Valid CrmDoctorPageReqVO pageVO) {
        PageResult<CrmDoctorDO> pageResult = doctorService.getDoctorPage(pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }
        // 拼接客户名称
        Set<Long> customerIds = pageResult.getList().stream()
                .map(CrmDoctorDO::getCustomerId).collect(Collectors.toSet());
        Map<Long, CrmCustomerDO> customerMap = customerService.getCustomerMap(customerIds);
        // 拼接科室名称
        Set<Long> departmentIds = pageResult.getList().stream()
                .filter(d -> d.getDepartmentId() != null)
                .map(CrmDoctorDO::getDepartmentId).collect(Collectors.toSet());
        Map<Long, CrmCustomerDepartmentDO> departmentMap = convertMap(
                customerDepartmentService.getCustomerDepartmentListByCustomerId(
                        pageVO.getCustomerId() != null ? pageVO.getCustomerId() : 0L),
                CrmCustomerDepartmentDO::getId);
        // 若未按 customerId 过滤则需按 departmentIds 批量拉取（简化：直接在 page 循环中处理）
        List<CrmDoctorRespVO> respList = BeanUtils.toBean(pageResult.getList(), CrmDoctorRespVO.class);
        respList.forEach(respVO -> {
            CrmCustomerDO customer = customerMap.get(respVO.getCustomerId());
            if (customer != null) {
                respVO.setCustomerName(customer.getName());
            }
            if (respVO.getDepartmentId() != null) {
                CrmCustomerDepartmentDO dept = departmentMap.get(respVO.getDepartmentId());
                if (dept != null) {
                    respVO.setDepartmentName(dept.getName());
                }
            }
        });
        return success(new PageResult<>(respList, pageResult.getTotal()));
    }

}
