package cn.iocoder.yudao.module.system.service.rocketchat;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatInitRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatDmRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupUserSettingsRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupUserSettingsSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatProxyReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatTokenRespVO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatGroupAnnouncementDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatGroupDisplayNameDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatGroupUserSettingsDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatHiddenRoomsDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatRecallPlaceholdersDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatRecallRecordDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatUserDraftsDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatUserDO;
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatVoiceDurationDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatGroupAnnouncementMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatGroupDisplayNameMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatRecallRecordMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatGroupUserSettingsMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatHiddenRoomsMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatRecallPlaceholdersMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatUserDraftsMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatUserMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatVoiceDurationMapper;
import cn.iocoder.yudao.module.system.dal.mysql.push.UserPushPreferencesMapper;
import cn.iocoder.yudao.module.system.dal.dataobject.push.UserPushPreferencesDO;
import cn.iocoder.yudao.module.system.framework.rocketchat.config.RocketChatProperties;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;

import static cn.iocoder.yudao.framework.common.util.json.JsonUtils.toJsonString;

/**
 * Rocket.Chat 集成 Service 实现
 *
 * @author yudao
 */
@Service
@Slf4j
public class RocketChatServiceImpl implements RocketChatService {

    private static final String RC_USERNAME_PREFIX = "yu_";
    private static final int RC_PASSWORD_MIN_LENGTH = 8;
    /** Token 缓存 TTL（分钟），减少 login 调用，避免 RC 429 限流 */
    private static final long TOKEN_CACHE_MINUTES = 50;

    /** 群组 roomId -> 展示名（创建时用户输入或默认「群聊」），会话列表用 */
    private final Map<String, String> groupDisplayNameCache = new ConcurrentHashMap<>();
    /** 群成员缓存（roomId -> 结果+时间），TTL 5 分钟，减少 groups.members 调用避免 429 */
    private static final long GROUP_MEMBERS_CACHE_MINUTES = 5;
    private final Map<String, CachedGroupMembers> groupMembersCache = new ConcurrentHashMap<>();
    /** 会话列表缓存（key: baseUrl:userId:userType），TTL 2 分钟 */
    private static final long SUBSCRIPTIONS_CACHE_MINUTES = 2;
    private final Map<String, CachedSubscriptions> subscriptionsCache = new ConcurrentHashMap<>();
    /** 房间最后消息缓存（roomId -> msg+ts），TTL 2 分钟，RC subscriptions.get 不包含 lastMessage 需单独拉取 */
    private static final long LAST_MSG_CACHE_MINUTES = 2;
    private final Map<String, CachedLastMessage> lastMessageCache = new ConcurrentHashMap<>();
    /** 管理员登录结果缓存 */
    private volatile RcLoginResult cachedAdminLogin;
    private volatile long cachedAdminLoginTs;
    private volatile String cachedAdminLoginKey;
    /** 用户 Token 缓存（key: baseUrl:yudaoUserId:userType），避免并发时多次 login 触发 429 */
    private final Map<String, CachedUserToken> userTokenCache = new ConcurrentHashMap<>();
    /** 已读回执缓存（messageId -> 结果），TTL 45 秒，避免反复进入聊天触发 RC 429 */
    private static final long READ_RECEIPTS_CACHE_SECONDS = 45;
    private final Map<String, CachedReadReceipts> readReceiptsCache = new ConcurrentHashMap<>();
    /** RC 代理并发限流：最多 3 个并发请求，避免预取/多 tab 打爆 RC 429 */
    private final Semaphore proxySemaphore = new Semaphore(3);
    /** history 接口短缓存（roomId -> 结果+时间），TTL 2 分钟，减轻多用户时 RC 429 */
    private static final long HISTORY_CACHE_SECONDS = 120;
    private final Map<String, CachedProxyResult> historyProxyCache = new ConcurrentHashMap<>();

    @Resource
    private RocketChatProperties rocketChatProperties;
    @Resource
    private RocketChatUserMapper rocketChatUserMapper;
    @Resource
    private RocketChatGroupDisplayNameMapper rocketChatGroupDisplayNameMapper;
    @Resource
    private RocketChatGroupUserSettingsMapper rocketChatGroupUserSettingsMapper;
    @Resource
    private RocketChatGroupAnnouncementMapper rocketChatGroupAnnouncementMapper;
    @Resource
    private RocketChatRecallRecordMapper rocketChatRecallRecordMapper;
    @Resource
    private RocketChatHiddenRoomsMapper rocketChatHiddenRoomsMapper;
    @Resource
    private RocketChatUserDraftsMapper rocketChatUserDraftsMapper;
    @Resource
    private RocketChatRecallPlaceholdersMapper rocketChatRecallPlaceholdersMapper;
    @Resource
    private RocketChatVoiceDurationMapper rocketChatVoiceDurationMapper;
    @Resource
    private UserPushPreferencesMapper userPushPreferencesMapper;
    @Resource
    private AdminUserService adminUserService;
    @Resource(name = "rocketChatRestTemplate")
    private RestTemplate restTemplate;

    @Override
    public RocketChatTokenRespVO getOrCreateToken(Long yudaoUserId, Integer userType) {
        if (!checkConfig()) return null;
        String baseUrl = getBaseUrl();
        String cacheKey = baseUrl + ":" + yudaoUserId + ":" + (userType != null ? userType : 0);
        try {
            CachedUserToken cached = userTokenCache.get(cacheKey);
            if (cached != null) {
                long ageMs = System.currentTimeMillis() - cached.cachedAt;
                if (ageMs < TOKEN_CACHE_MINUTES * 60 * 1000L) {
                    RocketChatTokenRespVO vo = new RocketChatTokenRespVO();
                    vo.setAuthToken(cached.result.authToken);
                    vo.setUserId(cached.result.userId);
                    vo.setServerUrl(baseUrl);
                    return vo;
                }
                userTokenCache.remove(cacheKey);
            }
            RocketChatUserDO mapping = rocketChatUserMapper.selectByUserIdAndUserType(yudaoUserId, userType);
            String rcUsername = ensureRcUser(yudaoUserId, userType, baseUrl, mapping, true);
            if (rcUsername == null) return null;
            // 用 RC 用户登录拿 Token（密码派生，不落库）
            String derivedPassword = deriveUserPassword(yudaoUserId);
            RcLoginResult userLogin = login(baseUrl, rcUsername, derivedPassword);
            if (userLogin == null) {
                // 常见原因：RC 用户已存在但密码与派生规则不一致（secret 改过/手动改过/数据迁移）
                // 尝试用管理员重置密码后再登录，避免同一账号跨端出现“有会话/无会话”的错觉
                userLogin = tryRepairAndLogin(baseUrl, yudaoUserId, userType, rcUsername, derivedPassword, mapping);
                if (userLogin == null) {
                    log.warn("[RocketChat] 用户登录失败 rcUsername={}", rcUsername);
                    return null;
                }
            }
            userTokenCache.put(cacheKey, new CachedUserToken(userLogin, System.currentTimeMillis()));
            // getOrCreateToken 路径：新用户时复用已成功的 login token 同步推送偏好，避免 sync 内 login 失败
            if (mapping == null) {
                syncPushPreferenceForNewRcUser(yudaoUserId, userType, baseUrl, rcUsername, userLogin.authToken, userLogin.userId);
            }
            RocketChatTokenRespVO vo = new RocketChatTokenRespVO();
            vo.setAuthToken(userLogin.authToken);
            vo.setUserId(userLogin.userId);
            vo.setServerUrl(baseUrl);
            return vo;
        } catch (Exception e) {
            log.error("[RocketChat] getOrCreateToken 异常 yudaoUserId={}", yudaoUserId, e);
            return null;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getSubscriptions(Long yudaoUserId, Integer userType, boolean forceRefresh) {
        if (!checkConfig()) return List.of();
        String baseUrl = getBaseUrl();
        String cacheKey = baseUrl + ":" + yudaoUserId + ":" + (userType != null ? userType : 0);
        CachedSubscriptions cached = subscriptionsCache.get(cacheKey);
        if (!forceRefresh && cached != null) {
            long ageMs = System.currentTimeMillis() - cached.cachedAt;
            if (ageMs < SUBSCRIPTIONS_CACHE_MINUTES * 60 * 1000L) return cached.data;
            subscriptionsCache.remove(cacheKey);
        } else if (forceRefresh) {
            subscriptionsCache.remove(cacheKey);
        }
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return List.of();
        String url = baseUrl + "/api/v1/subscriptions.get";
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) return List.of();
            Map<String, Object> body = resp.getBody();
            Object list = body.get("update") != null ? body.get("update") : body.get("subscriptions");
            if (!(list instanceof List)) return List.of();
            List<Map<String, Object>> result = (List<Map<String, Object>>) list;
            result = result.stream()
                    .filter(m -> m.get("rid") != null && m.get("name") != null)
                    .filter(m -> {
                        String name = String.valueOf(m.get("name")).trim();
                        return !"GENERAL".equalsIgnoreCase(name);
                    })
                    .collect(Collectors.toList());
            enrichSubscriptionsWithLastMessage(result, tokenVo, baseUrl);
            subscriptionsCache.put(cacheKey, new CachedSubscriptions(result, System.currentTimeMillis()));
            return result;
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.warn("[RocketChat] subscriptions.get 429 限流");
            return (cached != null) ? cached.data : List.of();
        } catch (Exception e) {
            log.warn("[RocketChat] subscriptions.get 失败", e);
            return List.of();
        }
    }

    /** 单次补齐上限（主流 IM 方案）；提高至 80 确保消息列表预览正确显示，减少「暂无消息」 */
    private static final int LAST_MSG_ENRICH_LIMIT = 80;

    /** RC subscriptions.get 不包含 lastMessage，按 ts 排序后并行补齐，确保列表预览正确显示 */
    private void enrichSubscriptionsWithLastMessage(List<Map<String, Object>> subscriptions,
            RocketChatTokenRespVO tokenVo, String baseUrl) {
        if (subscriptions == null || tokenVo == null) return;
        String urlBase = baseUrl.replaceAll("/$", "");
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());

        List<Map<String, Object>> toEnrich = new ArrayList<>();
        for (Map<String, Object> sub : subscriptions) {
            String rid = (String) sub.get("rid");
            String t = (String) sub.get("t");
            if (StrUtil.isBlank(rid)) continue;

            // 1）优先使用本地 lastMessage 缓存：当客户端发送消息后通过 /notify-message-sent 上报，
            // 会把最新一条消息写入 lastMessageCache。这里若缓存仍在有效期内，则和 RC 返回的 lastMessage.ts 比较，
            // 仅当缓存更新（ts 更大或原来没有 ts）时才覆盖，确保最新一条消息能立刻反映到会话列表预览。
            CachedLastMessage cached = lastMessageCache.get(rid);
            if (cached != null) {
                long ageMs = System.currentTimeMillis() - cached.cachedAt;
                if (ageMs < LAST_MSG_CACHE_MINUTES * 60 * 1000L) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> cachedLm = cached.data;
                    Object cachedTs = cachedLm != null ? cachedLm.get("ts") : null;
                    Object existingLmObj = sub.get("lastMessage");
                    Object existingTs = null;
                    if (existingLmObj instanceof Map) {
                        existingTs = ((Map<?, ?>) existingLmObj).get("ts");
                    }
                    boolean shouldOverride;
                    if (cachedTs == null) {
                        // 没有时间戳时，如果原来也没有 ts，则用缓存覆盖；否则保留原值
                        shouldOverride = existingTs == null;
                    } else if (existingTs == null) {
                        shouldOverride = true;
                    } else {
                        String cachedStr = String.valueOf(cachedTs);
                        String existingStr = String.valueOf(existingTs);
                        shouldOverride = cachedStr.compareTo(existingStr) > 0;
                    }
                    if (shouldOverride) {
                        sub.put("lastMessage", cachedLm);
                    }
                    // 无论是否覆盖，都不再将该房间加入补齐队列
                    continue;
                }
                // 过期缓存直接丢弃，后续走 RC history 补齐
                lastMessageCache.remove(rid);
            }

            // 2）没有可用缓存时，且 lastMessage 为空，才加入补齐队列，通过 history 接口补上一条
            if (sub.get("lastMessage") == null) {
                toEnrich.add(sub);
            }
        }

        toEnrich.sort((a, b) -> {
            Object ats = a.get("ts");
            Object bts = b.get("ts");
            if (ats == null && bts == null) return 0;
            if (ats == null) return 1;
            if (bts == null) return -1;
            return String.valueOf(bts).compareTo(String.valueOf(ats));
        });

        int limit = Math.min(LAST_MSG_ENRICH_LIMIT, toEnrich.size());
        List<Map<String, Object>> batch = toEnrich.subList(0, limit);

        batch.parallelStream().forEach(sub -> {
            String rid = (String) sub.get("rid");
            String t = (String) sub.get("t");
            String path = "d".equals(t) ? "im.history" : "p".equals(t) ? "groups.history" : "channels.history";
            String url = UriComponentsBuilder.fromHttpUrl(urlBase + "/api/v1/" + path)
                    .queryParam("roomId", rid)
                    .queryParam("count", 1)
                    .queryParam("sort", toJsonString(Map.of("ts", -1)))
                    .build().toUriString();
            try {
                ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
                if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) return;
                Object msgs = resp.getBody().get("messages");
                if (!(msgs instanceof List) || ((List<?>) msgs).isEmpty()) return;
                @SuppressWarnings("unchecked")
                Map<String, Object> msg = (Map<String, Object>) ((List<?>) msgs).get(0);
                Map<String, Object> lm = new HashMap<>();
                lm.put("msg", msg.get("msg"));
                lm.put("ts", msg.get("ts"));
                lm.put("u", msg.get("u"));
                if (msg.get("t") != null) lm.put("t", msg.get("t"));
                if (msg.get("attachments") != null) lm.put("attachments", msg.get("attachments"));
                sub.put("lastMessage", lm);
                lastMessageCache.put(rid, new CachedLastMessage(lm, System.currentTimeMillis()));
            } catch (Exception e) {
                log.trace("[RocketChat] lastMessage 拉取失败 rid={}", rid, e);
            }
        });
    }

    /** 客户端发送消息后调用，更新 lastMessage 缓存并失效 subscriptions 缓存，下次列表刷新可立即展示 */
    @Override
    public void updateLastMessageCache(Long yudaoUserId, Integer userType, String roomId, String msg, Object ts) {
        updateLastMessageCache(yudaoUserId, userType, roomId, msg, ts, null);
    }

    /** 支持自定义消息类型的 lastMessage 缓存更新 */
    private void updateLastMessageCache(Long yudaoUserId, Integer userType, String roomId, String msg, Object ts, String msgType) {
        if (StrUtil.isBlank(roomId)) return;
        String preview = msg != null && msg.length() > 200 ? msg.substring(0, 200) + "…" : msg;
        Map<String, Object> lm = new HashMap<>();
        lm.put("msg", preview);
        lm.put("ts", ts);
        if (StrUtil.isNotBlank(msgType)) lm.put("t", msgType);
        lastMessageCache.put(roomId, new CachedLastMessage(lm, System.currentTimeMillis()));
        if (checkConfig()) invalidateSubscriptionsCache(getBaseUrl(), yudaoUserId, userType);
    }

    @Override
    public RocketChatInitRespVO getImInit(Long yudaoUserId, Integer userType) {
        if (!checkConfig()) return null;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return null;
        List<Map<String, Object>> subs = getSubscriptions(yudaoUserId, userType, false);
        List<String> roomIds = subs.stream()
                .map(m -> (String) m.get("rid"))
                .filter(rid -> rid != null && !rid.isEmpty())
                .collect(Collectors.toList());
        Map<String, RocketChatGroupUserSettingsRespVO> batchSettings = roomIds.isEmpty()
                ? Map.of() : getBatchUserSettings(yudaoUserId, userType, roomIds);
        List<String> groupRids = subs.stream()
                .filter(m -> "p".equals(m.get("t")) || "c".equals(m.get("t")))
                .map(m -> (String) m.get("rid"))
                .filter(rid -> rid != null && !rid.isEmpty())
                .collect(Collectors.toList());
        Map<String, String> groupNames = groupRids.isEmpty() ? Map.of() : getGroupDisplayNames(groupRids);

        RocketChatInitRespVO vo = new RocketChatInitRespVO();
        RocketChatInitRespVO.TokenInfo ti = new RocketChatInitRespVO.TokenInfo();
        ti.setAuthToken(tokenVo.getAuthToken());
        ti.setUserId(tokenVo.getUserId());
        ti.setServerUrl(tokenVo.getServerUrl());
        vo.setToken(ti);
        vo.setSubscriptions(subs);
        Map<String, RocketChatInitRespVO.RoomSettingsInfo> roomSettings = new HashMap<>();
        for (Map.Entry<String, RocketChatGroupUserSettingsRespVO> e : batchSettings.entrySet()) {
            RocketChatGroupUserSettingsRespVO s = e.getValue();
            if (s == null) continue;
            RocketChatInitRespVO.RoomSettingsInfo rsi = new RocketChatInitRespVO.RoomSettingsInfo();
            rsi.setMute(s.getMute());
            rsi.setPin(s.getPin());
            roomSettings.put(e.getKey(), rsi);
        }
        vo.setRoomSettings(roomSettings);
        vo.setGroupDisplayNames(groupNames);
        return vo;
    }

    private void invalidateSubscriptionsCache(String baseUrl, Long yudaoUserId, Integer userType) {
        String cacheKey = baseUrl + ":" + yudaoUserId + ":" + (userType != null ? userType : 0);
        subscriptionsCache.remove(cacheKey);
    }

    @Override
    public RocketChatDmRespVO createDm(Long currentUserId, Long targetUserId, Integer userType) {
        if (!checkConfig()) return null;
        String baseUrl = getBaseUrl();
        try {
            // 1. 确保双方都有 RC 账号
            String currentRcUsername = ensureRcUser(currentUserId, userType, baseUrl);
            String targetRcUsername = ensureRcUser(targetUserId, userType, baseUrl);
            if (currentRcUsername == null || targetRcUsername == null) {
                log.warn("[RocketChat] createDm 确保用户失败: current={}, target={}", currentRcUsername, targetRcUsername);
                return null;
            }
            // 2. 当前用户登录拿 Token
            RcLoginResult currentLogin = login(baseUrl, currentRcUsername, deriveUserPassword(currentUserId));
            if (currentLogin == null) {
                log.warn("[RocketChat] createDm 当前用户登录失败 rcUsername={}", currentRcUsername);
                return null;
            }
            // 3. 调用 im.create 创建 DM 房间
            String url = baseUrl + "/api/v1/im.create";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Auth-Token", currentLogin.authToken);
            headers.set("X-User-Id", currentLogin.userId);
            HttpEntity<String> entity = new HttpEntity<>(
                    toJsonString(Map.of("username", targetRcUsername)), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Object roomObj = resp.getBody().get("room");
                if (roomObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> roomMap = (Map<String, Object>) roomObj;
                    String roomId = (String) roomMap.get("_id");
                    if (roomId != null) {
                        // 用目标用户的真实姓名作为显示名
                        AdminUserDO targetUser = adminUserService.getUser(targetUserId);
                        String displayName = targetUser != null
                                ? StrUtil.blankToDefault(targetUser.getNickname(), targetUser.getUsername())
                                : targetRcUsername;
                        invalidateSubscriptionsCache(baseUrl, currentUserId, userType);
                        RocketChatDmRespVO vo = new RocketChatDmRespVO();
                        vo.setRoomId(roomId);
                        vo.setDisplayName(displayName);
                        return vo;
                    }
                }
            }
            log.warn("[RocketChat] im.create 返回异常 resp={}", resp.getBody());
            return null;
        } catch (Exception e) {
            log.error("[RocketChat] createDm 异常 currentUserId={}, targetUserId={}", currentUserId, targetUserId, e);
            return null;
        }
    }

    @Override
    public RocketChatGroupRespVO createGroup(Long currentUserId, String groupName, List<Long> memberUserIds, Integer userType) {
        if (!checkConfig() || memberUserIds == null || memberUserIds.isEmpty()) return null;
        String baseUrl = getBaseUrl();
        try {
            // 1. 确保创建者及所有成员在 RC 中都有账号
            String currentRcUsername = ensureRcUser(currentUserId, userType, baseUrl);
            if (currentRcUsername == null) {
                log.warn("[RocketChat] createGroup 创建者 ensureRcUser 失败 currentUserId={}", currentUserId);
                return null;
            }
            List<String> memberRcUsernames = new ArrayList<>();
            for (Long memberId : memberUserIds) {
                String rcUsername = ensureRcUser(memberId, userType, baseUrl);
                if (rcUsername != null) {
                    memberRcUsernames.add(rcUsername);
                } else {
                    log.warn("[RocketChat] createGroup 成员 ensureRcUser 失败 memberUserId={}", memberId);
                }
            }
            if (memberRcUsernames.isEmpty()) {
                log.warn("[RocketChat] createGroup 无有效成员");
                return null;
            }
            // 2. 当前用户登录拿 Token
            RcLoginResult currentLogin = login(baseUrl, currentRcUsername, deriveUserPassword(currentUserId));
            if (currentLogin == null) {
                log.warn("[RocketChat] createGroup 当前用户登录失败 rcUsername={}", currentRcUsername);
                return null;
            }
            // 3. RC 要求 room name 为合法 slug（字母数字连字符），中文「群聊」等会报 error-invalid-room-name，故用英文唯一名
            String displayName = StrUtil.isNotBlank(groupName) ? groupName.trim() : "群聊";
            String rcRoomName = "g-" + currentUserId + "-" + System.currentTimeMillis();
            String url = baseUrl + "/api/v1/groups.create";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Auth-Token", currentLogin.authToken);
            headers.set("X-User-Id", currentLogin.userId);
            Map<String, Object> body = Map.of(
                    "name", rcRoomName,
                    "members", memberRcUsernames
            );
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Object groupObj = resp.getBody().get("group");
                if (groupObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> groupMap = (Map<String, Object>) groupObj;
                    String roomId = (String) groupMap.get("_id");
                    if (roomId != null) {
                        groupDisplayNameCache.put(roomId, displayName);
                        saveGroupDisplayName(roomId, displayName);
                        RocketChatGroupRespVO vo = new RocketChatGroupRespVO();
                        invalidateSubscriptionsCache(baseUrl, currentUserId, userType);
                        vo.setRoomId(roomId);
                        vo.setName(displayName);
                        log.info("[RocketChat] createGroup 成功 roomId={}, displayName={}, members={}", roomId, displayName, memberRcUsernames.size());
                        return vo;
                    }
                }
            }
            log.warn("[RocketChat] groups.create 返回异常 resp={}", resp.getBody());
            return null;
        } catch (Exception e) {
            log.error("[RocketChat] createGroup 异常 currentUserId={}, memberUserIds={}", currentUserId, memberUserIds, e);
            return null;
        }
    }

    @Override
    public Map<String, String> getGroupDisplayNames(List<String> roomIds) {
        if (roomIds == null || roomIds.isEmpty()) return Map.of();
        Map<String, String> result = new HashMap<>();
        List<String> missIds = new ArrayList<>();
        for (String rid : roomIds) {
            if (StrUtil.isBlank(rid)) continue;
            String name = groupDisplayNameCache.get(rid);
            if (name != null) {
                result.put(rid, name);
            } else {
                missIds.add(rid);
            }
        }
        if (!missIds.isEmpty()) {
            Map<String, String> fromDb = rocketChatGroupDisplayNameMapper.selectDisplayNamesByRoomIds(missIds);
            for (Map.Entry<String, String> e : fromDb.entrySet()) {
                result.put(e.getKey(), e.getValue());
                groupDisplayNameCache.put(e.getKey(), e.getValue());
            }
        }
        return result;
    }

    /** 持久化群展示名（有则 update，无则 insert） */
    private void saveGroupDisplayName(String roomId, String displayName) {
        try {
            RocketChatGroupDisplayNameDO existing = rocketChatGroupDisplayNameMapper.selectByRoomId(roomId);
            if (existing != null) {
                existing.setDisplayName(displayName);
                rocketChatGroupDisplayNameMapper.updateById(existing);
            } else {
                rocketChatGroupDisplayNameMapper.insert(RocketChatGroupDisplayNameDO.builder()
                        .roomId(roomId)
                        .displayName(displayName)
                        .build());
            }
        } catch (Exception e) {
            log.warn("[RocketChat] 保存群展示名失败 roomId={}", roomId, e);
        }
    }

    @Override
    public Object proxy(Long yudaoUserId, Integer userType, RocketChatProxyReqVO req) {
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null || StrUtil.isBlank(tokenVo.getServerUrl())) {
            return null;
        }
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String path = req.getPath().startsWith("/") ? req.getPath() : "/" + req.getPath();
        if (!path.startsWith("/api/v1")) {
            path = "/api/v1" + path;
        }

        // 发消息后失效该房间的 history 缓存，保证挂断/发消息后拉历史能拿到最新（商业化：与微信等一致）
        if ("POST".equalsIgnoreCase(req.getMethod()) && path.contains("chat.sendMessage")) {
            String roomId = extractRoomIdFromSendMessageBody(req.getBody());
            if (StrUtil.isNotBlank(roomId)) {
                invalidateHistoryCacheForRoom(roomId);
            }
        }

        // history 接口短缓存，减少预取触发的重复请求
        if ("GET".equalsIgnoreCase(req.getMethod()) && isHistoryPath(path)) {
            String cacheKey = buildHistoryCacheKey(baseUrl, yudaoUserId, path, req.getParams());
            CachedProxyResult cached = historyProxyCache.get(cacheKey);
            if (cached != null) {
                long ageMs = System.currentTimeMillis() - cached.cachedAt;
                if (ageMs < HISTORY_CACHE_SECONDS * 1000L) {
                    return cached.data;
                }
                historyProxyCache.remove(cacheKey);
            }
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            if (!proxySemaphore.tryAcquire(5, TimeUnit.SECONDS)) {
                log.warn("[RocketChat] proxy 队列满，跳过 path={}", req.getPath());
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("[RocketChat] proxy 获取信号量被中断 path={}", req.getPath());
            return null;
        }
        try {
            String url = baseUrl + path;
            boolean isHistory = isHistoryPath(path);
            Object result = doProxyRequest(url, req, headers, false, isHistory);
            if (result != null && "GET".equalsIgnoreCase(req.getMethod()) && isHistoryPath(path)) {
                result = enrichHistoryWithVoiceDurations(result);
                if (result != null) {
                    String cacheKey = buildHistoryCacheKey(baseUrl, yudaoUserId, path, req.getParams());
                    historyProxyCache.put(cacheKey, new CachedProxyResult(result, System.currentTimeMillis()));
                }
            }
            return result;
        } catch (Exception e) {
            log.warn("[RocketChat] proxy 失败 path={}", req.getPath(), e);
            return null;
        } finally {
            proxySemaphore.release();
        }
    }

    private boolean isHistoryPath(String path) {
        return path.contains("im.history") || path.contains("groups.history") || path.contains("channels.history");
    }

    private String buildHistoryCacheKey(String baseUrl, Long userId, String path, Map<String, Object> params) {
        String rid = params != null ? String.valueOf(params.get("roomId")) : "";
        String count = params != null ? String.valueOf(params.get("count")) : "";
        String latest = params != null ? String.valueOf(params.get("latest")) : "";
        return baseUrl + ":" + userId + ":" + path + ":" + rid + ":" + count + ":" + latest;
    }

    /** 从 chat.sendMessage 的 body 中取出 message.rid（房间 ID） */
    @SuppressWarnings("unchecked")
    private String extractRoomIdFromSendMessageBody(Map<String, Object> body) {
        if (body == null) return null;
        Object message = body.get("message");
        if (!(message instanceof Map)) return null;
        Object rid = ((Map<String, Object>) message).get("rid");
        return rid != null ? String.valueOf(rid).trim() : null;
    }

    /** 失效指定房间的 history 缓存，使下次拉历史拿到最新（如刚发的 call_ended） */
    private void invalidateHistoryCacheForRoom(String roomId) {
        if (StrUtil.isBlank(roomId)) return;
        String suffix = ":" + roomId + ":";
        historyProxyCache.keySet().removeIf(key -> key != null && key.contains(suffix));
    }

    /** 为 history 结果中的语音消息回填 attachment.description（时长），换设备/重装后一致显示 */
    @SuppressWarnings("unchecked")
    private Object enrichHistoryWithVoiceDurations(Object result) {
        if (!(result instanceof Map)) return result;
        Map<String, Object> resultMap = (Map<String, Object>) result;
        Object msgsObj = resultMap.get("messages");
        if (!(msgsObj instanceof List<?>)) return result;
        List<Map<String, Object>> messages = (List<Map<String, Object>>) msgsObj;
        List<String> messageIdsWithAudio = new ArrayList<>();
        for (Map<String, Object> msg : messages) {
            Object id = msg.get("_id");
            if (id == null) continue;
            Object atts = msg.get("attachments");
            if (!(atts instanceof List<?>)) continue;
            for (Object a : (List<?>) atts) {
                if (a instanceof Map && ((Map<?, ?>) a).containsKey("audio_url")) {
                    messageIdsWithAudio.add(id.toString());
                    break;
                }
            }
        }
        if (messageIdsWithAudio.isEmpty()) return result;
        List<RocketChatVoiceDurationDO> durations = rocketChatVoiceDurationMapper.selectListByMessageIds(messageIdsWithAudio);
        Map<String, Integer> msgIdToSec = durations.stream()
                .collect(Collectors.toMap(RocketChatVoiceDurationDO::getMessageId, RocketChatVoiceDurationDO::getDurationSeconds, (a, b) -> a));

        List<Map<String, Object>> newMessages = new ArrayList<>(messages.size());
        for (Map<String, Object> msg : messages) {
            String msgId = msg.get("_id") != null ? msg.get("_id").toString() : null;
            Integer sec = msgId != null ? msgIdToSec.get(msgId) : null;
            Map<String, Object> newMsg = new HashMap<>(msg);
            Object atts = msg.get("attachments");
            if (sec != null && atts instanceof List<?> attList && !attList.isEmpty()) {
                List<Map<String, Object>> newAtts = new ArrayList<>();
                boolean firstAudioDone = false;
                for (Object a : attList) {
                    Map<String, Object> att = a instanceof Map ? new HashMap<>((Map<String, Object>) a) : null;
                    if (att != null && att.containsKey("audio_url") && !firstAudioDone) {
                        att.put("description", sec + "\"");
                        firstAudioDone = true;
                    }
                    if (att != null) newAtts.add(att);
                }
                newMsg.put("attachments", newAtts);
            }
            newMessages.add(newMsg);
        }
        Map<String, Object> enriched = new HashMap<>(resultMap);
        enriched.put("messages", newMessages);
        return enriched;
    }

    private Object doProxyRequest(String baseUrl, RocketChatProxyReqVO req, HttpHeaders headers, boolean isRetry, boolean skipRetryOn429) {
        String url = baseUrl;
        if ("GET".equalsIgnoreCase(req.getMethod()) && req.getParams() != null && !req.getParams().isEmpty()) {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(baseUrl);
            req.getParams().forEach((k, v) -> builder.queryParam(k, v));
            url = builder.build().toUriString();
        }
        try {
            if ("GET".equalsIgnoreCase(req.getMethod())) {
                ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
                return resp.getBody();
            } else {
                // POST: 优先使用 body（如 chat.sendMessage），无则使用 params
                Object postBody = (req.getBody() != null && !req.getBody().isEmpty())
                        ? req.getBody() : (req.getParams() != null ? req.getParams() : Map.of());
                HttpEntity<Object> entity = new HttpEntity<>(postBody, headers);
                ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
                return resp.getBody();
            }
        } catch (HttpClientErrorException.TooManyRequests e) {
            if (!isRetry && !skipRetryOn429) {
                log.warn("[RocketChat] proxy 429 限流，3 秒后重试 path={}", req.getPath());
                try {
                    Thread.sleep(3000);
                    return doProxyRequest(baseUrl, req, headers, true, skipRetryOn429);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            log.warn("[RocketChat] proxy 429 限流 path={}（history 不重试，由客户端用缓存）", req.getPath());
            return null;
        }
    }

    @Override
    public Object uploadFile(Long yudaoUserId, Integer userType, String roomId,
                             String fileName, String contentType, byte[] fileBytes, String description) {
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null || StrUtil.isBlank(tokenVo.getServerUrl())) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");

        // === Step 1: rooms.media 上传文件（RC 8.x 仅存储文件，不创建消息） ===
        String uploadUrl = baseUrl + "/api/v1/rooms.media/" + roomId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        // 注意：不要手动设置 Content-Type 为 MULTIPART_FORM_DATA
        // RestTemplate 的 FormHttpMessageConverter 会自动设置带 boundary 的 Content-Type

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        ByteArrayResource fileResource = new ByteArrayResource(fileBytes) {
            @Override
            public String getFilename() {
                return fileName;
            }
        };
        HttpHeaders filePartHeaders = new HttpHeaders();
        filePartHeaders.setContentType(MediaType.parseMediaType(contentType));
        body.add("file", new HttpEntity<>(fileResource, filePartHeaders));
        if (StrUtil.isNotBlank(description)) {
            body.add("description", description);
        }

        Map uploadResult;
        try {
            HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Map> resp = restTemplate.postForEntity(uploadUrl, entity, Map.class);
            uploadResult = resp.getBody();
        } catch (Exception e) {
            log.warn("[RocketChat] rooms.media 上传失败 roomId={}, fileName={}, error={}", roomId, fileName, e.getMessage());
            return null;
        }

        if (uploadResult == null || !Boolean.TRUE.equals(uploadResult.get("success"))) {
            log.warn("[RocketChat] rooms.media 响应异常 roomId={}, resp={}", roomId, uploadResult);
            return null;
        }

        // 提取 fileId
        String fileId = null;
        Object fileObj = uploadResult.get("file");
        if (fileObj instanceof Map) {
            fileId = (String) ((Map<?, ?>) fileObj).get("_id");
        }
        if (StrUtil.isBlank(fileId)) {
            log.warn("[RocketChat] rooms.media 返回缺少 file._id, resp={}", uploadResult);
            return uploadResult;
        }

        // === Step 2: rooms.mediaConfirm 确认上传（创建消息 + 附件） ===
        String confirmUrl = baseUrl + "/api/v1/rooms.mediaConfirm/" + roomId + "/" + fileId;
        HttpHeaders confirmHeaders = new HttpHeaders();
        confirmHeaders.set("X-Auth-Token", tokenVo.getAuthToken());
        confirmHeaders.set("X-User-Id", tokenVo.getUserId());
        confirmHeaders.setContentType(MediaType.APPLICATION_JSON);
        try {
            // 可以传 msg/description 作为消息文本，空 body 表示无文字说明
            Map<String, Object> confirmBody = Map.of();
            if (StrUtil.isNotBlank(description)) {
                confirmBody = Map.of("msg", description);
            }
            HttpEntity<Map<String, Object>> confirmEntity = new HttpEntity<>(confirmBody, confirmHeaders);
            ResponseEntity<Map> confirmResp = restTemplate.postForEntity(confirmUrl, confirmEntity, Map.class);
            log.info("[RocketChat] rooms.mediaConfirm 成功 roomId={}, fileId={}", roomId, fileId);
            Map<String, Object> resultBody = confirmResp.getBody();
            // 语音时长落库，换设备/重装后拉历史可回填 attachment.description
            if (StrUtil.isNotBlank(description) && contentType != null && contentType.toLowerCase().contains("audio")
                    && resultBody != null) {
                try {
                    Object msgObj = resultBody.get("message");
                    if (msgObj == null) msgObj = resultBody;
                    String messageId = msgObj instanceof Map ? (String) ((Map<?, ?>) msgObj).get("_id") : null;
                    String numStr = description.replaceAll("[\"''秒s]", "").trim();
                    int sec = numStr.isEmpty() ? 0 : Math.min(60, Math.max(0, Integer.parseInt(numStr)));
                    if (StrUtil.isNotBlank(messageId) && sec > 0) {
                        RocketChatVoiceDurationDO row = RocketChatVoiceDurationDO.builder()
                                .messageId(messageId)
                                .durationSeconds(sec)
                                .build();
                        rocketChatVoiceDurationMapper.insert(row);
                    }
                } catch (Exception ex) {
                    log.warn("[RocketChat] 语音时长落库失败 messageId={}, desc={}", resultBody.get("message"), description, ex);
                }
            }
            return resultBody;
        } catch (Exception e) {
            log.warn("[RocketChat] rooms.mediaConfirm 失败 roomId={}, fileId={}, error={}", roomId, fileId, e.getMessage());
            // 即使确认失败，文件已上传成功，返回上传结果
            return uploadResult;
        }
    }

    @Override
    public FileProxyResult proxyFile(Long yudaoUserId, Integer userType, String rcFilePath) {
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null || StrUtil.isBlank(tokenVo.getServerUrl())) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String path = rcFilePath.startsWith("/") ? rcFilePath : "/" + rcFilePath;
        String url = baseUrl + path;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<byte[]> resp = restTemplate.exchange(url, HttpMethod.GET, entity, byte[].class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                String ct = "application/octet-stream";
                if (resp.getHeaders().getContentType() != null) {
                    ct = resp.getHeaders().getContentType().toString();
                }
                String fn = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1) : "file";
                return new FileProxyResult(resp.getBody(), ct, fn);
            }
            return null;
        } catch (Exception e) {
            log.warn("[RocketChat] proxyFile 失败 path={}, error={}", rcFilePath, e.getMessage());
            return null;
        }
    }

    @Override
    public Map<String, Object> getGroupInfo(Long yudaoUserId, Integer userType, String roomId) {
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null || StrUtil.isBlank(roomId)) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/groups.info?roomId=" + roomId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) return null;
            Map<String, Object> body = resp.getBody();
            Object groupObj = body.get("group");
            if (!(groupObj instanceof Map)) return null;
            @SuppressWarnings("unchecked")
            Map<String, Object> group = (Map<String, Object>) groupObj;
            Object uObj = group.get("u");
            if (!(uObj instanceof Map)) return null;
            @SuppressWarnings("unchecked")
            Map<String, Object> u = (Map<String, Object>) uObj;
            String createdByUserId = u.get("_id") != null ? u.get("_id").toString() : null;
            if (createdByUserId == null) return null;
            return Map.of("createdByUserId", createdByUserId);
        } catch (Exception e) {
            log.warn("[RocketChat] groups.info 失败 roomId={}", roomId, e);
            return null;
        }
    }

    @Override
    public Map<String, Object> getGroupMembers(Long yudaoUserId, Integer userType, String roomId, String roomType) {
        if (StrUtil.isBlank(roomId)) return null;
        String cacheKey = roomId + ":" + (roomType != null ? roomType : "");
        CachedGroupMembers cached = groupMembersCache.get(cacheKey);
        if (cached != null) {
            long ageMs = System.currentTimeMillis() - cached.cachedAt;
            if (ageMs < GROUP_MEMBERS_CACHE_MINUTES * 60 * 1000L) return cached.data;
            groupMembersCache.remove(cacheKey);
        }
        Map<String, Object> result = doGetGroupMembers(yudaoUserId, userType, roomId, roomType, false);
        if (result != null) groupMembersCache.put(cacheKey, new CachedGroupMembers(result, System.currentTimeMillis()));
        return result;
    }

    /** p=groups.members，c=channels.members；null 时先 groups 再 channels（应对 GENERAL 等频道） */
    private Map<String, Object> doGetGroupMembers(Long yudaoUserId, Integer userType, String roomId, String roomType, boolean isRetry) {
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");

        boolean useChannels = "c".equalsIgnoreCase(roomType);
        boolean useGroups = "p".equalsIgnoreCase(roomType);
        if (!useChannels && !useGroups) {
            useGroups = true; // 默认先试 groups
        }

        String path = useChannels ? "channels.members" : "groups.members";
        String url = baseUrl + "/api/v1/" + path + "?roomId=" + roomId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            return resp.getStatusCode().is2xxSuccessful() ? resp.getBody() : null;
        } catch (HttpClientErrorException.BadRequest e) {
            String errBody = e.getResponseBodyAsString();
            if (errBody != null && errBody.contains("error-room-not-found") && useGroups && !useChannels && roomType == null) {
                log.debug("[RocketChat] groups.members 未找到（可能是频道），尝试 channels.members roomId={}", roomId);
                return doGetGroupMembers(yudaoUserId, userType, roomId, "c", false);
            }
            log.warn("[RocketChat] {}.members 失败 roomId={}", path, roomId, e);
            return null;
        } catch (HttpClientErrorException.TooManyRequests e) {
            if (!isRetry) {
                log.warn("[RocketChat] {}.members 429 限流，40 秒后重试 roomId={}", path, roomId);
                try {
                    Thread.sleep(40000);
                    return doGetGroupMembers(yudaoUserId, userType, roomId, roomType, true);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            log.warn("[RocketChat] {}.members 429 限流（已重试）roomId={}", path, roomId);
            return null;
        } catch (Exception e) {
            log.warn("[RocketChat] {}.members 失败 roomId={}", path, roomId, e);
            return null;
        }
    }

    @Override
    public boolean renameGroup(Long yudaoUserId, Integer userType, String roomId, String newDisplayName) {
        if (StrUtil.isBlank(roomId) || StrUtil.isBlank(newDisplayName)) return false;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return false;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String newSlug = "g-" + yudaoUserId + "-" + System.currentTimeMillis();
        String url = baseUrl + "/api/v1/groups.rename";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(Map.of("roomId", roomId, "name", newSlug)), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null)) {
                String name = newDisplayName.trim();
                groupDisplayNameCache.put(roomId, name);
                saveGroupDisplayName(roomId, name);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("[RocketChat] groups.rename 失败 roomId={}", roomId, e);
            return false;
        }
    }

    @Override
    public boolean deleteGroup(Long yudaoUserId, Integer userType, String roomId) {
        if (StrUtil.isBlank(roomId)) return false;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return false;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/rooms.delete";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(Map.of("roomId", roomId)), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null)) {
                groupDisplayNameCache.remove(roomId);
                try {
                    RocketChatGroupDisplayNameDO existing = rocketChatGroupDisplayNameMapper.selectByRoomId(roomId);
                    if (existing != null) rocketChatGroupDisplayNameMapper.deleteById(existing.getId());
                } catch (Exception e) {
                    log.warn("[RocketChat] 删除群展示名失败 roomId={}", roomId, e);
                }
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("[RocketChat] rooms.delete 失败 roomId={}", roomId, e);
            return false;
        }
    }

    @Override
    public boolean inviteToGroup(Long yudaoUserId, Integer userType, String roomId, List<Long> memberUserIds) {
        if (StrUtil.isBlank(roomId) || memberUserIds == null || memberUserIds.isEmpty()) return false;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return false;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        String inviteUrl = baseUrl + "/api/v1/groups.invite";
        for (Long memberId : memberUserIds) {
            if (memberId == null) continue;
            String rcUsername = ensureRcUser(memberId, userType, baseUrl);
            if (rcUsername == null) {
                log.warn("[RocketChat] invite 跳过：用户无 RC 账号 userId={}", memberId);
                continue;
            }
            RocketChatUserDO mapping = rocketChatUserMapper.selectByUserIdAndUserType(memberId, userType);
            if (mapping == null || StrUtil.isBlank(mapping.getRcUserId())) {
                log.warn("[RocketChat] invite 跳过：未找到 RC 映射 userId={}", memberId);
                continue;
            }
            try {
                HttpEntity<String> entity = new HttpEntity<>(toJsonString(Map.of("roomId", roomId, "userId", mapping.getRcUserId())), headers);
                ResponseEntity<Map> resp = restTemplate.exchange(inviteUrl, HttpMethod.POST, entity, Map.class);
                if (!resp.getStatusCode().is2xxSuccessful() || !Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null)) {
                    log.warn("[RocketChat] groups.invite 失败 roomId={}, rcUserId={}", roomId, mapping.getRcUserId());
                }
            } catch (Exception e) {
                log.warn("[RocketChat] groups.invite 异常 roomId={}, userId={}", roomId, memberId, e);
            }
        }
        groupMembersCache.remove(roomId);
        return true;
    }

    // ========== 内部辅助方法 ==========

    private boolean checkConfig() {
        if (!Boolean.TRUE.equals(rocketChatProperties.getEnabled())
                || StrUtil.isBlank(rocketChatProperties.getServerUrl())
                || StrUtil.isBlank(rocketChatProperties.getAdminUsername())
                || StrUtil.isBlank(rocketChatProperties.getAdminPassword())) {
            log.warn("[RocketChat] 配置检查未通过: enabled={}, serverUrl={}, adminUsername={}",
                    rocketChatProperties.getEnabled(),
                    StrUtil.isBlank(rocketChatProperties.getServerUrl()) ? "(空)" : rocketChatProperties.getServerUrl(),
                    StrUtil.isBlank(rocketChatProperties.getAdminUsername()) ? "(空)" : rocketChatProperties.getAdminUsername());
            return false;
        }
        return true;
    }

    private String getBaseUrl() {
        return StrUtil.trimToEmpty(rocketChatProperties.getServerUrl()).replaceAll("/$", "");
    }

    /**
     * 获取管理员登录结果（带缓存，减少 RC 429 限流）
     */
    private RcLoginResult getAdminLogin(String baseUrl) {
        String key = baseUrl + ":" + rocketChatProperties.getAdminUsername();
        if (key.equals(cachedAdminLoginKey) && cachedAdminLogin != null) {
            long ageMs = System.currentTimeMillis() - cachedAdminLoginTs;
            if (ageMs < TOKEN_CACHE_MINUTES * 60 * 1000L) {
                return cachedAdminLogin;
            }
        }
        RcLoginResult result = login(baseUrl, rocketChatProperties.getAdminUsername(), rocketChatProperties.getAdminPassword());
        if (result != null) {
            cachedAdminLogin = result;
            cachedAdminLoginTs = System.currentTimeMillis();
            cachedAdminLoginKey = key;
        }
        return result;
    }

    /**
     * 确保指定用户在 RC 中存在，返回 RC 用户名；不存在则自动创建。
     *
     * @param skipSync true 时由调用方（如 getOrCreateToken）在 login 成功后用已有 token 同步，避免 sync 内 login 失败
     */
    private String ensureRcUser(Long yudaoUserId, Integer userType, String baseUrl, RocketChatUserDO existingMapping, boolean skipSync) {
        String rcUsername = RC_USERNAME_PREFIX + yudaoUserId;
        if (existingMapping != null) {
            return rcUsername;
        }
        // 管理员登录（带缓存，减少 429 限流）
        RcLoginResult adminLogin = getAdminLogin(baseUrl);
        if (adminLogin == null) {
            log.warn("[RocketChat] 管理员登录失败");
            return null;
        }
        // 若 RC 已存在该 username，则直接写映射；否则创建后写映射
        String rcUserId = getRcUserIdByUsername(baseUrl, adminLogin.authToken, adminLogin.userId, rcUsername);
        if (rcUserId == null) {
            String derivedPassword = deriveUserPassword(yudaoUserId);
            RcUserInfo created = createRcUser(baseUrl, adminLogin.authToken, adminLogin.userId, rcUsername, yudaoUserId, derivedPassword);
            if (created == null) {
                log.warn("[RocketChat] 创建用户失败 username={}", rcUsername);
                return null;
            }
            rcUserId = created.id;
        }
        RocketChatUserDO newMapping = RocketChatUserDO.builder()
                .userId(yudaoUserId)
                .userType(userType)
                .rcUserId(rcUserId)
                .rcUsername(rcUsername)
                .build();
        rocketChatUserMapper.insert(newMapping);
        if (!skipSync) {
            // 新创建 RC 用户后，从 yudao 同步 IM 推送偏好到 RC（createDm/createGroup/invite 等路径无 token，需在此 login）
            syncPushPreferenceForNewRcUser(yudaoUserId, userType, baseUrl, rcUsername);
        }
        return rcUsername;
    }

    /**
     * 新创建 RC 用户后，从 yudao 推送偏好表同步 IM 设置到 RC。
     * 用户首次聊天时 ensureRcUser 会创建账号，此时需把之前保存的「关闭 IM 推送」等偏好同步过去。
     *
     * @param authToken 可选，getOrCreateToken 路径传入已成功的 token，避免重复 login
     * @param rcUserId  可选，与 authToken 成对传入
     */
    private void syncPushPreferenceForNewRcUser(Long yudaoUserId, Integer userType, String baseUrl, String rcUsername) {
        syncPushPreferenceForNewRcUser(yudaoUserId, userType, baseUrl, rcUsername, null, null);
    }

    private void syncPushPreferenceForNewRcUser(Long yudaoUserId, Integer userType, String baseUrl, String rcUsername,
                                               String authToken, String rcUserId) {
        try {
            UserPushPreferencesDO prefs = userPushPreferencesMapper.selectByUserIdAndUserType(yudaoUserId, userType);
            boolean imEnabled = (prefs == null || prefs.getIm() == null || prefs.getIm() == 1);
            String token = authToken;
            String uid = rcUserId;
            if (StrUtil.isBlank(token) || StrUtil.isBlank(uid)) {
                RcLoginResult userLogin = login(baseUrl, rcUsername, deriveUserPassword(yudaoUserId));
                if (userLogin == null) return;
                token = userLogin.authToken;
                uid = userLogin.userId;
            }
            String pushValue = imEnabled ? "all" : "nothing";
            String url = baseUrl + "/api/v1/users.setPreferences";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Auth-Token", token);
            headers.set("X-User-Id", uid);
            Map<String, Object> body = Map.of("data", Map.of("pushNotifications", pushValue));
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || !Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null)) {
                log.warn("[RocketChat] 新用户同步 pushNotifications 失败 userId={}, imEnabled={}", yudaoUserId, imEnabled);
            }
        } catch (Exception e) {
            log.warn("[RocketChat] 新用户同步 pushNotifications 异常 userId={}", yudaoUserId, e);
        }
    }

    /**
     * 向后兼容：旧调用点仍使用 3 参数签名。
     * 内部补查一次映射后再走新实现。
     */
    private String ensureRcUser(Long yudaoUserId, Integer userType, String baseUrl) {
        RocketChatUserDO mapping = rocketChatUserMapper.selectByUserIdAndUserType(yudaoUserId, userType);
        return ensureRcUser(yudaoUserId, userType, baseUrl, mapping, false);
    }

    /**
     * 登录失败时尝试修复：
     * - 若用户存在：用管理员把密码重置为派生密码，然后重试登录
     * - 若用户不存在：创建用户并写入映射，然后重试登录
     */
    private RcLoginResult tryRepairAndLogin(String baseUrl, Long yudaoUserId, Integer userType,
                                           String rcUsername, String derivedPassword, RocketChatUserDO mapping) {
        RcLoginResult adminLogin = getAdminLogin(baseUrl);
        if (adminLogin == null) {
            log.warn("[RocketChat] 管理员登录失败（无法修复用户密码） rcUsername={}", rcUsername);
            return null;
        }
        String rcUserId = mapping != null ? mapping.getRcUserId() : null;
        if (StrUtil.isBlank(rcUserId)) {
            rcUserId = getRcUserIdByUsername(baseUrl, adminLogin.authToken, adminLogin.userId, rcUsername);
        }
        if (StrUtil.isBlank(rcUserId)) {
            // RC 用户可能被手动删除：尝试重新创建并写映射
            RcUserInfo created = createRcUser(baseUrl, adminLogin.authToken, adminLogin.userId, rcUsername, yudaoUserId, derivedPassword);
            if (created == null) return null;
            if (mapping != null && mapping.getId() != null) {
                mapping.setRcUserId(created.id);
                mapping.setRcUsername(rcUsername);
                rocketChatUserMapper.updateById(mapping);
            } else {
                RocketChatUserDO newMapping = RocketChatUserDO.builder()
                        .userId(yudaoUserId)
                        .userType(userType)
                        .rcUserId(created.id)
                        .rcUsername(rcUsername)
                        .build();
                rocketChatUserMapper.insert(newMapping);
            }
            syncPushPreferenceForNewRcUser(yudaoUserId, userType, baseUrl, rcUsername);
            return login(baseUrl, rcUsername, derivedPassword);
        }

        boolean updated = updateRcUserPassword(baseUrl, adminLogin.authToken, adminLogin.userId, rcUserId, derivedPassword);
        if (!updated) {
            return null;
        }
        return login(baseUrl, rcUsername, derivedPassword);
    }

    /** 通过 username 查询 RC userId（/api/v1/users.info?username=xxx） */
    private String getRcUserIdByUsername(String baseUrl, String adminAuthToken, String adminUserId, String username) {
        try {
            String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/api/v1/users.info")
                    .queryParam("username", username)
                    .toUriString();
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Auth-Token", adminAuthToken);
            headers.set("X-User-Id", adminUserId);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) return null;
            Object success = resp.getBody().get("success");
            Object userObj = resp.getBody().get("user");
            if (!Boolean.TRUE.equals(success) || !(userObj instanceof Map)) return null;
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) userObj;
            Object id = userMap.get("_id");
            return id != null ? String.valueOf(id) : null;
        } catch (Exception e) {
            return null;
        }
    }

    /** 管理员重置用户密码（/api/v1/users.update） */
    private boolean updateRcUserPassword(String baseUrl, String adminAuthToken, String adminUserId,
                                        String rcUserId, String newPassword) {
        try {
            String url = baseUrl + "/api/v1/users.update";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Auth-Token", adminAuthToken);
            headers.set("X-User-Id", adminUserId);
            Map<String, Object> body = Map.of(
                    "userId", rcUserId,
                    "data", Map.of(
                            "password", newPassword,
                            "active", true,
                            "requirePasswordChange", false,
                            "verified", true
                    )
            );
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) return false;
            Object success = resp.getBody().get("success");
            return Boolean.TRUE.equals(success);
        } catch (Exception e) {
            log.warn("[RocketChat] users.update 重置密码失败 rcUserId={}, error={}", rcUserId, e.getMessage());
            return false;
        }
    }

    private String deriveUserPassword(Long yudaoUserId) {
        String secret = StrUtil.blankToDefault(rocketChatProperties.getUserPasswordSecret(), "yudao-rc-secret");
        String raw = secret + "_" + yudaoUserId;
        String hash = DigestUtil.sha256Hex(raw);
        return hash.substring(0, Math.max(RC_PASSWORD_MIN_LENGTH, Math.min(32, hash.length())));
    }

    private RcLoginResult login(String baseUrl, String user, String password) {
        return doLogin(baseUrl, user, password, false);
    }

    private RcLoginResult doLogin(String baseUrl, String user, String password, boolean isRetry) {
        String url = baseUrl + "/api/v1/login";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> body = Map.of("user", user, "password", password);
        HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            return parseLoginResponse(baseUrl, user, resp, url);
        } catch (HttpClientErrorException.TooManyRequests e) {
            if (!isRetry) {
                log.warn("[RocketChat] login 429 限流，25 秒后重试 user={}", user);
                try {
                    Thread.sleep(25000);
                    return doLogin(baseUrl, user, password, true);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
            log.warn("[RocketChat] login 429 限流（已重试）user={}, error={}", user, e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("[RocketChat] login 请求异常 user={}, url={}, error={}。请确认 RC 服务可访问、网络正常", user, url, e.getMessage(), e);
            return null;
        }
    }

    private RcLoginResult parseLoginResponse(String baseUrl, String user, ResponseEntity<Map> resp, String url) {
        if (resp != null && resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
            Object status = resp.getBody().get("status");
            Object data = resp.getBody().get("data");
            if ("success".equals(status) && data instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> dataMap = (Map<String, Object>) data;
                String authToken = (String) dataMap.get("authToken");
                String userId = (String) dataMap.get("userId");
                if (authToken != null && userId != null) {
                    return new RcLoginResult(authToken, userId);
                }
            }
        }
        Map<?, ?> respBody = resp != null ? resp.getBody() : null;
        Object errorMsg = respBody != null ? respBody.get("message") : null;
        Object rcStatus = respBody != null ? respBody.get("status") : null;
        log.warn("[RocketChat] login 失败 user={}, serverUrl={}, httpStatus={}, rcStatus={}, message={}",
                user, baseUrl, resp != null ? resp.getStatusCode() : "null", rcStatus, errorMsg);
        return null;
    }

    private RcUserInfo createRcUser(String baseUrl, String adminAuthToken, String adminUserId, String username, Long yudaoUserId, String password) {
        AdminUserDO adminUser = adminUserService.getUser(yudaoUserId);
        String name = adminUser != null ? StrUtil.blankToDefault(adminUser.getNickname(), adminUser.getUsername()) : username;
        String email = adminUser != null ? StrUtil.blankToDefault(adminUser.getEmail(), "") : "";
        // RC 要求 email 必须有效且唯一，若用户未设置则生成占位邮箱（使用 noreply 子域避免误发）
        if (StrUtil.isBlank(email)) {
            email = username + "@noreply.internal";
        }
        String url = baseUrl + "/api/v1/users.create";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", adminAuthToken);
        headers.set("X-User-Id", adminUserId);
        Map<String, Object> body = Map.of(
                "username", username,
                "name", name,
                "email", email,
                "password", password
        );
        HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Boolean success = (Boolean) resp.getBody().get("success");
                Object userObj = resp.getBody().get("user");
                if (Boolean.TRUE.equals(success) && userObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> userMap = (Map<String, Object>) userObj;
                    String id = (String) userMap.get("_id");
                    if (id != null) {
                        return new RcUserInfo(id, username);
                    }
                }
                log.warn("[RocketChat] users.create 响应异常 username={}, resp={}", username, resp.getBody());
            }
        } catch (Exception e) {
            log.warn("[RocketChat] users.create 请求失败 username={}, error={}", username, e.getMessage());
        }
        return null;
    }

    private static class RcLoginResult {
        final String authToken;
        final String userId;

        RcLoginResult(String authToken, String userId) {
            this.authToken = authToken;
            this.userId = userId;
        }
    }

    /** 用户 Token 缓存项 */
    private static class CachedUserToken {
        final RcLoginResult result;
        final long cachedAt;

        CachedUserToken(RcLoginResult result, long cachedAt) {
            this.result = result;
            this.cachedAt = cachedAt;
        }
    }

    private static class CachedGroupMembers {
        final Map<String, Object> data;
        final long cachedAt;

        CachedGroupMembers(Map<String, Object> data, long cachedAt) {
            this.data = data;
            this.cachedAt = cachedAt;
        }
    }

    private static class CachedSubscriptions {
        final List<Map<String, Object>> data;
        final long cachedAt;

        CachedSubscriptions(List<Map<String, Object>> data, long cachedAt) {
            this.data = data;
            this.cachedAt = cachedAt;
        }
    }

    private static class CachedLastMessage {
        final Map<String, Object> data;
        final long cachedAt;

        CachedLastMessage(Map<String, Object> data, long cachedAt) {
            this.data = data;
            this.cachedAt = cachedAt;
        }
    }

    private static class CachedReadReceipts {
        final Object data;
        final long cachedAt;

        CachedReadReceipts(Object data, long cachedAt) {
            this.data = data;
            this.cachedAt = cachedAt;
        }
    }

    private static class CachedProxyResult {
        final Object data;
        final long cachedAt;

        CachedProxyResult(Object data, long cachedAt) {
            this.data = data;
            this.cachedAt = cachedAt;
        }
    }

    private static class RcUserInfo {
        final String id;
        final String username;

        RcUserInfo(String id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    @Override
    public RocketChatGroupUserSettingsRespVO getGroupUserSettings(Long yudaoUserId, Integer userType, String roomId) {
        RocketChatGroupUserSettingsRespVO vo = new RocketChatGroupUserSettingsRespVO();
        vo.setMute(false);
        vo.setPin(false);
        vo.setSaveToContacts(true);
        vo.setRemark("");
        vo.setMyNickname("");
        if (yudaoUserId == null || StrUtil.isBlank(roomId)) return vo;
        RocketChatGroupUserSettingsDO row = rocketChatGroupUserSettingsMapper.selectByUserIdAndRoomId(yudaoUserId, roomId);
        if (row == null) return vo;
        vo.setMute(row.getMute() != null && row.getMute() == 1);
        vo.setPin(row.getPin() != null && row.getPin() == 1);
        vo.setSaveToContacts(row.getSaveToContacts() == null || row.getSaveToContacts() == 1);
        vo.setRemind(row.getRemind() != null && row.getRemind() == 1);
        vo.setRemark(StrUtil.blankToDefault(row.getRemark(), ""));
        vo.setMyNickname(StrUtil.blankToDefault(row.getMyNickname(), ""));
        return vo;
    }

    @Override
    public void saveGroupUserSettings(Long yudaoUserId, Integer userType, String roomId, RocketChatGroupUserSettingsSaveReqVO req) {
        if (yudaoUserId == null || StrUtil.isBlank(roomId) || req == null) return;
        RocketChatGroupUserSettingsDO existing = rocketChatGroupUserSettingsMapper.selectByUserIdAndRoomId(yudaoUserId, roomId);
        int mute = Boolean.TRUE.equals(req.getMute()) ? 1 : 0;
        int pin = Boolean.TRUE.equals(req.getPin()) ? 1 : 0;
        int saveToContacts = Boolean.FALSE.equals(req.getSaveToContacts()) ? 0 : 1;
        int remind = req.getRemind() != null ? (Boolean.TRUE.equals(req.getRemind()) ? 1 : 0) : (existing != null && existing.getRemind() != null && existing.getRemind() == 1 ? 1 : 0);
        String remark = StrUtil.blankToDefault(req.getRemark(), "");
        String myNickname = StrUtil.blankToDefault(req.getMyNickname(), "");
        if (existing == null) {
            RocketChatGroupUserSettingsDO insert = RocketChatGroupUserSettingsDO.builder()
                    .userId(yudaoUserId)
                    .roomId(roomId)
                    .mute(mute)
                    .pin(pin)
                    .saveToContacts(saveToContacts)
                    .remind(remind)
                    .remark(remark)
                    .myNickname(myNickname)
                    .build();
            rocketChatGroupUserSettingsMapper.insert(insert);
        } else {
            RocketChatGroupUserSettingsDO update = new RocketChatGroupUserSettingsDO();
            update.setId(existing.getId());
            update.setMute(mute);
            update.setPin(pin);
            update.setSaveToContacts(saveToContacts);
            update.setRemind(remind);
            update.setRemark(remark);
            update.setMyNickname(myNickname);
            rocketChatGroupUserSettingsMapper.updateById(update);
        }
        // 同步免打扰到 Rocket.Chat，实现「免打扰就不推」（RC 发推送前会按订阅的 disableNotifications 过滤）
        syncMuteToRocketChat(yudaoUserId, userType, roomId, Boolean.TRUE.equals(req.getMute()));
    }

    /**
     * 将用户在该房间的免打扰设置同步到 Rocket.Chat，使 RC Push Gateway 发推送时能按房间过滤。
     * 调用 RC rooms.saveNotification（若 RC 版本支持），失败时仅打日志，不影响 yudao 库已保存的设置。
     */
    private void syncMuteToRocketChat(Long yudaoUserId, Integer userType, String roomId, boolean mute) {
        if (!checkConfig() || StrUtil.isBlank(roomId)) return;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/rooms.saveNotification";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        Map<String, Object> body = new HashMap<>();
        body.put("roomId", roomId);
        Map<String, Object> notifications = new HashMap<>();
        notifications.put("disableNotifications", mute);
        body.put("notifications", notifications);
        try {
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || !Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null)) {
                log.debug("[RocketChat] rooms.saveNotification 未生效或 RC 不支持 roomId={}, mute={}, resp={}", roomId, mute, resp.getBody());
            }
        } catch (HttpClientErrorException.NotFound e) {
            log.debug("[RocketChat] rooms.saveNotification 接口不存在（部分 RC 版本），免打扰仅生效于 yudao 侧 roomId={}", roomId);
        } catch (Exception e) {
            log.warn("[RocketChat] rooms.saveNotification 异常 roomId={}, mute={}", roomId, mute, e);
        }
    }

    @Override
    public Map<String, RocketChatGroupUserSettingsRespVO> getBatchUserSettings(Long yudaoUserId, Integer userType, List<String> roomIds) {
        Map<String, RocketChatGroupUserSettingsRespVO> result = new HashMap<>();
        if (yudaoUserId == null || roomIds == null || roomIds.isEmpty()) return result;
        List<RocketChatGroupUserSettingsDO> list = rocketChatGroupUserSettingsMapper.selectListByUserIdAndRoomIds(yudaoUserId, roomIds);
        for (RocketChatGroupUserSettingsDO row : list) {
            if (row.getRoomId() == null) continue;
            RocketChatGroupUserSettingsRespVO vo = new RocketChatGroupUserSettingsRespVO();
            vo.setMute(row.getMute() != null && row.getMute() == 1);
            vo.setPin(row.getPin() != null && row.getPin() == 1);
            vo.setSaveToContacts(row.getSaveToContacts() == null || row.getSaveToContacts() == 1);
            vo.setRemind(row.getRemind() != null && row.getRemind() == 1);
            vo.setRemark(StrUtil.blankToDefault(row.getRemark(), ""));
            vo.setMyNickname(StrUtil.blankToDefault(row.getMyNickname(), ""));
            result.put(row.getRoomId(), vo);
        }
        return result;
    }

    @Override
    public RocketChatGroupAnnouncementRespVO getGroupAnnouncement(Long yudaoUserId, Integer userType, String roomId) {
        RocketChatGroupAnnouncementRespVO vo = new RocketChatGroupAnnouncementRespVO();
        vo.setAnnouncement("");
        if (StrUtil.isBlank(roomId)) return vo;
        RocketChatGroupAnnouncementDO row = rocketChatGroupAnnouncementMapper.selectByRoomId(roomId);
        if (row != null && row.getAnnouncement() != null) {
            vo.setAnnouncement(row.getAnnouncement());
        }
        return vo;
    }

    @Override
    public boolean setGroupAnnouncement(Long yudaoUserId, Integer userType, String roomId, RocketChatGroupAnnouncementSaveReqVO req) {
        if (StrUtil.isBlank(roomId) || req == null) return false;
        String announcement = StrUtil.blankToDefault(req.getAnnouncement(), "");
        RocketChatGroupAnnouncementDO existing = rocketChatGroupAnnouncementMapper.selectByRoomId(roomId);
        if (existing == null) {
            RocketChatGroupAnnouncementDO insert = RocketChatGroupAnnouncementDO.builder()
                    .roomId(roomId)
                    .announcement(announcement)
                    .build();
            rocketChatGroupAnnouncementMapper.insert(insert);
        } else {
            RocketChatGroupAnnouncementDO update = new RocketChatGroupAnnouncementDO();
            update.setId(existing.getId());
            update.setAnnouncement(announcement);
            rocketChatGroupAnnouncementMapper.updateById(update);
        }
        return true;
    }

    /** 超过此时长的消息不可撤回/编辑（毫秒） */
    private static final long RECALL_EDIT_MAX_AGE_MS = 3L * 60 * 1000;

    /** 获取消息并校验：本人发送且 3 分钟内，否则返回 null */
    private Map<String, Object> fetchAndValidateMessageForRecall(RocketChatTokenRespVO tokenVo, String msgId) {
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/chat.getMessage?msgId=" + msgId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            Map<?, ?> body = resp.getBody();
            if (body == null) return null;
            Object msgObj = body.get("message");
            if (!(msgObj instanceof Map)) return null;
            @SuppressWarnings("unchecked")
            Map<String, Object> msg = (Map<String, Object>) msgObj;
            Object uObj = msg.get("u");
            if (!(uObj instanceof Map)) return null;
            String senderId = ((Map<?, ?>) uObj).get("_id") != null ? ((Map<?, ?>) uObj).get("_id").toString() : null;
            if (!tokenVo.getUserId().equals(senderId)) {
                log.debug("[RocketChat] 撤回/编辑校验失败：非本人消息 msgId={}", msgId);
                return null;
            }
            Object tsObj = msg.get("ts");
            if (tsObj == null) return null;
            long tsMs;
            if (tsObj instanceof String) {
                tsMs = java.time.Instant.parse((String) tsObj).toEpochMilli();
            } else if (tsObj instanceof Number) {
                long v = ((Number) tsObj).longValue();
                tsMs = v < 1_000_000_000_000L ? v * 1000 : v; // 秒 or 毫秒
            } else {
                return null;
            }
            if (System.currentTimeMillis() - tsMs > RECALL_EDIT_MAX_AGE_MS) {
                log.debug("[RocketChat] 撤回/编辑校验失败：消息超过3分钟 msgId={}", msgId);
                return null;
            }
            return msg;
        } catch (Exception e) {
            log.warn("[RocketChat] chat.getMessage 失败 msgId={}", msgId, e);
            return null;
        }
    }

    @Override
    public boolean sendCustomMessage(Long yudaoUserId, Integer userType, String roomId,
                                    String msgType, String msgText, Map<String, Object> extra) {
        if (StrUtil.isBlank(roomId) || StrUtil.isBlank(msgType)) return false;
        if (!checkConfig()) return false;
        Map<String, Object> message = new HashMap<>();
        message.put("rid", roomId);
        message.put("msg", StrUtil.blankToDefault(msgText, ""));
        message.put("t", msgType);
        if (extra != null && !extra.isEmpty()) {
            message.put("extra", extra);
        }
        RocketChatProxyReqVO req = new RocketChatProxyReqVO();
        req.setPath("chat.sendMessage");
        req.setMethod("POST");
        req.setBody(Map.of("message", message));
        try {
            Object result = proxy(yudaoUserId, userType, req);
            if (result instanceof Map) {
                boolean success = Boolean.TRUE.equals(((Map<?, ?>) result).get("success"));
                if (success) {
                    // 更新 lastMessage 缓存，使消息列表能立即显示自定义消息（如通话结束）
                    String ts = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(new java.util.Date());
                    updateLastMessageCache(yudaoUserId, userType, roomId, msgText, ts, msgType);
                }
                return success;
            }
            return false;
        } catch (Exception e) {
            log.warn("[RocketChat] sendCustomMessage 失败 roomId={} msgType={}", roomId, msgType, e);
            return false;
        }
    }

    @Override
    public Boolean deleteMessage(Long yudaoUserId, Integer userType, String msgId, String roomId) {
        if (StrUtil.isBlank(msgId) || StrUtil.isBlank(roomId)) return false;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return false;
        Map<String, Object> msg = fetchAndValidateMessageForRecall(tokenVo, msgId);
        if (msg == null) return false;
        String originalMsg = msg.get("msg") != null ? String.valueOf(msg.get("msg")) : "";
        Object tsObj = msg.get("ts");
        String msgTs = tsObj != null ? String.valueOf(tsObj) : "";

        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/chat.delete";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            Map<String, Object> body = Map.of("msgId", msgId, "roomId", roomId);
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            boolean success = Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null);
            if (success) {
                saveRecallRecord(roomId, msgId, originalMsg, msgTs, yudaoUserId);
                String recalledAt = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                updateLastMessageCache(yudaoUserId, userType, roomId, "你撤回了一条消息", recalledAt);
            }
            return success;
        } catch (Exception e) {
            log.warn("[RocketChat] chat.delete 失败 msgId={}, roomId={}", msgId, roomId, e);
            return false;
        }
    }

    /** 保存撤回记录到 DB，供消息列表 lastMessage 及后续历史合并 */
    private void saveRecallRecord(String roomId, String msgId, String originalMsg, String msgTs, Long yudaoUserId) {
        try {
            RocketChatRecallRecordDO record = RocketChatRecallRecordDO.builder()
                    .roomId(roomId)
                    .msgId(msgId)
                    .originalMsg(StrUtil.isNotBlank(originalMsg) ? originalMsg : null)
                    .msgTs(msgTs)
                    .recalledAt(LocalDateTime.now())
                    .userId(yudaoUserId)
                    .build();
            rocketChatRecallRecordMapper.insert(record);
        } catch (Exception e) {
            log.warn("[RocketChat] 保存撤回记录失败 roomId={}, msgId={}", roomId, msgId, e);
        }
    }

    @Override
    public Object updateMessage(Long yudaoUserId, Integer userType, String msgId, String roomId, String text) {
        if (StrUtil.isBlank(msgId) || StrUtil.isBlank(roomId) || text == null) return null;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return null;
        if (fetchAndValidateMessageForRecall(tokenVo, msgId) == null) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/chat.update";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            Map<String, Object> body = Map.of("msgId", msgId, "roomId", roomId, "text", text);
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getBody() != null && Boolean.TRUE.equals(resp.getBody().get("success"))) {
                return resp.getBody().get("message");
            }
            return null;
        } catch (Exception e) {
            log.warn("[RocketChat] chat.update 失败 msgId={}, roomId={}", msgId, roomId, e);
            return null;
        }
    }

    @Override
    public Object getMessageReadReceipts(Long yudaoUserId, Integer userType, String messageId) {
        if (StrUtil.isBlank(messageId)) return null;
        // 撤回消息的占位 ID 在 RocketChat 中不存在，跳过查询
        if (messageId.startsWith("recall_")) return null;
        CachedReadReceipts cached = readReceiptsCache.get(messageId);
        if (cached != null) {
            long ageMs = System.currentTimeMillis() - cached.cachedAt;
            if (ageMs < READ_RECEIPTS_CACHE_SECONDS * 1000L) return cached.data;
            readReceiptsCache.remove(messageId);
        }
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/api/v1/chat.getMessageReadReceipts")
                .queryParam("messageId", messageId).build().toUriString();
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            Object data = resp.getBody();
            if (data != null) readReceiptsCache.put(messageId, new CachedReadReceipts(data, System.currentTimeMillis()));
            return data;
        } catch (Exception e) {
            log.warn("[RocketChat] chat.getMessageReadReceipts 失败 messageId={}", messageId, e);
            return null;
        }
    }

    @Override
    public List<String> getHiddenRoomIds(Long yudaoUserId, Integer userType) {
        if (yudaoUserId == null) return List.of();
        RocketChatHiddenRoomsDO row = rocketChatHiddenRoomsMapper.selectByUserId(yudaoUserId);
        if (row == null || StrUtil.isBlank(row.getRids())) return List.of();
        try {
            List<String> list = JsonUtils.parseArray(row.getRids(), String.class);
            return list != null ? list : List.of();
        } catch (Exception e) {
            log.warn("[RocketChat] 解析 hidden rids JSON 失败 userId={}", yudaoUserId, e);
            return List.of();
        }
    }

    @Override
    public void setHiddenRoomIds(Long yudaoUserId, Integer userType, List<String> rids) {
        if (yudaoUserId == null) return;
        String ridsJson = (rids != null && !rids.isEmpty()) ? toJsonString(rids) : "[]";
        RocketChatHiddenRoomsDO existing = rocketChatHiddenRoomsMapper.selectByUserId(yudaoUserId);
        if (existing != null) {
            existing.setRids(ridsJson);
            rocketChatHiddenRoomsMapper.updateById(existing);
        } else {
            RocketChatHiddenRoomsDO insert = RocketChatHiddenRoomsDO.builder()
                    .userId(yudaoUserId)
                    .rids(ridsJson)
                    .build();
            rocketChatHiddenRoomsMapper.insert(insert);
        }
    }

    @Override
    public Map<String, String> getDrafts(Long yudaoUserId, Integer userType) {
        if (yudaoUserId == null) return Map.of();
        RocketChatUserDraftsDO row = rocketChatUserDraftsMapper.selectByUserId(yudaoUserId);
        if (row == null || StrUtil.isBlank(row.getDrafts())) return Map.of();
        try {
            Map<String, String> map = JsonUtils.parseObject(row.getDrafts(), new TypeReference<Map<String, String>>() {});
            return map != null ? map : Map.of();
        } catch (Exception e) {
            log.warn("[RocketChat] 解析 drafts JSON 失败 userId={}", yudaoUserId, e);
            return Map.of();
        }
    }

    @Override
    public void setDrafts(Long yudaoUserId, Integer userType, Map<String, String> drafts) {
        if (yudaoUserId == null) return;
        String draftsJson = (drafts != null && !drafts.isEmpty()) ? toJsonString(drafts) : "{}";
        RocketChatUserDraftsDO existing = rocketChatUserDraftsMapper.selectByUserId(yudaoUserId);
        if (existing != null) {
            existing.setDrafts(draftsJson);
            rocketChatUserDraftsMapper.updateById(existing);
        } else {
            RocketChatUserDraftsDO insert = RocketChatUserDraftsDO.builder()
                    .userId(yudaoUserId)
                    .drafts(draftsJson)
                    .build();
            rocketChatUserDraftsMapper.insert(insert);
        }
    }

    @Override
    public String getRecallPlaceholdersJson(Long yudaoUserId, Integer userType) {
        if (yudaoUserId == null) return "{}";
        RocketChatRecallPlaceholdersDO row = rocketChatRecallPlaceholdersMapper.selectByUserId(yudaoUserId);
        if (row == null || StrUtil.isBlank(row.getPlaceholders())) return "{}";
        return row.getPlaceholders();
    }

    @Override
    public void setRecallPlaceholdersJson(Long yudaoUserId, Integer userType, String placeholdersJson) {
        if (yudaoUserId == null) return;
        String json = StrUtil.isNotBlank(placeholdersJson) ? placeholdersJson : "{}";
        RocketChatRecallPlaceholdersDO existing = rocketChatRecallPlaceholdersMapper.selectByUserId(yudaoUserId);
        if (existing != null) {
            existing.setPlaceholders(json);
            rocketChatRecallPlaceholdersMapper.updateById(existing);
        } else {
            RocketChatRecallPlaceholdersDO insert = RocketChatRecallPlaceholdersDO.builder()
                    .userId(yudaoUserId)
                    .placeholders(json)
                    .build();
            rocketChatRecallPlaceholdersMapper.insert(insert);
        }
    }

    @Override
    public void setPushNotificationsPreference(Long yudaoUserId, Integer userType, boolean enabled) {
        if (!checkConfig()) return;
        // 仅当用户已有 RC 账号时同步，不因改设置而提前创建 RC 账号（公司场景：RC 账号在首次聊天时自动创建）
        RocketChatUserDO mapping = rocketChatUserMapper.selectByUserIdAndUserType(yudaoUserId, userType);
        if (mapping == null) return;
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null) return;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/users.setPreferences";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        String pushValue = enabled ? "all" : "nothing";
        Map<String, Object> body = Map.of("data", Map.of("pushNotifications", pushValue));
        try {
            HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || !Boolean.TRUE.equals(resp.getBody() != null ? resp.getBody().get("success") : null)) {
                log.warn("[RocketChat] users.setPreferences pushNotifications 失败 userId={}, enabled={}, resp={}",
                        yudaoUserId, enabled, resp.getBody());
            }
        } catch (Exception e) {
            log.warn("[RocketChat] users.setPreferences pushNotifications 异常 userId={}, enabled={}", yudaoUserId, enabled, e);
        }
    }
}
