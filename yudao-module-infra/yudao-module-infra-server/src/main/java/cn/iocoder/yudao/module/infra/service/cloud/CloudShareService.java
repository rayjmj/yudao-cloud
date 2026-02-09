package cn.iocoder.yudao.module.infra.service.cloud;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.CloudSharePageReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.CloudShareSaveReqVO;
import cn.iocoder.yudao.module.infra.controller.admin.cloud.vo.share.CloudShareUpdateReqVO;
import cn.iocoder.yudao.module.infra.dal.dataobject.cloud.CloudShareDO;

import java.util.List;

/**
 * 云盘分享 Service 接口
 */
public interface CloudShareService {

    /**
     * 创建分享
     *
     * @param createReqVO 创建信息
     * @param userId      当前用户ID
     * @return 编号
     */
    Long createShare(CloudShareSaveReqVO createReqVO, Long userId);

    /**
     * 更新分享
     *
     * @param updateReqVO 更新信息
     */
    void updateShare(CloudShareSaveReqVO updateReqVO);

    /**
     * 更新分享设置（密码、有效期等）
     *
     * @param updateReqVO 更新信息
     */
    void updateShareSettings(CloudShareUpdateReqVO updateReqVO);

    /**
     * 取消分享
     *
     * @param id 编号
     */
    void cancelShare(Long id);

    /**
     * 批量取消分享
     *
     * @param ids 编号列表
     */
    void cancelShareList(List<Long> ids);

    /**
     * 删除分享
     *
     * @param id 编号
     */
    void deleteShare(Long id);

    /**
     * 获得分享
     *
     * @param id 编号
     * @return 分享信息
     */
    CloudShareDO getShare(Long id);

    /**
     * 根据分享码获得分享
     *
     * @param shareCode 分享码
     * @return 分享信息
     */
    CloudShareDO getShareByCode(String shareCode);

    /**
     * 获得用户的分享列表
     *
     * @param userId 用户ID
     * @return 分享列表
     */
    List<CloudShareDO> getSharesByUser(Long userId);

    /**
     * 分页查询分享
     *
     * @param pageReqVO 分页条件
     * @param userId    用户ID
     * @return 分享分页
     */
    PageResult<CloudShareDO> getSharePage(CloudSharePageReqVO pageReqVO, Long userId);

    /**
     * 验证分享访问权限
     *
     * @param shareCode 分享码
     * @param password  提取码
     * @return 分享信息
     */
    CloudShareDO validateShareAccess(String shareCode, String password);

    /**
     * 增加分享查看次数
     *
     * @param id 分享ID
     */
    void incrementViewCount(Long id);

    /**
     * 增加分享下载次数
     *
     * @param id 分享ID
     */
    void incrementDownloadCount(Long id);

    /**
     * 检查分享是否有效（检查过期、下载次数等）
     *
     * @param share 分享信息
     * @return 是否有效
     */
    boolean isShareValid(CloudShareDO share);

    /**
     * 更新过期的分享状态
     */
    void updateExpiredShares();

    /**
     * 生成分享码
     *
     * @return 分享码
     */
    String generateShareCode();

    /**
     * 刷新分享码
     *
     * @param id 分享ID
     * @return 更新后的分享信息
     */
    CloudShareDO refreshShareCode(Long id);

    /**
     * 获取分享文件的下载URL
     *
     * @param shareCode 分享码
     * @param fileId    文件ID（可选，如果分享的是文件夹则指定要下载的文件）
     * @return 下载URL
     */
    String getShareDownloadUrl(String shareCode, Long fileId);

    /**
     * 验证分享访问权限（带用户权限检查）
     *
     * @param shareCode 分享码
     * @param userId    当前用户ID
     * @return 分享信息
     */
    CloudShareDO validateShareAccessWithPermission(String shareCode, Long userId);

    /**
     * 获取分享文件的下载URL（带用户权限检查）
     *
     * @param shareCode 分享码
     * @param fileId    文件ID
     * @param userId    当前用户ID
     * @return 下载URL
     */
    String getShareDownloadUrlWithPermission(String shareCode, Long fileId, Long userId);

}
