package cn.iocoder.yudao.module.databi.dal.dataobject.font;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * DataBI 自定义字体 DO
 *
 * @author DataBI
 */
@TableName(value = "databi_custom_font", autoResultMap = true)
@KeySequence("databi_custom_font_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomFontDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 字体名称
     */
    private String name;
    /**
     * 字体族名称
     */
    private String fontFamily;
    /**
     * 文件地址
     */
    private String fileUrl;
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    /**
     * 状态
     */
    private Integer status;

}
