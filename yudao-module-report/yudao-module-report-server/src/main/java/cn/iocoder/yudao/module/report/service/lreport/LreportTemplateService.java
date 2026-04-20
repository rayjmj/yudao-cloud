package cn.iocoder.yudao.module.report.service.lreport;

import cn.iocoder.yudao.module.report.controller.admin.lreport.vo.*;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportPermissionDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateVersionDO;

import java.io.InputStream;
import java.util.List;

/**
 * LuckReport 报表模板 Service 接口
 */
public interface LreportTemplateService {

    // ===================== 供 DbReportProvider 调用 =====================

    /** 加载报表 XML（校验 view 权限） */
    InputStream loadReport(String path);

    /** 保存报表 XML（自动版本快照，首次创建授予创建者 manage 权限） */
    void saveReport(String path, String content);

    /** 删除报表（校验 manage 权限，软删除） */
    void deleteReport(String path);

    /** 通过 ID 删除报表（Controller 调用，校验 manage 权限） */
    void deleteReportById(Long id);

    /** 获取当前用户可见的报表列表 */
    List<LreportTemplateDO> getVisibleList(LreportListReqVO reqVO);

    // ===================== 供 Controller 调用 =====================

    /** 获取报表详情 */
    LreportTemplateDO getTemplate(Long id);

    /** 修改报表可见性 */
    void updateVisibility(Long id, String visibility);

    // -------- 版本管理 --------

    /** 查询版本历史列表 */
    List<LreportTemplateVersionDO> getVersionList(Long templateId);

    /** 回滚到指定版本（将旧版本内容保存为新版本） */
    void rollback(Long templateId, Integer version);

    // -------- 权限校验（供其他 Service 复用） --------

    /**
     * 检查当前登录用户对指定报表是否拥有所需的最低权限级别。
     * @param template        报表 DO
     * @param requiredPermission 最低权限：view / edit / manage
     * @throws ReportException 无权限时抛出
     */
    void checkReportPermission(LreportTemplateDO template, String requiredPermission);

    // -------- 权限管理 --------

    /** 查询报表的所有授权（含 subjectName 回填） */
    List<LreportPermissionRespVO> getPermissions(Long templateId);

    /** 添加授权 */
    void addPermission(Long templateId, LreportPermAddReqVO reqVO);

    /** 更新权限级别（直接 UPDATE，不删/加，避免唯一键冲突） */
    void updatePermission(Long templateId, Long permId, String permission);

    /** 撤销授权 */
    void removePermission(Long templateId, Long permId);

    // -------- 导入/导出 --------

    /**
     * 检测导入文件是否存在冲突
     * @return null=无冲突；非null=已存在的报表（返回给前端让用户选择处理方式）
     */
    LreportTemplateDO checkImportConflict(String reportName);

    /**
     * 导入报表 XML
     * @param xmlContent  报表 XML 内容
     * @param reportName  报表名称（从 XML 解析或用户输入）
     * @param strategy    冲突策略：create_new=创建新报表 / update=覆盖更新
     * @return 导入后的报表 ID
     */
    Long importTemplate(String xmlContent, String reportName, String strategy);

    /**
     * 导出报表当前版本（返回 XML 内容）
     * @param id 报表ID
     */
    String exportTemplate(Long id);

    /**
     * 导出报表指定历史版本
     * @param templateId 报表ID
     * @param version    版本号
     */
    String exportTemplateVersion(Long templateId, Integer version);

    /**
     * 批量导出（返回 ZIP 字节数组）
     * @param ids 报表ID列表
     */
    byte[] batchExport(List<Long> ids);

    // -------- 迁移 --------

    /** 将文件系统中的报表迁移到数据库 */
    int migrateFromFile();
}

