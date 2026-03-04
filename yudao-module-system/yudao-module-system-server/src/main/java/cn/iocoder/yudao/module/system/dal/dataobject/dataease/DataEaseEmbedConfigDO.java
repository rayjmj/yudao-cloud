package cn.iocoder.yudao.module.system.dal.dataobject.dataease;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * DataEase 嵌入配置（app_id、app_secret、chart_view_path）
 * 优先于 yaml 配置，支持 Web 界面编辑
 */
@TableName(value = "system_dataease_embed_config")
@KeySequence("system_dataease_embed_config_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataEaseEmbedConfigDO extends TenantBaseDO {

    @TableId
    private Long id;

    /** 嵌入式应用 APP ID（DataEase 系统设置 → 嵌入式管理） */
    private String appId;
    /** 嵌入式应用 APP Secret，不返回前端 */
    private String appSecret;
    /** 嵌入入口路径，默认 /#/chart-view */
    private String chartViewPath;
}
