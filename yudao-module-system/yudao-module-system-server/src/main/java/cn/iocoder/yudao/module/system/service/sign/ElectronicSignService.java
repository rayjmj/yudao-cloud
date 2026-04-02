package cn.iocoder.yudao.module.system.service.sign;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.system.dal.dataobject.sign.ElectronicSignRecordDO;

/**
 * 电子签署记录 Service 接口
 */
public interface ElectronicSignService {

    /**
     * 创建签署流程
     *
     * @param bizType 业务类型
     * @param bizId 业务ID
     * @param documentUrl 待签文件URL
     * @return 签署记录编号
     */
    Long createSignFlow(String bizType, Long bizId, String documentUrl);

    /**
     * 创建签署记录（完整字段）
     *
     * @param record 签署记录
     * @return 签署记录编号
     */
    Long createSignRecord(ElectronicSignRecordDO record);

    /**
     * 更新签署记录
     *
     * @param record 签署记录
     */
    void updateSignRecord(ElectronicSignRecordDO record);

    /**
     * 签署文档（状态变为签署中）
     *
     * @param id 签署记录编号
     * @param userId 签署人用户ID
     */
    void signDocument(Long id, Long userId);

    /**
     * 完成签署（第三方回调或手动完成）
     *
     * @param id 签署记录编号
     * @param signedUrl 签署完成后的文件URL
     */
    void completeSign(Long id, String signedUrl);

    /**
     * 获得签署记录
     *
     * @param id 编号
     * @return 签署记录
     */
    ElectronicSignRecordDO getSignRecord(Long id);

    /**
     * 根据业务类型和业务ID获得签署记录
     *
     * @param bizType 业务类型
     * @param bizId 业务ID
     * @return 签署记录
     */
    ElectronicSignRecordDO getSignRecordByBiz(String bizType, Long bizId);

    /**
     * 获得签署记录分页
     *
     * @param pageParam 分页参数
     * @param bizType 业务类型（可选）
     * @param status 状态（可选）
     * @return 签署记录分页
     */
    PageResult<ElectronicSignRecordDO> getSignRecordPage(PageParam pageParam, String bizType, Integer status);

    /**
     * 撤回签署
     *
     * @param id 签署记录编号
     */
    void cancelSign(Long id);

    /**
     * 拒签（签署方拒绝签署）
     *
     * @param id 签署记录编号
     */
    void rejectSign(Long id);

    /**
     * 根据第三方流程ID获得签署记录
     *
     * @param flowId 第三方签署流程ID
     * @return 签署记录
     */
    ElectronicSignRecordDO getSignRecordByFlowId(String flowId);

    /**
     * 删除签署记录
     *
     * @param id 签署记录编号
     */
    void deleteSignRecord(Long id);
}
