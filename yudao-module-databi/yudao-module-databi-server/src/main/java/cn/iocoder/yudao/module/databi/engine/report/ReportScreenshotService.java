package cn.iocoder.yudao.module.databi.engine.report;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * DataBI 报表截图服务
 * <p>
 * 为仪表盘/大屏生成 PDF 或 PNG 截图，用于定时报表推送。
 * <p>
 * 当前为占位实现，实际部署时需集成 Playwright / Puppeteer 等无头浏览器工具，
 * 通过渲染前端页面生成截图。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class ReportScreenshotService {

    /**
     * 生成仪表盘截图
     *
     * @param dashboardId 仪表盘编号
     * @param format      输出格式: "pdf" 或 "png"
     * @return 截图文件字节数组
     */
    public byte[] screenshotDashboard(Long dashboardId, String format) {
        log.warn("[DataBI] 仪表盘截图功能为占位实现，需要集成 Playwright/Puppeteer: dashboardId={}, format={}",
                dashboardId, format);
        // TODO: 实际实现步骤:
        // 1. 通过 Playwright 打开仪表盘预览页面: http://localhost/databi/dashboard/view/{id}
        // 2. 等待页面加载完成（所有图表渲染完毕）
        // 3. 根据 format 调用 page.pdf() 或 page.screenshot()
        // 4. 返回字节数组
        return new byte[0];
    }

    /**
     * 生成大屏截图
     *
     * @param screenId 大屏编号
     * @param format   输出格式: "pdf" 或 "png"
     * @return 截图文件字节数组
     */
    public byte[] screenshotScreen(Long screenId, String format) {
        log.warn("[DataBI] 大屏截图功能为占位实现，需要集成 Playwright/Puppeteer: screenId={}, format={}",
                screenId, format);
        // TODO: 实际实现步骤:
        // 1. 通过 Playwright 打开大屏预览页面: http://localhost/databi/screen/view/{id}
        // 2. 等待页面加载完成
        // 3. 设置视口大小为大屏画布尺寸
        // 4. 根据 format 调用 page.pdf() 或 page.screenshot()
        // 5. 返回字节数组
        return new byte[0];
    }

}
