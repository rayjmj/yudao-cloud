package cn.iocoder.yudao.module.databi.dal.dataobject.dataset;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.Map;

/**
 * DataBI 数据集字段 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_dataset_field", autoResultMap = true)
@KeySequence("databi_dataset_field_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatasetFieldDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 数据集编号
     *
     * 关联 {@link DatasetDO#getId()}
     */
    private Long datasetId;
    /**
     * 原始字段名
     */
    private String originName;
    /**
     * 字段别名
     */
    private String alias;
    /**
     * 字段类型，如 string / number / date
     */
    private String fieldType;
    /**
     * 字段角色，如 dimension / metric
     */
    private String role;
    /**
     * 是否计算字段
     */
    private Boolean isComputed;
    /**
     * 计算表达式
     */
    private String computedExpr;
    /**
     * 日期格式
     */
    private String dateFormat;
    /**
     * 排序序号
     */
    private Integer ordinal;
    /**
     * 分组配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> groupConfig;
    /**
     * 脱敏规则
     */
    private String desensitizeRule;
    /**
     * 脱敏起始位置
     */
    private Integer desensitizeStart;
    /**
     * 脱敏结束位置
     */
    private Integer desensitizeEnd;

}
