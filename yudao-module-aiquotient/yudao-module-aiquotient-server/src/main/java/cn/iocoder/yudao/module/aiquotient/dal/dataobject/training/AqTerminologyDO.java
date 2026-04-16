package cn.iocoder.yudao.module.aiquotient.dal.dataobject.training;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 业务术语 DO
 */
@TableName("aq_terminology")
@KeySequence("aq_terminology_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqTerminologyDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 术语名称 */
    private String term;
    /** 术语解释 */
    private String explanation;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
