package cn.iocoder.yudao.module.crm.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * CRM 医师培训 DO
 *
 * @author yudao
 */
@TableName(value = "marketing_training")
@KeySequence("marketing_training_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingTrainingDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 培训课程名称
     */
    private String name;
    /**
     * 类型：1-OK镜验配 2-RGP验配 3-护理指导 4-其他
     */
    private Integer trainingType;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 地点
     */
    private String location;
    /**
     * 培训费用
     */
    private BigDecimal budgetAmount;
    /**
     * 负责人
     */
    private Long ownerUserId;
    /**
     * 备注
     */
    private String remark;

}
