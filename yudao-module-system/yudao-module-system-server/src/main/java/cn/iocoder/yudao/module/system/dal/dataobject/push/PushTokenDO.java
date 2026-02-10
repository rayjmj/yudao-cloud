package cn.iocoder.yudao.module.system.dal.dataobject.push;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * App 推送 Token DO
 *
 * @author Itabashi
 */
@TableName(value = "system_push_token")
@KeySequence("system_push_token_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushTokenDO extends BaseDO {

    @TableId
    private Long id;
    /** 用户编号 */
    private Long userId;
    /** 用户类型 */
    private Integer userType;
    /** 平台：ios=Expo，android=阿里云 */
    private String platform;
    /** 推送 Token（iOS 为 ExponentPushToken[xxx]，Android 为阿里云 DeviceId） */
    private String token;
}
