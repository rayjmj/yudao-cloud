package cn.iocoder.yudao.module.aiquotient.dal.dataobject.training;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 自定义提示词 DO
 */
@TableName("aq_custom_prompt")
@KeySequence("aq_custom_prompt_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqCustomPromptDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 提示词名称 */
    private String name;
    /** 提示词内容 */
    private String content;
    /** 类型: 0=SQL生成 1=数据分析 2=数据预测 */
    private Integer type;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
