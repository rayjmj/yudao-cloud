package cn.iocoder.yudao.module.aiquotient.dal.dataobject.setting;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 智能问数 系统设置 DO
 */
@TableName("aq_setting")
@KeySequence("aq_setting_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqSettingDO extends BaseDO {

    /** 编号 */
    @TableId
    private Long id;
    /** 设置键 */
    private String settingKey;
    /** 设置值 */
    private String settingValue;
    /** 描述 */
    private String description;

}
