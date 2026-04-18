package cn.iocoder.yudao.module.databi.dal.dataobject.entry;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DataBI 数据填报任务 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_entry_task", autoResultMap = true)
@KeySequence("databi_entry_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntryTaskDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 表单编号
     *
     * 关联 {@link EntryFormDO#getId()}
     */
    private Long formId;
    /**
     * 任务名称
     */
    private String name;
    /**
     * 分配方式
     */
    private String assignType;
    /**
     * 分配用户编号列表，逗号分隔
     */
    private String assignIds;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 状态
     */
    private Integer status;

}
