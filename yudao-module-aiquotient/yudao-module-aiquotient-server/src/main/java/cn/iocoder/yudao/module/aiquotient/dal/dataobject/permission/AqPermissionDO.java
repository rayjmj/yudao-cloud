package cn.iocoder.yudao.module.aiquotient.dal.dataobject.permission;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 权限规则 DO
 */
@TableName("aq_permission")
@KeySequence("aq_permission_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqPermissionDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 数据源编号 */
    private Long datasourceId;
    /** 权限名称 */
    private String name;
    /** 权限类型: 0=行权限 1=列权限 */
    private Integer type;
    /** 表名 */
    private String tableName;
    /** 过滤表达式 */
    private String filterExpr;
    /** 用户编号列表(逗号分隔) */
    private String userIds;
    /** 状态: 0=启用 1=禁用 */
    private Integer status;

}
