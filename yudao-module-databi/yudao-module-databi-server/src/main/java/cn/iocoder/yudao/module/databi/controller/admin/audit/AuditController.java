package cn.iocoder.yudao.module.databi.controller.admin.audit;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.databi.controller.admin.audit.vo.AuditLogPageReqVO;
import cn.iocoder.yudao.module.databi.controller.admin.audit.vo.AuditLogRespVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.audit.AuditLogDO;
import cn.iocoder.yudao.module.databi.dal.mysql.audit.AuditLogMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - DataBI 审计日志")
@RestController
@RequestMapping("/databi/audit")
@Validated
public class AuditController {

    @Resource
    private AuditLogMapper auditLogMapper;

    @GetMapping("/page")
    @Operation(summary = "获得审计日志分页")
    @PreAuthorize("@ss.hasPermission('databi:audit:query')")
    public CommonResult<PageResult<AuditLogRespVO>> getAuditLogPage(@Valid AuditLogPageReqVO pageReqVO) {
        PageResult<AuditLogDO> pageResult = auditLogMapper.selectPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, AuditLogRespVO.class));
    }

    @GetMapping("/export")
    @Operation(summary = "导出审计日志")
    @PreAuthorize("@ss.hasPermission('databi:audit:export')")
    public void exportAuditLog(@Valid AuditLogPageReqVO pageReqVO, HttpServletResponse response) {
        // TODO: 实现审计日志导出逻辑
    }

}
