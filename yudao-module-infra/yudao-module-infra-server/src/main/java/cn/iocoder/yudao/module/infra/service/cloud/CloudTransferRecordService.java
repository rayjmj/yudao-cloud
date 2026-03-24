package cn.iocoder.yudao.module.infra.service.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordCreateReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.transfer.CloudTransferRecordPageReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudTransferRecordDO;

import java.util.List;

/**
 * 云盘传输记录 Service 接口
 */
public interface CloudTransferRecordService {

    /**
     * 创建传输记录
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createTransferRecord(CloudTransferRecordCreateReqVO createReqVO);

    /**
     * 获得当前用户的传输记录分页
     *
     * @param pageReqVO 分页查询
     * @param userId    当前用户ID
     * @return 传输记录分页
     */
    PageResult<CloudTransferRecordDO> getTransferRecordPage(CloudTransferRecordPageReqVO pageReqVO, Long userId);

    /**
     * 清空当前用户的传输记录
     *
     * @param userId 当前用户ID
     * @param type   传输类型（null=全部, 1=下载, 2=上传）
     */
    void clearTransferRecords(Long userId, Integer type);

    /**
     * 删除指定传输记录（仅能删除自己的）
     *
     * @param userId 当前用户ID
     * @param ids    记录ID列表
     */
    void deleteTransferRecords(Long userId, List<Long> ids);

}
