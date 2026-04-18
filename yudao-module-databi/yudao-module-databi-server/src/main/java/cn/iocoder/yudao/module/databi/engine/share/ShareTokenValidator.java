package cn.iocoder.yudao.module.databi.engine.share;

import cn.iocoder.yudao.module.databi.dal.dataobject.share.ShareLinkDO;
import cn.iocoder.yudao.module.databi.dal.mysql.share.ShareLinkMapper;
import cn.iocoder.yudao.module.databi.enums.ErrorCodeConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * DataBI 分享令牌校验器
 * <p>
 * 验证分享链接的令牌、过期时间和密码。
 *
 * @author DataBI
 */
@Component
@Slf4j
public class ShareTokenValidator {

    private final ShareLinkMapper shareLinkMapper;

    public ShareTokenValidator(ShareLinkMapper shareLinkMapper) {
        this.shareLinkMapper = shareLinkMapper;
    }

    /**
     * 验证分享令牌
     *
     * @param token    分享令牌
     * @param password 访问密码（可为 null）
     * @return 验证通过的分享链接 DO
     * @throws cn.iocoder.yudao.framework.common.exception.ServiceException 验证失败时抛出
     */
    public ShareLinkDO validate(String token, String password) {
        if (token == null || token.isBlank()) {
            throw exception(ErrorCodeConstants.SHARE_LINK_NOT_EXISTS);
        }

        // 1. 查找分享链接
        ShareLinkDO shareLink = shareLinkMapper.selectOne(
                new LambdaQueryWrapper<ShareLinkDO>()
                        .eq(ShareLinkDO::getToken, token));
        if (shareLink == null) {
            throw exception(ErrorCodeConstants.SHARE_LINK_NOT_EXISTS);
        }

        // 2. 检查是否启用
        if (!Boolean.TRUE.equals(shareLink.getEnabled())) {
            throw exception(ErrorCodeConstants.SHARE_LINK_DISABLED);
        }

        // 3. 检查是否过期
        if (shareLink.getExpireTime() != null && shareLink.getExpireTime().isBefore(LocalDateTime.now())) {
            throw exception(ErrorCodeConstants.SHARE_LINK_EXPIRED);
        }

        // 4. 检查密码（如果设置了密码）
        if (shareLink.getPassword() != null && !shareLink.getPassword().isBlank()) {
            if (password == null || !Objects.equals(shareLink.getPassword(), password)) {
                throw exception(ErrorCodeConstants.SHARE_LINK_PASSWORD_WRONG);
            }
        }

        log.debug("[DataBI] 分享令牌验证通过: token={}, resourceType={}, resourceId={}",
                token, shareLink.getResourceType(), shareLink.getResourceId());
        return shareLink;
    }

}
