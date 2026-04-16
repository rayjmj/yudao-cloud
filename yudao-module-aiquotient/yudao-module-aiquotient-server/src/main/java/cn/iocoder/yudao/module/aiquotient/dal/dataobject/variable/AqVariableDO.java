package cn.iocoder.yudao.module.aiquotient.dal.dataobject.variable;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 变量 DO
 */
@TableName("aq_variable")
@KeySequence("aq_variable_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqVariableDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 变量名称 */
    private String name;
    /** 类型: 0=静态值 1=API获取 */
    private Integer type;
    /** 静态值 */
    private String staticValue;
    /** API地址 */
    private String apiUrl;
    /** API请求方法 */
    private String apiMethod;
    /** API请求头(JSON) */
    private String apiHeaders;
    /** API请求体(JSON) */
    private String apiBody;
    /** 值提取路径(JSONPath) */
    private String valuePath;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
