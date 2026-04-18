package cn.iocoder.yudao.module.databi.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.audit.AuditLogDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.font.CustomFontDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.mobile.MobileLayoutDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.plugin.PluginDO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * DataBI 系统配置 Service 接口
 * <p>
 * 集中管理字体、插件、审计日志、移动端布局等杂项配置。
 *
 * @author DataBI
 */
public interface DatabiConfigService {

    // ========== 字体管理 ==========

    /**
     * 获得字体列表
     *
     * @return 字体列表
     */
    List<CustomFontDO> getFontList();

    /**
     * 上传字体
     *
     * @param font 字体信息
     * @return 编号
     */
    Long uploadFont(@Valid CustomFontDO font);

    /**
     * 删除字体
     *
     * @param id 编号
     */
    void deleteFont(Long id);

    // ========== 插件管理 ==========

    /**
     * 获得插件列表
     *
     * @return 插件列表
     */
    List<PluginDO> getPluginList();

    /**
     * 注册插件
     *
     * @param plugin 插件信息
     * @return 编号
     */
    Long registerPlugin(@Valid PluginDO plugin);

    /**
     * 删除插件
     *
     * @param id 编号
     */
    void deletePlugin(Long id);

    /**
     * 切换插件启用状态
     *
     * @param id      编号
     * @param enabled 是否启用
     */
    void togglePlugin(Long id, boolean enabled);

    // ========== 审计日志 ==========

    /**
     * 获得审计日志分页
     *
     * @param param 分页参数
     * @return 审计日志分页
     */
    PageResult<AuditLogDO> getAuditLogPage(PageParam param);

    /**
     * 导出审计日志为 CSV
     *
     * @param param 分页参数
     * @return CSV 字节数组
     */
    byte[] exportAuditLog(PageParam param);

    // ========== 移动端布局 ==========

    /**
     * 获得仪表盘的移动端布局
     *
     * @param dashboardId 仪表盘编号
     * @return 移动端布局
     */
    MobileLayoutDO getMobileLayout(Long dashboardId);

    /**
     * 保存移动端布局
     *
     * @param layout 布局信息
     */
    void saveMobileLayout(@Valid MobileLayoutDO layout);

}
