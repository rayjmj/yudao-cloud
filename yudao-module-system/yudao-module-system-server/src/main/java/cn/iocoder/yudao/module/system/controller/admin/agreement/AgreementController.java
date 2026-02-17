package cn.iocoder.yudao.module.system.controller.admin.agreement;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementPageReqVO;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementRespVO;
import cn.iocoder.yudao.module.system.controller.admin.agreement.vo.AgreementSaveReqVO;
import cn.iocoder.yudao.module.system.dal.dataobject.agreement.AgreementDO;
import cn.iocoder.yudao.module.system.service.agreement.AgreementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 系统协议")
@RestController
@RequestMapping("/system/agreement")
@Validated
public class AgreementController {

    @Resource
    private AgreementService agreementService;

    @PostMapping("/create")
    @Operation(summary = "创建协议")
    @PreAuthorize("@ss.hasPermission('system:agreement:create')")
    public CommonResult<Long> createAgreement(@Valid @RequestBody AgreementSaveReqVO createReqVO) {
        return success(agreementService.createAgreement(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新协议")
    @PreAuthorize("@ss.hasPermission('system:agreement:update')")
    public CommonResult<Boolean> updateAgreement(@Valid @RequestBody AgreementSaveReqVO updateReqVO) {
        agreementService.updateAgreement(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除协议")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:agreement:delete')")
    public CommonResult<Boolean> deleteAgreement(@RequestParam("id") Long id) {
        agreementService.deleteAgreement(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除协议")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('system:agreement:delete')")
    public CommonResult<Boolean> deleteAgreementList(@RequestParam("ids") List<Long> ids) {
        agreementService.deleteAgreementList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得协议")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:agreement:query')")
    public CommonResult<AgreementRespVO> getAgreement(@RequestParam("id") Long id) {
        AgreementDO agreement = agreementService.getAgreement(id);
        return success(BeanUtils.toBean(agreement, AgreementRespVO.class));
    }

    @GetMapping("/get-by-type")
    @Operation(summary = "根据类型获得协议（公开接口，登录页等场景使用）")
    @Parameter(name = "type", description = "协议类型 software_agreement/privacy_policy", required = true)
    public CommonResult<AgreementRespVO> getAgreementByType(@RequestParam("type") String type) {
        AgreementDO agreement = agreementService.getAgreementByType(type);
        return success(BeanUtils.toBean(agreement, AgreementRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得协议分页")
    @PreAuthorize("@ss.hasPermission('system:agreement:query')")
    public CommonResult<PageResult<AgreementRespVO>> getAgreementPage(@Valid AgreementPageReqVO pageVO) {
        PageResult<AgreementDO> pageResult = agreementService.getAgreementPage(pageVO);
        return success(BeanUtils.toBean(pageResult, AgreementRespVO.class));
    }
}
