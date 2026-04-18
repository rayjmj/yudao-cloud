package cn.iocoder.yudao.module.databi.dal.dataobject.dashboard;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * DataBI 仪表盘 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_dashboard", autoResultMap = true)
@KeySequence("databi_dashboard_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 仪表盘名称
     */
    private String name;
    /**
     * 状态，如 draft / published
     */
    private String status;
    /**
     * 发布快照（JSON 字符串）
     */
    private String publishedSnapshot;
    /**
     * 布局配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> layoutConfig;
    /**
     * 全局样式
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> globalStyle;
    /**
     * 是否启用水印
     */
    private Boolean watermarkEnabled;
    /**
     * 水印内容
     */
    private String watermarkContent;
    /**
     * 外部参数配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> externalParams;
    /**
     * 文件夹编号
     */
    private Long folderId;
    /**
     * 封面图片地址
     */
    private String coverUrl;

}
