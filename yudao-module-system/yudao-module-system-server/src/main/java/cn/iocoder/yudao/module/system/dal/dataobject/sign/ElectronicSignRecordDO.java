package cn.iocoder.yudao.module.system.dal.dataobject.sign;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 电子签署记录 DO
 *
 * @author yudao
 */
@TableName("sys_electronic_sign_record")
@KeySequence("sys_electronic_sign_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElectronicSignRecordDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 业务类型：contract/filing/purchase_contract
     */
    private String bizType;

    /**
     * 业务ID
     */
    private Long bizId;

    /**
     * 签章服务商：esign/fadada/bestsign
     */
    private String provider;

    /**
     * 第三方签署流程ID
     */
    private String flowId;

    /**
     * 待签文件URL
     */
    private String documentUrl;

    /**
     * 签署完成文件URL
     */
    private String signedUrl;

    /**
     * 签署方信息（JSON数组）
     */
    private String signers;

    /**
     * 状态
     * 0-待签署 1-签署中 2-已完成 3-已拒签 4-已撤回
     */
    private Integer status;

    /**
     * 签署完成时间
     */
    private LocalDateTime completeTime;

}
