package cn.iocoder.yudao.module.aiquotient.dal.dataobject.view;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 虚拟视图 DO
 * <p>
 * 预定义 SQL 作为数据源，不直接暴露真实表，提供安全的数据沙箱能力。
 * 在 M-Schema 中作为虚拟表参与 NL2SQL。
 * </p>
 */
@TableName("aq_view")
@KeySequence("aq_view_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqViewDO extends BaseDO {

    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 虚拟视图名称（在 M-Schema 中显示的表名） */
    private String viewName;
    /** 视图注释/描述 */
    private String viewComment;
    /** 预定义 SQL（SELECT 语句，定义视图的数据逻辑） */
    private String viewSql;
    /** 列定义 JSON: [{"name":"col1","type":"varchar","comment":"说明"},...]  */
    private String columns;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
