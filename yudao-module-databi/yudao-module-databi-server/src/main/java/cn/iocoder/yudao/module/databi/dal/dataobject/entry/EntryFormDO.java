package cn.iocoder.yudao.module.databi.dal.dataobject.entry;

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
 * DataBI 数据填报表单 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_entry_form", autoResultMap = true)
@KeySequence("databi_entry_form_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryFormDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 表单名称
     */
    private String name;
    /**
     * 数据源编号
     */
    private Long datasourceId;
    /**
     * 目标表名
     */
    private String targetTable;
    /**
     * 表单配置
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> formConfig;
    /**
     * 提交 SQL 模板
     */
    private String submitSqlTemplate;
    /**
     * 描述
     */
    private String description;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 文件夹编号
     */
    private Long folderId;

}
