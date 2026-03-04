package cn.iocoder.yudao.module.system.service.dataease.impl;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.exception.ServiceException;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.system.controller.admin.dataease.vo.DataEaseEmbedTokenRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.permission.MenuDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.framework.dataease.config.DataEaseProperties;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEmbedConfigService;
import cn.iocoder.yudao.module.system.service.dataease.DataEaseEmbedService;
import cn.iocoder.yudao.module.system.service.permission.MenuService;
import cn.iocoder.yudao.module.system.service.permission.PermissionService;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception0;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.DATAEASE_EMBED_FORBIDDEN;
import static cn.iocoder.yudao.module.system.enums.ErrorCodeConstants.DATAEASE_EMBED_NOT_CONFIGURED;

/**
 * DataEase 嵌入式 Token 实现
 * <p>
 * 按 DataEase 文档生成 JWT：claims 含 account、appId，HMAC256(appSecret) 签名
 */
@Service
@Slf4j
public class DataEaseEmbedServiceImpl implements DataEaseEmbedService {

    /** 匹配 dvId 或 dvid（兼容历史错误拼写） */
    private static final Pattern DV_ID_PATTERN = Pattern.compile("[?&](?:dvId|dvid)=([^&]+)");

    @Resource
    private DataEaseProperties dataEaseProperties;
    @Resource
    private AdminUserService adminUserService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private MenuService menuService;

    @Resource
    private DataEaseEmbedConfigService embedConfigService;

    @Override
    public DataEaseEmbedTokenRespVO getEmbedToken(String dvId, String busiFlag) {
        log.info("[DataEaseEmbed] getEmbedToken 进入 dvId={} busiFlag={}", dvId, busiFlag);
        try {
            if (StrUtil.isBlank(dvId)) {
                throw exception0(DATAEASE_EMBED_NOT_CONFIGURED.getCode(), "dvId 不能为空");
            }
            String[] config = embedConfigService.getConfigForToken();
            if (config == null) {
                throw exception0(DATAEASE_EMBED_NOT_CONFIGURED.getCode(),
                        "嵌入式 Token 未配置：请在「BI 管理 → 访问配置」中填写 app-id 和 app-secret（来自 DataEase 系统设置 → 嵌入式管理）");
            }
            Long userId = SecurityFrameworkUtils.getLoginUserId();
            AdminUserDO user = adminUserService.getUser(userId);
            if (user == null) {
                throw exception0(DATAEASE_EMBED_NOT_CONFIGURED.getCode(), "当前用户不存在");
            }

            Set<String> allowedDvIds = getAllowedEmbedDvIds(userId);
            if (!allowedDvIds.isEmpty() && !allowedDvIds.contains(dvId)) {
                throw exception(DATAEASE_EMBED_FORBIDDEN);
            }

            String account = StrUtil.blankToDefault(user.getUsername(), "admin");
            String appId = config[0];
            String appSecret = config[1];
            String chartViewPath = config[2];
            // DataEase 使用 hash 路由，path 须含 #。若配置为 /chart-view，则规范为 /#/chart-view
            if (StrUtil.isNotBlank(chartViewPath) && !chartViewPath.contains("#")) {
                String p = chartViewPath.trim().replaceAll("^/+", "");
                chartViewPath = p.isEmpty() ? "/#/chart-view" : "/#/" + p;
            }

            Algorithm algorithm = Algorithm.HMAC256(appSecret);
            String token = JWT.create()
                    .withClaim("account", account)
                    .withClaim("appId", appId)
                    .withIssuedAt(new Date())
                    .sign(algorithm);

            // 官网推荐：仪表板与数据大屏均使用 chart-view，dvId/busiFlag 通过 postMessage 传递
            var embed = dataEaseProperties.getEmbed();
            String embedBase = embed != null && StrUtil.isNotBlank(embed.getBaseUrl())
                    ? embed.getBaseUrl() : dataEaseProperties.getBaseUrl();
            String baseUrl = StrUtil.trimToEmpty(embedBase).replaceAll("/+$", "");
            String path = chartViewPath;
            if (!path.startsWith("/")) path = "/" + path;
            String embedUrl = baseUrl + path;

            DataEaseEmbedTokenRespVO vo = new DataEaseEmbedTokenRespVO();
            vo.setEmbeddedToken(token);
            vo.setEmbedUrl(embedUrl);
            log.debug("[DataEaseEmbed] getEmbedToken userId={}, dvId={}, busiFlag={}", userId, dvId, busiFlag);
            return vo;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("[DataEaseEmbed] getEmbedToken 异常 dvId={} busiFlag={}", dvId, busiFlag, e);
            throw exception0(DATAEASE_EMBED_NOT_CONFIGURED.getCode(),
                    "获取嵌入 Token 失败: " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }

    /**
     * 从当前用户菜单中解析出包含 /dataease/embed?dvId= 的 path，提取 dvId 集合。
     * 若用户无任何 DataEase embed 菜单，返回空集合（调用方视为不做权限校验）。
     */
    private Set<String> getAllowedEmbedDvIds(Long userId) {
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return Set.of();
        }
        Set<Long> menuIds = permissionService.getRoleMenuListByRoleId(roleIds);
        if (menuIds == null || menuIds.isEmpty()) {
            return Set.of();
        }
        List<MenuDO> menus = menuService.getMenuList(menuIds);
        menus = menuService.filterDisableMenus(menus);
        Set<String> dvIds = new HashSet<>();
        for (MenuDO menu : menus) {
            if (menu == null) continue;
            String path = menu.getPath();
            if (path == null) continue;
            // 兼容拼写 dataeese，与前端 redirect 一致
            if (!path.contains("/dataease/embed") && !path.contains("/dataeese/embed")) {
                continue;
            }
            Matcher matcher = DV_ID_PATTERN.matcher(path);
            while (matcher.find()) {
                dvIds.add(matcher.group(1));
            }
        }
        return dvIds;
    }
}
