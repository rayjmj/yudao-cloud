package cn.iocoder.yudao.module.system.controller.admin.oa;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.oa.vo.*;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaCertificateDO;
import cn.iocoder.yudao.module.system.service.oa.OaCertificateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 证照管理")
@RestController
@RequestMapping("/system/oa-certificate")
@Validated
public class OaCertificateController {
    @Resource
    private OaCertificateService certificateService;

    @PostMapping("/create")
    @Operation(summary = "创建证照")
    @PreAuthorize("@ss.hasPermission('system:oa-certificate:create')")
    public CommonResult<Long> createCertificate(@Valid @RequestBody OaCertificateSaveReqVO vo) {
        return success(certificateService.createCertificate(BeanUtils.toBean(vo, OaCertificateDO.class)));
    }

    @PutMapping("/update")
    @Operation(summary = "更新证照")
    @PreAuthorize("@ss.hasPermission('system:oa-certificate:update')")
    public CommonResult<Boolean> updateCertificate(@Valid @RequestBody OaCertificateSaveReqVO vo) {
        certificateService.updateCertificate(BeanUtils.toBean(vo, OaCertificateDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除证照")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:oa-certificate:delete')")
    public CommonResult<Boolean> deleteCertificate(@RequestParam("id") Long id) {
        certificateService.deleteCertificate(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得证照")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:oa-certificate:query')")
    public CommonResult<OaCertificateRespVO> getCertificate(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(certificateService.getCertificate(id), OaCertificateRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得证照分页")
    @PreAuthorize("@ss.hasPermission('system:oa-certificate:query')")
    public CommonResult<PageResult<OaCertificateRespVO>> getCertificatePage(
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "certificateName", required = false) String certificateName,
            @RequestParam(value = "status", required = false) Integer status) {
        PageResult<OaCertificateDO> pageResult = certificateService.getCertificatePage(pageNo, pageSize, certificateName, status);
        return success(BeanUtils.toBean(pageResult, OaCertificateRespVO.class));
    }
}
