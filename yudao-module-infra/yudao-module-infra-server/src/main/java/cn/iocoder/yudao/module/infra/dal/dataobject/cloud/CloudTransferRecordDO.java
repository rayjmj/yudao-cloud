package cn.iocoder.yudao.module.infra.dal.dataobject.cloud;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 云盘传输记录 DO
 */
@TableName("infra_cloud_transfer_record")
@KeySequence("infra_cloud_transfer_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudTransferRecordDO extends BaseDO {

    /**
     * 编号
     */
    private Long id;

    /**
     * 传输类型：1-下载 2-上传
     */
    private Integer type;

    /**
     * 云盘文件ID
     */
    private Long fileId;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 状态：1-进行中 2-成功 3-失败
     */
    private Integer status;

    /**
     * 错误信息
     */
    private String errorMsg;

}
