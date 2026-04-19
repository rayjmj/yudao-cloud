package cn.iocoder.yudao.module.report.framework.lreport;

import cn.iocoder.yudao.module.report.service.lreport.LreportTemplateService;
import com.luck.report.core.provider.report.ReportFile;
import com.luck.report.core.provider.report.ReportProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * LuckReport 数据库存储 Provider
 *
 * 实现 ReportProvider 接口，将报表 XML 直接存储到数据库 lreport_template 表，
 * 支持多租户隔离、版本管理、细粒度权限控制。
 *
 * 前缀：db:
 * 路径格式：db:报表名称（如 db:财务报表、db:销售汇总）
 *
 * luck-report 引擎通过前缀自动路由到此 Provider：
 *   loadReport("db:财务报表")  → 从数据库读取
 *   saveReport("db:财务报表", xml) → 写入数据库（含版本快照）
 *   deleteReport("db:财务报表") → 软删除
 */
@Slf4j
@Component
public class DbReportProvider implements ReportProvider {

    private static final String PREFIX = "db:";
    private static final String PROVIDER_NAME = "数据库存储";

    @Autowired
    private LreportTemplateService lreportTemplateService;

    @Override
    public String getPrefix() {
        return PREFIX;
    }

    @Override
    public String getName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean disabled() {
        return false;
    }

    @Override
    public InputStream loadReport(String file) {
        return lreportTemplateService.loadReport(file);
    }

    @Override
    public void saveReport(String file, String content) {
        lreportTemplateService.saveReport(file, content);
    }

    @Override
    public void deleteReport(String file) {
        lreportTemplateService.deleteReport(file);
    }

    @Override
    public List<ReportFile> getReportFiles() {
        return getReportFiles(null);
    }

    @Override
    public List<ReportFile> getReportFiles(String relativePath) {
        return lreportTemplateService.getVisibleList(null)
                .stream()
                .map(t -> new ReportFile(
                        t.getName(),
                        t.getUpdateTime() != null
                                ? java.sql.Timestamp.valueOf(t.getUpdateTime())
                                : new Date(),
                        false,
                        t.getPath()
                ))
                .collect(Collectors.toList());
    }
}
