package cn.iocoder.yudao.module.report.framework.lreport;

import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateVersionDO;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportTemplateMapper;
import cn.iocoder.yudao.module.report.dal.mysql.lreport.LreportTemplateVersionMapper;
import com.luck.report.core.exception.ReportException;
import com.luck.report.core.provider.report.ReportFile;
import com.luck.report.core.provider.report.ReportProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * LuckReport 历史版本预览 Provider
 *
 * 路径格式：dbv:{templateId}:{version}
 * 例如：dbv:1:2 表示 templateId=1 的第 2 个历史版本
 *
 * 仅支持 loadReport（只读），不支持 save/delete/getReportFiles（不在列表中显示）
 */
@Slf4j
@Component
public class DbReportVersionProvider implements ReportProvider {

    private static final String PREFIX = "dbv:";

    @Autowired
    private LreportTemplateVersionMapper versionMapper;

    @Autowired(required = false)
    @org.springframework.beans.factory.annotation.Qualifier("lreportTemplateMapper")
    private LreportTemplateMapper templateMapper;

    @Override
    public String getPrefix() {
        return PREFIX;
    }

    @Override
    public String getName() {
        return "历史版本预览";
    }

    @Override
    public boolean disabled() {
        return false;
    }

    @Override
    public InputStream loadReport(String file) {
        // file 格式：dbv:{templateId}:{version}
        String path = file.startsWith(PREFIX) ? file.substring(PREFIX.length()) : file;
        String[] parts = path.split(":");
        if (parts.length != 2) {
            throw new ReportException("历史版本路径格式错误，正确格式：dbv:{templateId}:{version}，实际：" + file);
        }
        try {
            Long templateId = Long.parseLong(parts[0]);
            Integer version  = Integer.parseInt(parts[1]);
            LreportTemplateVersionDO ver = versionMapper.selectByTemplateIdAndVersion(templateId, version);
            if (ver == null) {
                // 历史版本不存在时，尝试加载当前版本（当前版本本身不存历史表）
                if (templateMapper != null) {
                    LreportTemplateDO template = templateMapper.selectById(templateId);
                    if (template != null && template.getVersion().equals(version)) {
                        log.info("[DbReportVersionProvider] 加载当前版本: templateId={}, version={}", templateId, version);
                        return new ByteArrayInputStream(template.getContent().getBytes(StandardCharsets.UTF_8));
                    }
                }
                throw new ReportException("版本不存在: templateId=" + templateId + ", version=" + version);
            }
            log.info("[DbReportVersionProvider] 加载历史版本: templateId={}, version={}", templateId, version);
            return new ByteArrayInputStream(ver.getContent().getBytes(StandardCharsets.UTF_8));
        } catch (NumberFormatException e) {
            throw new ReportException("历史版本路径格式错误：" + file);
        }
    }

    @Override
    public void saveReport(String file, String content) {
        throw new ReportException("历史版本为只读，不支持保存");
    }

    @Override
    public void deleteReport(String file) {
        throw new ReportException("历史版本为只读，不支持删除");
    }

    @Override
    public List<ReportFile> getReportFiles() {
        // 不在文件列表中显示历史版本
        return Collections.emptyList();
    }

    @Override
    public List<ReportFile> getReportFiles(String relativePath) {
        return Collections.emptyList();
    }
}
