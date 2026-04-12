package cn.iocoder.yudao.module.system.dal.dataobject.hr;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 简历标签 DO
 */
@TableName("hr_tag")
@KeySequence("hr_tag_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrTagDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 标签名称 */
    private String name;
    /** 标签颜色 */
    private String color;
    /** 排序 */
    private Integer sort;

}
