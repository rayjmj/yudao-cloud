package cn.iocoder.yudao.module.databi.dal.dataobject.entry;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DataBI 数据填报记录 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_entry_record", autoResultMap = true)
@KeySequence("databi_entry_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryRecordDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 任务编号
     *
     * 关联 {@link EntryTaskDO#getId()}
     */
    private Long taskId;
    /**
     * 表单编号
     *
     * 关联 {@link EntryFormDO#getId()}
     */
    private Long formId;
    /**
     * 提交数据
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> submitData;
    /**
     * 提交用户编号
     */
    private Long submitUserId;
    /**
     * 提交时间
     */
    private LocalDateTime submitTime;
    /**
     * 写入状态
     */
    private Integer writeStatus;
    /**
     * 写入消息
     */
    private String writeMessage;

}
