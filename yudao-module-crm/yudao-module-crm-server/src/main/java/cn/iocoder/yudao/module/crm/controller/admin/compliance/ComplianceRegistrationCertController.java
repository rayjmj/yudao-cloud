package cn.iocoder.yudao.module.crm.controller.admin.compliance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.compliance.vo.registrationcert.ComplianceRegistrationCertSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.compliance.ComplianceRegistrationCertDO;
import cn.iocoder.yudao.module.crm.service.compliance.ComplianceRegistrationCertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - CRM 注册证管理")
@RestController
@RequestMapping("/crm/compliance/registration-cert")
@Validated
public class ComplianceRegistrationCertController {

    @Resource
    private ComplianceRegistrationCertService registrationCertService;

    @PostMapping("/create")
    @Operation(summary = "创建注册证")
    @PreAuthorize("@ss.hasPermission('crm:compliance-registration-cert:create')")
    public CommonResult<Long> createRegistrationCert(@Valid @RequestBody ComplianceRegistrationCertSaveReqVO createReqVO) {
        return success(registrationCertService.createRegistrationCert(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新注册证")
    @PreAuthorize("@ss.hasPermission('crm:compliance-registration-cert:update')")
    public CommonResult<Boolean> updateRegistrationCert(@Valid @RequestBody ComplianceRegistrationCertSaveReqVO updateReqVO) {
        registrationCertService.updateRegistrationCert(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除注册证")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:compliance-registration-cert:delete')")
    public CommonResult<Boolean> deleteRegistrationCert(@RequestParam("id") Long id) {
        registrationCertService.deleteRegistrationCert(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得注册证")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('crm:compliance-registration-cert:query')")
    public CommonResult<ComplianceRegistrationCertRespVO> getRegistrationCert(@RequestParam("id") Long id) {
        ComplianceRegistrationCertDO cert = registrationCertService.getRegistrationCert(id);
        return success(BeanUtils.toBean(cert, ComplianceRegistrationCertRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得注册证分页")
    @PreAuthorize("@ss.hasPermission('crm:compliance-registration-cert:query')")
    public CommonResult<PageResult<ComplianceRegistrationCertRespVO>> getRegistrationCertPage(@Valid ComplianceRegistrationCertPageReqVO pageVO) {
        PageResult<ComplianceRegistrationCertDO> pageResult = registrationCertService.getRegistrationCertPage(pageVO);
        return success(BeanUtils.toBean(pageResult, ComplianceRegistrationCertRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出注册证 Excel")
    @PreAuthorize("@ss.hasPermission('crm:compliance-registration-cert:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportRegistrationCertExcel(@Valid ComplianceRegistrationCertPageReqVO exportReqVO,
                                            HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ComplianceRegistrationCertDO> list = registrationCertService.getRegistrationCertPage(exportReqVO).getList();
        ExcelUtils.write(response, "注册证.xls", "数据", ComplianceRegistrationCertRespVO.class,
                BeanUtils.toBean(list, ComplianceRegistrationCertRespVO.class));
    }

}
