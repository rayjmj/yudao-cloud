package cn.iocoder.yudao.module.report.service.lreport;

import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportListReqVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportPermAddReqVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportPermissionRespVO;
import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.LreportRollbackReqVO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportPermissionDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateVersionDO;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportPermissionMapper;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportTemplateMapper;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportTemplateVersionMapper;
import cn.iocoder.yudao.module.system.api.dept.DeptApi;
import cn.iocoder.yudao.module.system.api.dept.dto.DeptRespDTO;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import com.luck.report.core.exception.ReportException;
import com.luck.report.core.provider.report.file.FileReportProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.*;

/**
 * LuckReport 报表模板 Service 实现
 *
 * 权限判断逻辑（由低到高校验）：
 *   1. 创建者 → 自动 manage 权限
 *   2. visibility=public → 所有人有 view 权限
 *   3. lreport_permission 表 → user/role/dept 细粒度授权
 *   4. 超管（拥有 * 权限）→ 所有报表 manage
 */
@Slf4j
@Service
@Validated
public class LreportTemplateServiceImpl implements LreportTemplateService {

    private static final String PERMISSION_VIEW   = "view";
    private static final String PERMISSION_EDIT   = "edit";
    private static final String PERMISSION_MANAGE = "manage";

    /** view 包含 edit 和 manage（高权限隐含低权限） */
    private static final Map<String, List<String>> IMPLIES = Map.of(
        PERMISSION_VIEW,   List.of(PERMISSION_VIEW, PERMISSION_EDIT, PERMISSION_MANAGE),
        PERMISSION_EDIT,   List.of(PERMISSION_EDIT, PERMISSION_MANAGE),
        PERMISSION_MANAGE, List.of(PERMISSION_MANAGE)
    );

    @Resource(name = "lreportTemplateMapper") private LreportTemplateMapper        templateMapper;
    @Resource private LreportTemplateVersionMapper versionMapper;
    @Resource private LreportPermissionMapper      permissionMapper;
    @Resource private FileReportProvider           fileReportProvider;
    @Resource private AdminUserApi                 adminUserApi;
    @Resource private DeptApi                      deptApi;

    // ===================== DbReportProvider 调用 =====================

    @Override
    public InputStream loadReport(String path) {
        // 支持历史版本预览路径格式：dbv:{templateId}:{version}
        if (path != null && path.startsWith("dbv:")) {
            String[] parts = path.split(":");
            if (parts.length == 3) {
                Long templateId = Long.parseLong(parts[1]);
                Integer version  = Integer.parseInt(parts[2]);
                LreportTemplateDO template = templateMapper.selectById(templateId);
                if (template != null) checkPermission(template, PERMISSION_VIEW);
                LreportTemplateVersionDO ver = versionMapper.selectByTemplateIdAndVersion(templateId, version);
                if (ver == null) throw new ReportException("版本不存在: v" + version);
                return new ByteArrayInputStream(ver.getContent().getBytes(StandardCharsets.UTF_8));
            }
        }
        LreportTemplateDO template = getByPathOrThrow(path);
        checkPermission(template, PERMISSION_VIEW);
        return new ByteArrayInputStream(template.getContent().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveReport(String path, String content) {
        LreportTemplateDO existing = templateMapper.selectByPath(path);
        String userId = getUserIdStr();

        if (existing == null) {
            // 首次保存：创建记录，版本=1
            LreportTemplateDO template = LreportTemplateDO.builder()
                    .path(path)
                    .name(extractName(path))
                    .content(content)
                    .version(1)
                    .visibility("private")
                    .status(0)
                    .build();
            templateMapper.insert(template);

            // 授予创建者 manage 权限
            grantCreatorPermission(template.getId(), Long.valueOf(userId));
            log.info("[LreportTemplate][saveReport] 新建报表: path={}, id={}", path, template.getId());
        } else {
            // 再次保存：校验 edit 权限，快照旧版本，递增版本号
            checkPermission(existing, PERMISSION_EDIT);
            snapshotVersion(existing);

            existing.setContent(content);
            existing.setVersion(existing.getVersion() + 1);
            templateMapper.updateById(existing);
            log.info("[LreportTemplate][saveReport] 更新报表: path={}, version={}", path, existing.getVersion());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReport(String path) {
        LreportTemplateDO template = getByPathOrThrow(path);
        checkPermission(template, PERMISSION_MANAGE);
        templateMapper.deleteById(template.getId());
        permissionMapper.deleteByTemplateId(template.getId());
        log.info("[LreportTemplate][deleteReport] 删除报表: path={}", path);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteReportById(Long id) {
        LreportTemplateDO template = templateMapper.selectById(id);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_MANAGE);
        templateMapper.deleteById(id);
        permissionMapper.deleteByTemplateId(id);
        log.info("[LreportTemplate][deleteReportById] 删除报表: id={}", id);
    }

    @Override
    public List<LreportTemplateDO> getVisibleList(LreportListReqVO reqVO) {
        if (reqVO == null) reqVO = new LreportListReqVO();
        Long userId = getLoginUserId();
        // 超管看全部；普通用户看有权限的
        if (isSuperAdmin()) {
            return templateMapper.selectList(reqVO.getKeyword(), reqVO.getVisibility(), null);
        }
        String creatorFilter = "1".equals(reqVO.getMine()) ? getUserIdStr() : null;
        return filterByPermission(
            templateMapper.selectList(reqVO.getKeyword(), reqVO.getVisibility(), creatorFilter),
            userId, PERMISSION_VIEW
        );
    }

    // ===================== Controller 调用 =====================

    @Override
    public LreportTemplateDO getTemplate(Long id) {
        LreportTemplateDO template = templateMapper.selectById(id);
        if (template == null) throw new ReportException("报表不存在，id=" + id);
        checkPermission(template, PERMISSION_VIEW);
        return template;
    }

    @Override
    public void updateVisibility(Long id, String visibility) {
        LreportTemplateDO template = templateMapper.selectById(id);
        if (template == null) throw new ReportException("报表不存在，id=" + id);
        checkPermission(template, PERMISSION_MANAGE);
        template.setVisibility(visibility);
        templateMapper.updateById(template);
    }

    // -------- 版本管理 --------

    @Override
    public List<LreportTemplateVersionDO> getVersionList(Long templateId) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_VIEW);

        // 历史版本快照列表
        List<LreportTemplateVersionDO> list = new java.util.ArrayList<>(versionMapper.selectByTemplateId(templateId));

        // 把当前版本也作为第一条加入（标记 isCurrent 通过 changeLog 区分）
        LreportTemplateVersionDO current = new LreportTemplateVersionDO();
        current.setTemplateId(templateId);
        current.setVersion(template.getVersion());
        current.setContent(template.getContent());
        current.setChangeLog("当前版本");
        current.setCreator(template.getUpdater());
        current.setCreateTime(template.getUpdateTime());
        list.add(0, current);

        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollback(Long templateId, Integer version) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_EDIT);

        LreportTemplateVersionDO target = versionMapper.selectByTemplateIdAndVersion(templateId, version);
        if (target == null) throw new ReportException("版本 v" + version + " 不存在");

        // 将当前内容快照后再更新
        snapshotVersion(template);
        template.setContent(target.getContent());
        template.setVersion(template.getVersion() + 1);
        templateMapper.updateById(template);
        log.info("[LreportTemplate][rollback] 回滚报表 id={} 到 v{}, 新版本=v{}", templateId, version, template.getVersion());
    }

    // -------- 权限管理 --------

    @Override
    public List<LreportPermissionRespVO> getPermissions(Long templateId) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_MANAGE);
        List<LreportPermissionDO> list = permissionMapper.selectByTemplateId(templateId);
        if (list.isEmpty()) return Collections.emptyList();

        // 按类型分组，批量查询名称
        Set<Long> userIds = new HashSet<>(), roleIds = new HashSet<>(), deptIds = new HashSet<>();
        for (LreportPermissionDO p : list) {
            if ("user".equals(p.getSubjectType()))      userIds.add(p.getSubjectId());
            else if ("role".equals(p.getSubjectType())) roleIds.add(p.getSubjectId());
            else if ("dept".equals(p.getSubjectType())) deptIds.add(p.getSubjectId());
        }
        Map<Long, String> nameMap = new HashMap<>();
        try {
            if (!userIds.isEmpty()) {
                adminUserApi.getUserMap(userIds).forEach((id, u) ->
                        nameMap.put(id, u.getNickname()));
            }
            // RoleApi 暂不提供查名接口，角色名留空，前端搜索时已显示名称
            if (!deptIds.isEmpty()) {
                deptApi.getDeptMap(deptIds).forEach((id, d) ->
                        nameMap.put(id, d.getName()));
            }
        } catch (Exception e) {
            log.warn("[getPermissions] 查询授权对象名称失败，忽略", e);
        }

        return list.stream().map(p -> {
            LreportPermissionRespVO vo = new LreportPermissionRespVO();
            // 复制所有字段
            vo.setId(p.getId());
            vo.setTemplateId(p.getTemplateId());
            vo.setSubjectType(p.getSubjectType());
            vo.setSubjectId(p.getSubjectId());
            vo.setPermission(p.getPermission());
            vo.setSubjectName(nameMap.getOrDefault(p.getSubjectId(), ""));
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public void addPermission(Long templateId, LreportPermAddReqVO reqVO) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_MANAGE);

        LreportPermissionDO perm = LreportPermissionDO.builder()
                .templateId(templateId)
                .subjectType(reqVO.getSubjectType())
                .subjectId(reqVO.getSubjectId())
                .permission(reqVO.getPermission())
                .build();
        permissionMapper.insert(perm);
    }

    @Override
    public void updatePermission(Long templateId, Long permId, String permission) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_MANAGE);
        permissionMapper.updatePermission(permId, permission);
    }

    @Override
    public void removePermission(Long templateId, Long permId) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_MANAGE);
        // 先物理删除同 (templateId, subjectType, subjectId) 的历史软删记录
        // 避免 uk_template_subject 唯一键冲突
        LreportPermissionDO perm = permissionMapper.selectById(permId);
        if (perm != null) {
            permissionMapper.physicalDeleteSoftDeleted(
                    perm.getTemplateId(), perm.getSubjectType(), perm.getSubjectId());
        }
        permissionMapper.deleteById(permId);
    }

    // -------- 迁移 --------

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int migrateFromFile() {
        List<com.luck.report.core.provider.report.ReportFile> files = fileReportProvider.getReportFiles();
        int count = 0;
        for (com.luck.report.core.provider.report.ReportFile rf : files) {
            String dbPath = "db:" + rf.getName();
            // 已存在则跳过
            if (templateMapper.selectByPath(dbPath) != null) continue;
            try (InputStream is = fileReportProvider.loadReport("file:" + rf.getName())) {
                String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                saveReport(dbPath, content);
                count++;
            } catch (Exception e) {
                log.warn("[LreportTemplate][migrateFromFile] 迁移失败: {}", rf.getName(), e);
            }
        }
        log.info("[LreportTemplate][migrateFromFile] 迁移完成，共 {} 个", count);
        return count;
    }

    // ===================== 私有工具方法 =====================

    private LreportTemplateDO getByPathOrThrow(String path) {
        LreportTemplateDO template = templateMapper.selectByPath(path);
        if (template == null) throw new ReportException("报表文件不存在：" + path);
        return template;
    }

    /** 暴露给其他 Service 使用的公开权限校验入口 */
    @Override
    public void checkReportPermission(LreportTemplateDO template, String requiredPermission) {
        checkPermission(template, requiredPermission);
    }

    /**
     * 权限校验核心方法
     * 校验顺序：超管 → 创建者 → public visibility → 权限表（user/role/dept）
     */
    private void checkPermission(LreportTemplateDO template, String requiredPermission) {
        // 1. 超管跳过
        if (isSuperAdmin()) return;

        Long userId = getLoginUserId();
        if (userId == null) throw new ReportException("未登录，无法访问报表");

        // 2. 创建者有 manage（最高）权限，隐含所有低级别权限
        if (getUserIdStr().equals(template.getCreator())) return;

        // 3. public 报表对所有人开放 view 权限
        if (PERMISSION_VIEW.equals(requiredPermission) && "public".equals(template.getVisibility())) return;

        // 4. 检查权限表（当前需要的权限及更高权限都算满足）
        List<String> acceptedPerms = IMPLIES.get(requiredPermission);
        Long deptId = getLoginUserDeptId();

        boolean hasPermission =
            permissionMapper.hasUserPermission(template.getId(), userId, acceptedPerms) ||
            permissionMapper.hasRolePermissionByUserId(template.getId(), userId, acceptedPerms) ||
            permissionMapper.hasDeptPermission(template.getId(), deptId, acceptedPerms);

        if (!hasPermission) {
            throw new ReportException("无权访问报表：" + template.getName());
        }
    }

    /** 过滤列表中当前用户有指定权限的报表 */
    private List<LreportTemplateDO> filterByPermission(List<LreportTemplateDO> all, Long userId, String perm) {
        if (isSuperAdmin()) return all;
        String userIdStr = String.valueOf(userId);
        Long deptId = getLoginUserDeptId();
        List<String> acceptedPerms = IMPLIES.get(perm);

        List<LreportTemplateDO> result = new ArrayList<>();
        for (LreportTemplateDO t : all) {
            if (userIdStr.equals(t.getCreator())) { result.add(t); continue; }
            if ("public".equals(t.getVisibility()) && PERMISSION_VIEW.equals(perm)) { result.add(t); continue; }
            if (permissionMapper.hasUserPermission(t.getId(), userId, acceptedPerms) ||
                permissionMapper.hasRolePermissionByUserId(t.getId(), userId, acceptedPerms) ||
                permissionMapper.hasDeptPermission(t.getId(), deptId, acceptedPerms)) {
                result.add(t);
            }
        }
        return result;
    }

    /** 将当前版本内容快照到版本历史表 */
    private void snapshotVersion(LreportTemplateDO template) {
        LreportTemplateVersionDO version = LreportTemplateVersionDO.builder()
                .templateId(template.getId())
                .version(template.getVersion())
                .content(template.getContent())
                .build();
        versionMapper.insert(version);
    }

    /** 授予创建者 manage 权限 */
    private void grantCreatorPermission(Long templateId, Long userId) {
        LreportPermissionDO perm = LreportPermissionDO.builder()
                .templateId(templateId)
                .subjectType("user")
                .subjectId(userId)
                .permission(PERMISSION_MANAGE)
                .build();
        permissionMapper.insert(perm);
    }

    /** 从 path（如 db:财务报表）提取显示名称 */
    private String extractName(String path) {
        return path.startsWith("db:") ? path.substring(3) : path;
    }

    private String getUserIdStr() {
        Long id = getLoginUserId();
        return id != null ? String.valueOf(id) : "";
    }

    /** 判断是否是超管（role code = super_admin） */
    private boolean isSuperAdmin() {
        Long userId = getLoginUserId();
        if (userId == null) return false;
        // system_user_role 联查：看用户是否有 super_admin 角色
        return permissionMapper.isUserSuperAdmin(userId);
    }

    // ===================== 导入/导出 =====================

    @Override
    public LreportTemplateDO checkImportConflict(String reportName) {
        // 去掉 .ureport.xml 后缀，统一用不带后缀的名称查找
        String cleanName = reportName.replaceAll("\\.ureport\\.xml$", "").replaceAll("\\.xml$", "");
        // 先查不带后缀的路径，再查带后缀的路径（兼容老数据）
        LreportTemplateDO result = templateMapper.selectByPath("db:" + cleanName);
        if (result == null) {
            result = templateMapper.selectByPath("db:" + cleanName + ".ureport.xml");
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long importTemplate(String xmlContent, String reportName, String strategy) {
        // 统一去掉 .ureport.xml / .xml 后缀，保持名称简洁
        reportName = reportName.replaceAll("(?i)\\.ureport\\.xml$", "").replaceAll("(?i)\\.xml$", "");
        String path = "db:" + reportName;
        LreportTemplateDO existing = templateMapper.selectByPath(path);

        if (existing == null || "create_new".equals(strategy)) {
            // 创建新报表：如果是 create_new 且已存在，追加时间戳后缀避免冲突
            if (existing != null && "create_new".equals(strategy)) {
                String suffix = "_" + System.currentTimeMillis();
                path = "db:" + reportName + suffix;
                reportName = reportName + suffix;
            }
            LreportTemplateDO template = LreportTemplateDO.builder()
                    .path(path)
                    .name(reportName)
                    .content(xmlContent)
                    .version(1)
                    .visibility("private")
                    .status(0)
                    .build();
            templateMapper.insert(template);
            grantCreatorPermission(template.getId(), getLoginUserId());
            log.info("[LreportTemplate][import] 导入新建报表: path={}", path);
            return template.getId();
        } else {
            // 覆盖更新：校验 edit 权限，快照旧版本
            checkPermission(existing, PERMISSION_EDIT);
            snapshotVersion(existing);
            existing.setContent(xmlContent);
            existing.setVersion(existing.getVersion() + 1);
            templateMapper.updateById(existing);
            log.info("[LreportTemplate][import] 导入覆盖更新报表: path={}, 新版本=v{}", path, existing.getVersion());
            return existing.getId();
        }
    }

    @Override
    public String exportTemplate(Long id) {
        LreportTemplateDO template = templateMapper.selectById(id);
        if (template == null) throw new ReportException("报表不存在，id=" + id);
        checkPermission(template, PERMISSION_VIEW);
        return template.getContent();
    }

    @Override
    public String exportTemplateVersion(Long templateId, Integer version) {
        LreportTemplateDO template = templateMapper.selectById(templateId);
        if (template == null) throw new ReportException("报表不存在");
        checkPermission(template, PERMISSION_VIEW);

        // 当前版本直接返回
        if (template.getVersion().equals(version)) {
            return template.getContent();
        }

        LreportTemplateVersionDO versionDO =
            versionMapper.selectByTemplateIdAndVersion(templateId, version);
        if (versionDO == null)
            throw new ReportException("版本 v" + version + " 不存在");
        return versionDO.getContent();
    }

    @Override
    public byte[] batchExport(List<Long> ids) {
        try (java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
             java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(baos)) {

            for (Long id : ids) {
                LreportTemplateDO template = templateMapper.selectById(id);
                if (template == null) continue;
                try {
                    checkPermission(template, PERMISSION_VIEW);
                } catch (Exception e) {
                    log.warn("[batchExport] 无权导出报表 id={}", id);
                    continue;
                }
                // ZIP 条目名：{报表名}_v{版本}.ureport.xml
                String entryName = template.getName() + "_v" + template.getVersion() + ".ureport.xml";
                zos.putNextEntry(new java.util.zip.ZipEntry(entryName));
                zos.write(template.getContent().getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
            zos.finish();
            return baos.toByteArray();
        } catch (java.io.IOException e) {
            throw new ReportException("批量导出失败：" + e.getMessage());
        }
    }
}
