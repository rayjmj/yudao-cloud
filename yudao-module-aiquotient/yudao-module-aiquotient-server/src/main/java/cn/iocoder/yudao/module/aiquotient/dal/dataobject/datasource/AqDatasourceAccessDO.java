package cn.iocoder.yudao.module.aiquotient.dal.dataobject.datasource;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

@TableName("aq_datasource_access")
@KeySequence("aq_datasource_access_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqDatasourceAccessDO extends BaseDO {

    @TableId
    private Long id;
    private Long datasourceId;
    /** 授权主体类型: 0=全部用户 1=指定用户 2=指定角色 3=指定部门 */
    private Integer subjectType;
    /** 授权主体ID列表(逗号分隔) */
    private String subjectIds;

}
