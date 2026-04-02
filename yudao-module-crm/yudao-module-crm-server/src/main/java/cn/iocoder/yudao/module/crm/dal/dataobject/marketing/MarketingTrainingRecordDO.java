package cn.iocoder.yudao.module.crm.dal.dataobject.marketing;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * CRM 培训记录 DO
 *
 * @author yudao
 */
@TableName(value = "marketing_training_record")
@KeySequence("marketing_training_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketingTrainingRecordDO extends BaseDO {

    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 培训编号 → marketing_training.id
     */
    private Long trainingId;
    /**
     * 医师编号 → crm_doctor.id
     */
    private Long doctorId;
    /**
     * 考核结果：0-未参考 1-通过 2-未通过
     */
    private Integer examResult;
    /**
     * 是否授予验配资格
     */
    private Boolean certified;
    /**
     * 认证编号
     */
    private String certNo;
    /**
     * 备注
     */
    private String remark;

}
