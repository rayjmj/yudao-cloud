package cn.iocoder.yudao.module.databi.dal.dataobject.template;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * DataBI 模板 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_template", autoResultMap = true)
@KeySequence("databi_template_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 模板名称
     */
    private String name;
    /**
     * 分类
     */
    private String category;
    /**
     * 缩略图地址
     */
    private String thumbnailUrl;
    /**
     * 快照数据
     */
    private String snapshotData;
    /**
     * 描述
     */
    private String description;
    /**
     * 标签
     */
    private String tags;
    /**
     * 使用次数
     */
    private Integer useCount;
    /**
     * 是否内置
     */
    private Boolean isBuiltin;
    /**
     * 状态
     */
    private Integer status;

}
