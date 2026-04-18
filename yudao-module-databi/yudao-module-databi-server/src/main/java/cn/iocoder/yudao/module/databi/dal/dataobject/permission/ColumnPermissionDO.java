package cn.iocoder.yudao.module.databi.dal.dataobject.permission;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.dataset.DatasetDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * DataBI 列权限 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_column_permission", autoResultMap = true)
@KeySequence("databi_column_permission_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColumnPermissionDO extends TenantBaseDO {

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
     * 授权类型，如 user / role / dept
     */
    private String grantType;
    /**
     * 授权对象编号
     */
    private Long grantId;
    /**
     * 允许的字段列表
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> allowedFields;
    /**
     * 脱敏字段配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> desensitizeFields;
    /**
     * 是否启用
     */
    private Boolean enabled;

}
