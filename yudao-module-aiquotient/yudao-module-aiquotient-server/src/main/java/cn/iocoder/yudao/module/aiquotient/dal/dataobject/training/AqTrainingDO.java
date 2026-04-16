package cn.iocoder.yudao.module.aiquotient.dal.dataobject.training;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 训练样例 DO
 */
@TableName("aq_training")
@KeySequence("aq_training_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqTrainingDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 问题 */
    private String question;
    /** SQL文本 */
    private String sqlText;
    /** 状态: 0=待训练 */
    private Integer status;

}
