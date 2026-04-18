package cn.iocoder.yudao.module.databi.service.share;

import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareInternalDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareLinkDO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * DataBI 分享 Service 接口
 *
 * @author DataBI
 */
public interface ShareService {

    /**
     * 创建分享链接
     *
     * @param shareLink 分享链接信息
     * @return 编号
     */
    Long createShareLink(@Valid ShareLinkDO shareLink);

    /**
     * 更新分享链接
     *
     * @param shareLink 更新信息
     */
    void updateShareLink(@Valid ShareLinkDO shareLink);

    /**
     * 删除分享链接
     *
     * @param id 编号
     */
    void deleteShareLink(Long id);

    /**
     * 获得指定资源的分享链接列表
     *
     * @param resourceType 资源类型
     * @param resourceId 资源编号
     * @return 分享链接列表
     */
    List<ShareLinkDO> getShareLinkList(Integer resourceType, Long resourceId);

    /**
     * 公开访问分享资源（通过令牌和密码）
     *
     * @param token 分享令牌
     * @param password 访问密码（可为空）
     * @return 资源数据
     */
    Map<String, Object> publicAccess(String token, String password);

    /**
     * 批量保存内部分享记录
     *
     * @param shares 内部分享列表
     */
    void saveInternalShareBatch(List<ShareInternalDO> shares);

    /**
     * 获得指定资源的内部分享列表
     *
     * @param resourceType 资源类型
     * @param resourceId 资源编号
     * @return 内部分享列表
     */
    List<ShareInternalDO> getInternalShares(Integer resourceType, Long resourceId);

    /**
     * 删除内部分享
     *
     * @param id 内部分享编号
     */
    void deleteInternalShare(Long id);

}
