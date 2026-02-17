package cn.iocoder.yudao.module.system.dal.dataobject.agreement;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统协议 DO
 */
@TableName("system_agreement")
@KeySequence("system_agreement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class AgreementDO extends BaseDO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 协议类型（software_agreement 软件许可及服务协议，privacy_policy 隐私政策）
     */
    private String type;
    /**
     * 协议标题
     */
    private String title;
    /**
     * 协议内容（支持富文本 HTML）
     */
    private String content;
    /**
     * 版本号
     */
    private String version;
}
