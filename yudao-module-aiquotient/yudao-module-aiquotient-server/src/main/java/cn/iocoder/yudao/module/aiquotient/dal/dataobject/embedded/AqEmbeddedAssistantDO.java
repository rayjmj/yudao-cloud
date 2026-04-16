package cn.iocoder.yudao.module.aiquotient.dal.dataobject.embedded;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 嵌入式助手 DO
 */
@TableName("aq_embedded_assistant")
@KeySequence("aq_embedded_assistant_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqEmbeddedAssistantDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 助手名称 */
    private String name;
    /** 数据源编号 */
    private Long datasourceId;
    /** 模型编号 */
    private Long modelId;
    /** 允许域名(逗号分隔) */
    private String domains;
    /** 欢迎语 */
    private String welcomeMsg;
    /** Logo地址 */
    private String logoUrl;
    /** 主题色 */
    private String themeColor;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
