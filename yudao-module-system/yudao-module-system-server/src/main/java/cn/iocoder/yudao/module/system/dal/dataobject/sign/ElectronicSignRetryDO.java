package cn.iocoder.yudao.module.system.dal.dataobject.sign;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

@TableName("system_electronic_sign_retry")
@KeySequence("system_electronic_sign_retry_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicSignRetryDO extends BaseDO {

    @TableId
    private Long id;
    private Long signRecordId;
    private String bizType;
    private Long bizId;
    private Integer retryCount;
    private Integer maxRetry;
    private Integer status;
    private String errorMsg;
    private LocalDateTime nextRetryTime;

}
