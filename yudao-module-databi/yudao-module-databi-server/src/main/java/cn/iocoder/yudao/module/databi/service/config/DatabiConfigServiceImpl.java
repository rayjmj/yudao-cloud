package cn.iocoder.yudao.module.databi.service.config;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.databi.dal.dataobject.audit.AuditLogDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.font.CustomFontDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.mobile.MobileLayoutDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.plugin.PluginDO;
import cn.iocoder.yudao.module.databi.dal.mysql.audit.AuditLogMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.font.CustomFontMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.mobile.MobileLayoutMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.plugin.PluginMapper;
import cn.iocoder.yudao.module.databi.engine.plugin.PluginLoader;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 系统配置 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class DatabiConfigServiceImpl implements DatabiConfigService {

    private static final DateTimeFormatter CSV_DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CustomFontMapper customFontMapper;
    private final PluginMapper pluginMapper;
    private final AuditLogMapper auditLogMapper;
    private final MobileLayoutMapper mobileLayoutMapper;
    private final PluginLoader pluginLoader;

    // ========== 字体管理 ==========

    @Override
    public List<CustomFontDO> getFontList() {
        return customFontMapper.selectList(new LambdaQueryWrapper<CustomFontDO>()
                .orderByDesc(CustomFontDO::getId));
    }

    @Override
    public Long uploadFont(CustomFontDO font) {
        // 校验名称唯一
        CustomFontDO existing = customFontMapper.selectOne(new LambdaQueryWrapper<CustomFontDO>()
                .eq(CustomFontDO::getName, font.getName()));
        if (existing != null) {
            throw exception(FONT_NAME_DUPLICATE);
        }
        customFontMapper.insert(font);
        return font.getId();
    }

    @Override
    public void deleteFont(Long id) {
        CustomFontDO font = customFontMapper.selectById(id);
        if (font == null) {
            throw exception(FONT_NOT_EXISTS);
        }
        customFontMapper.deleteById(id);
    }

    // ========== 插件管理 ==========

    @Override
    public List<PluginDO> getPluginList() {
        return pluginMapper.selectList(new LambdaQueryWrapper<PluginDO>()
                .orderByDesc(PluginDO::getId));
    }

    @Override
    public Long registerPlugin(PluginDO plugin) {
        // 默认启用
        if (plugin.getEnabled() == null) {
            plugin.setEnabled(false);
        }
        pluginMapper.insert(plugin);
        return plugin.getId();
    }

    @Override
    public void deletePlugin(Long id) {
        PluginDO plugin = pluginMapper.selectById(id);
        if (plugin == null) {
            throw exception(PLUGIN_NOT_EXISTS);
        }
        pluginMapper.deleteById(id);
    }

    @Override
    public void togglePlugin(Long id, boolean enabled) {
        PluginDO plugin = pluginMapper.selectById(id);
        if (plugin == null) {
            throw exception(PLUGIN_NOT_EXISTS);
        }
        plugin.setEnabled(enabled);
        pluginMapper.updateById(plugin);

        // 如果启用则尝试重新加载插件
        if (enabled) {
            try {
                pluginLoader.loadAll();
            } catch (Exception e) {
                log.error("[togglePlugin][插件({}) 加载失败]", id, e);
                // 加载失败回退状态
                plugin.setEnabled(false);
                pluginMapper.updateById(plugin);
                throw exception(PLUGIN_LOAD_FAILED);
            }
        }
    }

    // ========== 审计日志 ==========

    @Override
    public PageResult<AuditLogDO> getAuditLogPage(PageParam param) {
        return auditLogMapper.selectPage(param, new LambdaQueryWrapper<AuditLogDO>()
                .orderByDesc(AuditLogDO::getId));
    }

    @Override
    public byte[] exportAuditLog(PageParam param) {
        try {
            // 查询全部数据（不分页，取前 10000 条）
            List<AuditLogDO> logs = auditLogMapper.selectList(new LambdaQueryWrapper<AuditLogDO>()
                    .orderByDesc(AuditLogDO::getId)
                    .last("LIMIT 10000"));

            // 构建 CSV
            StringBuilder csv = new StringBuilder();
            csv.append("编号,用户编号,用户昵称,资源类型,资源编号,资源名称,操作,IP,创建时间\n");
            for (AuditLogDO auditLog : logs) {
                csv.append(auditLog.getId()).append(",");
                csv.append(auditLog.getUserId()).append(",");
                csv.append(escapeCsv(auditLog.getUserNickname())).append(",");
                csv.append(escapeCsv(auditLog.getResourceType())).append(",");
                csv.append(auditLog.getResourceId()).append(",");
                csv.append(escapeCsv(auditLog.getResourceName())).append(",");
                csv.append(escapeCsv(auditLog.getAction())).append(",");
                csv.append(escapeCsv(auditLog.getIp())).append(",");
                csv.append(auditLog.getCreateTime() != null ? auditLog.getCreateTime().format(CSV_DATE_FMT) : "");
                csv.append("\n");
            }

            // UTF-8 BOM + CSV content
            byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
            byte[] content = csv.toString().getBytes(StandardCharsets.UTF_8);
            byte[] result = new byte[bom.length + content.length];
            System.arraycopy(bom, 0, result, 0, bom.length);
            System.arraycopy(content, 0, result, bom.length, content.length);
            return result;
        } catch (Exception e) {
            log.error("[exportAuditLog][审计日志导出失败]", e);
            throw exception(AUDIT_LOG_EXPORT_FAILED);
        }
    }

    // ========== 移动端布局 ==========

    @Override
    public MobileLayoutDO getMobileLayout(Long dashboardId) {
        return mobileLayoutMapper.selectOne(new LambdaQueryWrapper<MobileLayoutDO>()
                .eq(MobileLayoutDO::getDashboardId, dashboardId));
    }

    @Override
    public void saveMobileLayout(MobileLayoutDO layout) {
        // 查找已有布局
        MobileLayoutDO existing = mobileLayoutMapper.selectOne(new LambdaQueryWrapper<MobileLayoutDO>()
                .eq(MobileLayoutDO::getDashboardId, layout.getDashboardId()));
        if (existing != null) {
            // 更新
            layout.setId(existing.getId());
            mobileLayoutMapper.updateById(layout);
        } else {
            // 新建
            mobileLayoutMapper.insert(layout);
        }
    }

    // ========== 工具方法 ==========

    /**
     * CSV 转义：如果值包含逗号或引号，则用双引号包裹
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

}
