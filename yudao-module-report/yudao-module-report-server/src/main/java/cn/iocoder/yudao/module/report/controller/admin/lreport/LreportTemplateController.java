package cn.iocoder.yudao.module.report.controller.admin.lreport;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.*;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportPermissionDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateVersionDO;
import cn.iocoder.yudao.module.report.service.lreport.LreportTemplateService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - LuckReport 报表模板")
@RestController
@RequestMapping("/report/lreport/template")
@Validated
@Slf4j
public class LreportTemplateController {

    @Resource
    private LreportTemplateService lreportTemplateService;

    @Resource
    private AdminUserApi adminUserApi;

    @Resource
    private cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportAccessLogMapper accessLogMapper;

    // ===================== 报表列表 =====================

    @GetMapping("/list")
    @Operation(summary = "获取报表列表（含权限过滤）")
    @PreAuthorize("@ss.hasPermission('databi:lreport:query')")
    public CommonResult<List<LreportTemplateRespVO>> getList(@Valid LreportListReqVO reqVO) {
        List<LreportTemplateDO> list = lreportTemplateService.getVisibleList(reqVO);
        // 批量查询创建者昵称（失败时降级，不影响列表返回）
        Map<Long, String> nameMap = new java.util.HashMap<>();
        try {
            Set<Long> creatorIds = list.stream()
                    .filter(d -> d.getCreator() != null && !d.getCreator().isEmpty())
                    .map(d -> { try { return Long.parseLong(d.getCreator()); } catch (Exception e) { return null; } })
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            if (!creatorIds.isEmpty()) {
                adminUserApi.getUserMap(creatorIds).forEach((id, u) -> {
                    if (u != null && u.getNickname() != null) nameMap.put(id, u.getNickname());
                });
            }
        } catch (Exception e) {
            log.warn("[lreport][getList] 查询创建者昵称失败，降级为显示ID: {}", e.getMessage());
        }
        List<LreportTemplateRespVO> result = list.stream().map(d -> {
            String creatorName = d.getCreator();
            try {
                Long uid = Long.parseLong(d.getCreator());
                creatorName = nameMap.getOrDefault(uid, d.getCreator());
            } catch (Exception ignored) {}
            LreportTemplateRespVO vo = LreportTemplateRespVO.from(d, creatorName);
            try { vo.setRecentViewCount(accessLogMapper.countRecentAccess(d.getId(), 7)); }
            catch (Exception ignored) {}
            return vo;
        }).collect(Collectors.toList());
        return success(result);
    }

    @PostMapping("/{id}/access-log")
    @Operation(summary = "记录报表访问日志（预览时前端调用）")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:query')")
    public CommonResult<Boolean> logAccess(
            @PathVariable Long id,
            @RequestParam(defaultValue = "preview") String accessType) {
        try {
            cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportAccessLogDO log =
                cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportAccessLogDO.builder()
                    .templateId(id)
                    .userId(cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId())
                    .accessType(accessType)
                    .accessTime(java.time.LocalDateTime.now())
                    .build();
            accessLogMapper.insert(log);
        } catch (Exception ignored) {}
        return success(true);
    }

    // ===================== 删除 =====================

    @DeleteMapping("/{id}")
    @Operation(summary = "删除报表")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:delete')")
    public CommonResult<Boolean> deleteReport(@PathVariable Long id) {
        lreportTemplateService.deleteReportById(id);
        return success(true);
    }

    // ===================== 可见性 =====================

    @PutMapping("/{id}/visibility")
    @Operation(summary = "修改报表可见性（public/private）")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> updateVisibility(
            @PathVariable Long id,
            @Valid @RequestBody LreportVisibilityReqVO reqVO) {
        lreportTemplateService.updateVisibility(id, reqVO.getVisibility());
        return success(true);
    }

    // ===================== 版本管理 =====================

    @GetMapping("/{id}/versions")
    @Operation(summary = "查询版本历史列表")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:query')")
    public CommonResult<List<LreportTemplateVersionDO>> getVersionList(@PathVariable Long id) {
        return success(lreportTemplateService.getVersionList(id));
    }

    @PostMapping("/{id}/rollback")
    @Operation(summary = "回滚到指定版本")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> rollback(
            @PathVariable Long id,
            @Valid @RequestBody LreportRollbackReqVO reqVO) {
        lreportTemplateService.rollback(id, reqVO.getVersion());
        return success(true);
    }

    // ===================== 权限管理 =====================

    @GetMapping("/{id}/permissions")
    @Operation(summary = "查询报表权限列表（含授权对象名称）")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:query')")
    public CommonResult<List<LreportPermissionRespVO>> getPermissions(@PathVariable Long id) {
        return success(lreportTemplateService.getPermissions(id));
    }

    @PostMapping("/{id}/permissions")
    @Operation(summary = "添加报表授权")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> addPermission(
            @PathVariable Long id,
            @Valid @RequestBody LreportPermAddReqVO reqVO) {
        lreportTemplateService.addPermission(id, reqVO);
        return success(true);
    }

    @PutMapping("/{id}/permissions/{permId}")
    @Operation(summary = "更新报表权限级别")
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> updatePermission(
            @PathVariable Long id,
            @PathVariable Long permId,
            @RequestParam String permission) {
        lreportTemplateService.updatePermission(id, permId, permission);
        return success(true);
    }

    @DeleteMapping("/{id}/permissions/{permId}")
    @Operation(summary = "撤销报表授权")
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Boolean> removePermission(
            @PathVariable Long id,
            @PathVariable Long permId) {
        lreportTemplateService.removePermission(id, permId);
        return success(true);
    }

    // ===================== 迁移 =====================

    @PostMapping("/migrate-from-file")
    @Operation(summary = "将文件系统中的报表一键迁移到数据库")
    @PreAuthorize("@ss.hasPermission('databi:lreport:design')")
    public CommonResult<Integer> migrateFromFile() {
        int count = lreportTemplateService.migrateFromFile();
        return success(count);
    }

    // ===================== 导入 =====================

    @GetMapping("/import/check")
    @Operation(summary = "检测导入文件是否存在同名冲突")
    @Parameter(name = "reportName", description = "报表名称（从 XML 解析）", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:import')")
    public CommonResult<LreportImportCheckRespVO> checkImport(
            @RequestParam("reportName") String reportName) {
        LreportTemplateDO conflict = lreportTemplateService.checkImportConflict(reportName);
        if (conflict == null) {
            return success(LreportImportCheckRespVO.noConflict());
        }
        return success(LreportImportCheckRespVO.withConflict(
                conflict.getId(), conflict.getVersion(), conflict.getVisibility()));
    }

    @PostMapping("/import")
    @Operation(summary = "导入报表 XML（支持新建和覆盖更新两种策略）")
    @PreAuthorize("@ss.hasPermission('databi:lreport:import')")
    public CommonResult<Long> importTemplate(@Valid @RequestBody LreportImportReqVO reqVO) {
        Long id = lreportTemplateService.importTemplate(
                reqVO.getXmlContent(), reqVO.getReportName(), reqVO.getStrategy());
        return success(id);
    }

    // ===================== 导出 =====================

    @GetMapping("/{id}/export")
    @Operation(summary = "导出报表当前版本 XML")
    @Parameter(name = "id", description = "报表ID", required = true)
    @PreAuthorize("@ss.hasPermission('databi:lreport:export')")
    public void exportTemplate(
            @PathVariable Long id,
            jakarta.servlet.http.HttpServletResponse response) throws Exception {
        LreportTemplateDO template = lreportTemplateService.getTemplate(id);
        String content = lreportTemplateService.exportTemplate(id);
        String filename = java.net.URLEncoder.encode(
                template.getName() + "_v" + template.getVersion() + ".ureport.xml",
                "UTF-8").replaceAll("\\+", "%20");
        response.setContentType("application/xml;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        response.getWriter().write(content);
    }

    @GetMapping("/{id}/versions/{version}/export")
    @Operation(summary = "导出报表指定历史版本 XML")
    @PreAuthorize("@ss.hasPermission('databi:lreport:export')")
    public void exportTemplateVersion(
            @PathVariable Long id,
            @PathVariable Integer version,
            jakarta.servlet.http.HttpServletResponse response) throws Exception {
        LreportTemplateDO template = lreportTemplateService.getTemplate(id);
        String content = lreportTemplateService.exportTemplateVersion(id, version);
        String filename = java.net.URLEncoder.encode(
                template.getName() + "_v" + version + ".ureport.xml",
                "UTF-8").replaceAll("\\+", "%20");
        response.setContentType("application/xml;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + filename);
        response.getWriter().write(content);
    }

    @PostMapping("/batch-export")
    @Operation(summary = "批量导出报表（返回 ZIP）")
    @PreAuthorize("@ss.hasPermission('databi:lreport:export')")
    public void batchExport(
            @Valid @RequestBody LreportBatchExportReqVO reqVO,
            jakarta.servlet.http.HttpServletResponse response) throws Exception {
        byte[] zip = lreportTemplateService.batchExport(reqVO.getIds());
        String filename = "reports_" + new java.text.SimpleDateFormat("yyyyMMddHHmmss")
                .format(new java.util.Date()) + ".zip";
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        response.getOutputStream().write(zip);
    }
}
