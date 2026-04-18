package cn.iocoder.yudao.module.databi.service.share;

import cn.iocoder.yudao.module.databi.dal.dataobject.dashboard.DashboardDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.screen.ScreenDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareInternalDO;
import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareLinkDO;
import cn.iocoder.yudao.module.databi.dal.mysql.share.ShareInternalMapper;
import cn.iocoder.yudao.module.databi.dal.mysql.share.ShareLinkMapper;
import cn.iocoder.yudao.module.databi.engine.share.ShareTokenValidator;
import cn.iocoder.yudao.module.databi.enums.ResourceTypeEnum;
import cn.iocoder.yudao.module.databi.service.dashboard.DashboardService;
import cn.iocoder.yudao.module.databi.service.screen.ScreenService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants.*;

/**
 * DataBI 分享 Service 实现类
 *
 * @author DataBI
 */
@Service
@Validated
@RequiredArgsConstructor
@Slf4j
public class ShareServiceImpl implements ShareService {

    private final ShareLinkMapper shareLinkMapper;
    private final ShareInternalMapper shareInternalMapper;
    private final ShareTokenValidator shareTokenValidator;
    private final DashboardService dashboardService;
    private final ScreenService screenService;

    @Override
    public Long createShareLink(ShareLinkDO shareLink) {
        // 自动生成分享令牌
        if (shareLink.getToken() == null) {
            shareLink.setToken(UUID.randomUUID().toString().replace("-", ""));
        }
        // 默认启用
        if (shareLink.getEnabled() == null) {
            shareLink.setEnabled(true);
        }
        // 插入
        shareLinkMapper.insert(shareLink);
        return shareLink.getId();
    }

    @Override
    public void updateShareLink(ShareLinkDO shareLink) {
        // 校验存在
        validateShareLinkExists(shareLink.getId());
        // 更新
        shareLinkMapper.updateById(shareLink);
    }

    @Override
    public void deleteShareLink(Long id) {
        // 校验存在
        validateShareLinkExists(id);
        // 删除
        shareLinkMapper.deleteById(id);
    }

    @Override
    public List<ShareLinkDO> getShareLinkList(Integer resourceType, Long resourceId) {
        return shareLinkMapper.selectList(new LambdaQueryWrapper<ShareLinkDO>()
                .eq(ShareLinkDO::getResourceType, resourceType)
                .eq(ShareLinkDO::getResourceId, resourceId)
                .orderByDesc(ShareLinkDO::getId));
    }

    @Override
    public Map<String, Object> publicAccess(String token, String password) {
        // 通过 ShareTokenValidator 校验令牌
        ShareLinkDO shareLink = shareTokenValidator.validate(token, password);

        // 根据资源类型获取资源数据
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resourceType", shareLink.getResourceType());
        result.put("resourceId", shareLink.getResourceId());

        if (ResourceTypeEnum.DASHBOARD.getType().equals(shareLink.getResourceType())) {
            Map<String, Object> detail = dashboardService.getDetail(shareLink.getResourceId());
            result.put("data", detail);
        } else if (ResourceTypeEnum.SCREEN.getType().equals(shareLink.getResourceType())) {
            Map<String, Object> detail = screenService.getDetail(shareLink.getResourceId());
            result.put("data", detail);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveInternalShareBatch(List<ShareInternalDO> shares) {
        if (shares == null || shares.isEmpty()) {
            return;
        }
        // 按资源清除旧的内部分享
        ShareInternalDO first = shares.get(0);
        shareInternalMapper.delete(new LambdaQueryWrapper<ShareInternalDO>()
                .eq(ShareInternalDO::getResourceType, first.getResourceType())
                .eq(ShareInternalDO::getResourceId, first.getResourceId()));
        // 批量插入
        for (ShareInternalDO share : shares) {
            shareInternalMapper.insert(share);
        }
    }

    @Override
    public List<ShareInternalDO> getInternalShares(Integer resourceType, Long resourceId) {
        return shareInternalMapper.selectList(new LambdaQueryWrapper<ShareInternalDO>()
                .eq(ShareInternalDO::getResourceType, resourceType)
                .eq(ShareInternalDO::getResourceId, resourceId)
                .orderByDesc(ShareInternalDO::getId));
    }

    @Override
    public void deleteInternalShare(Long id) {
        // 校验存在
        ShareInternalDO existing = shareInternalMapper.selectById(id);
        if (existing == null) {
            throw exception(SHARE_INTERNAL_NOT_EXISTS);
        }
        // 删除
        shareInternalMapper.deleteById(id);
    }

    // ========== 校验方法 ==========

    private void validateShareLinkExists(Long id) {
        if (shareLinkMapper.selectById(id) == null) {
            throw exception(SHARE_LINK_NOT_EXISTS);
        }
    }

}
