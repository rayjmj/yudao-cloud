package cn.iocoder.yudao.module.crm.controller.admin.servicequality;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintPageReqVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintRespVO;
import cn.iocoder.yudao.module.crm.controller.admin.servicequality.vo.ServiceQualityComplaintSaveReqVO;
import cn.iocoder.yudao.module.crm.dal.dataobject.servicequality.ServiceQualityComplaintDO;
import cn.iocoder.yudao.module.crm.service.servicequality.ServiceQualityComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 质量投诉")
@RestController
@RequestMapping("/crm/quality-complaint")
public class CrmQualityComplaintController {

    @Resource
    private ServiceQualityComplaintService complaintService;

    @PostMapping("/create")
    @Operation(summary = "创建质量投诉")
    @PreAuthorize("@ss.hasPermission('crm:quality-complaint:create')")
    public CommonResult<Long> createComplaint(@Valid @RequestBody ServiceQualityComplaintSaveReqVO createReqVO) {
        return success(complaintService.createComplaint(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新质量投诉")
    @PreAuthorize("@ss.hasPermission('crm:quality-complaint:update')")
    public CommonResult<Boolean> updateComplaint(@Valid @RequestBody ServiceQualityComplaintSaveReqVO updateReqVO) {
        complaintService.updateComplaint(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除质量投诉")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:quality-complaint:delete')")
    public CommonResult<Boolean> deleteComplaint(@RequestParam("id") Long id) {
        complaintService.deleteComplaint(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得质量投诉")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('crm:quality-complaint:query')")
    public CommonResult<ServiceQualityComplaintRespVO> getComplaint(@RequestParam("id") Long id) {
        ServiceQualityComplaintDO complaint = complaintService.getComplaint(id);
        return success(BeanUtils.toBean(complaint, ServiceQualityComplaintRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得质量投诉分页")
    @PreAuthorize("@ss.hasPermission('crm:quality-complaint:query')")
    public CommonResult<PageResult<ServiceQualityComplaintRespVO>> getComplaintPage(@Valid ServiceQualityComplaintPageReqVO pageReqVO) {
        PageResult<ServiceQualityComplaintDO> pageResult = complaintService.getComplaintPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ServiceQualityComplaintRespVO.class));
    }

}
