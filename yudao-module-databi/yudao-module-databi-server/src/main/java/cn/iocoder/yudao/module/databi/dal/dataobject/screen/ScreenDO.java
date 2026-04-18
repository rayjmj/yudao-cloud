package cn.iocoder.yudao.module.databi.dal.dataobject.screen;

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
 * DataBI 大屏 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_screen", autoResultMap = true)
@KeySequence("databi_screen_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreenDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 大屏名称
     */
    private String name;
    /**
     * 画布宽度
     */
    private Integer canvasWidth;
    /**
     * 画布高度
     */
    private Integer canvasHeight;
    /**
     * 背景配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> backgroundConfig;
    /**
     * 全局样式
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> globalStyle;
    /**
     * 状态
     */
    private String status;
    /**
     * 发布快照
     */
    private String publishedSnapshot;
    /**
     * 是否启用水印
     */
    private Boolean watermarkEnabled;
    /**
     * 外部参数
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> externalParams;
    /**
     * 文件夹编号
     */
    private Long folderId;
    /**
     * 封面地址
     */
    private String coverUrl;

}
