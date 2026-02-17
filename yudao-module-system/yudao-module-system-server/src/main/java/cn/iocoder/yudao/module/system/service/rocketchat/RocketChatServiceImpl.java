package cn.iocoder.yudao.module.system.service.rocketchat;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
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
import cn.iocoder.yudao.module.system.dal.dataobject.rocketchat.RocketChatUserDO;
import cn.iocoder.yudao.module.system.dal.dataobject.user.AdminUserDO;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatGroupAnnouncementMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatGroupDisplayNameMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatGroupUserSettingsMapper;
import cn.iocoder.yudao.module.system.dal.mysql.rocketchat.RocketChatUserMapper;
import cn.iocoder.yudao.module.system.framework.rocketchat.config.RocketChatProperties;
import cn.iocoder.yudao.module.system.service.user.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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

    /** 群组 roomId -> 展示名（创建时用户输入或默认「群聊」），会话列表用 */
    private final Map<String, String> groupDisplayNameCache = new ConcurrentHashMap<>();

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
    private AdminUserService adminUserService;
    @Resource
    @Qualifier("rocketChatRestTemplate")
    private RestTemplate restTemplate;

    @Override
    public RocketChatTokenRespVO getOrCreateToken(Long yudaoUserId, Integer userType) {
        if (!checkConfig()) return null;
        String baseUrl = getBaseUrl();
        try {
            RocketChatUserDO mapping = rocketChatUserMapper.selectByUserIdAndUserType(yudaoUserId, userType);
            String rcUsername = ensureRcUser(yudaoUserId, userType, baseUrl, mapping);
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
        String url = baseUrl + path;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        headers.setContentType(MediaType.APPLICATION_JSON);
        try {
            if ("GET".equalsIgnoreCase(req.getMethod())) {
                if (req.getParams() != null && !req.getParams().isEmpty()) {
                    UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
                    req.getParams().forEach((k, v) -> builder.queryParam(k, v));
                    url = builder.build().toUriString();
                }
                ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
                return resp.getBody();
            } else {
                HttpEntity<Object> entity = new HttpEntity<>(req.getParams() != null ? req.getParams() : Map.of(), headers);
                ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
                return resp.getBody();
            }
        } catch (Exception e) {
            log.warn("[RocketChat] proxy 失败 path={}", req.getPath(), e);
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
            return confirmResp.getBody();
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
    public Map<String, Object> getGroupMembers(Long yudaoUserId, Integer userType, String roomId) {
        RocketChatTokenRespVO tokenVo = getOrCreateToken(yudaoUserId, userType);
        if (tokenVo == null || StrUtil.isBlank(roomId)) return null;
        String baseUrl = tokenVo.getServerUrl().replaceAll("/$", "");
        String url = baseUrl + "/api/v1/groups.members?roomId=" + roomId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", tokenVo.getAuthToken());
        headers.set("X-User-Id", tokenVo.getUserId());
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            return resp.getStatusCode().is2xxSuccessful() ? resp.getBody() : null;
        } catch (Exception e) {
            log.warn("[RocketChat] groups.members 失败 roomId={}", roomId, e);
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
     * 确保指定芋道用户在 RC 中存在，返回 RC 用户名；不存在则自动创建。
     */
    private String ensureRcUser(Long yudaoUserId, Integer userType, String baseUrl, RocketChatUserDO existingMapping) {
        String rcUsername = RC_USERNAME_PREFIX + yudaoUserId;
        if (existingMapping != null) {
            return rcUsername;
        }
        // 管理员登录
        RcLoginResult adminLogin = login(baseUrl, rocketChatProperties.getAdminUsername(), rocketChatProperties.getAdminPassword());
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
        return rcUsername;
    }

    /**
     * 向后兼容：旧调用点仍使用 3 参数签名。
     * 内部补查一次映射后再走新实现。
     */
    private String ensureRcUser(Long yudaoUserId, Integer userType, String baseUrl) {
        RocketChatUserDO mapping = rocketChatUserMapper.selectByUserIdAndUserType(yudaoUserId, userType);
        return ensureRcUser(yudaoUserId, userType, baseUrl, mapping);
    }

    /**
     * 登录失败时尝试修复：
     * - 若用户存在：用管理员把密码重置为派生密码，然后重试登录
     * - 若用户不存在：创建用户并写入映射，然后重试登录
     */
    private RcLoginResult tryRepairAndLogin(String baseUrl, Long yudaoUserId, Integer userType,
                                           String rcUsername, String derivedPassword, RocketChatUserDO mapping) {
        RcLoginResult adminLogin = login(baseUrl, rocketChatProperties.getAdminUsername(), rocketChatProperties.getAdminPassword());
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
        String url = baseUrl + "/api/v1/login";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> body = Map.of("user", user, "password", password);
        HttpEntity<String> entity = new HttpEntity<>(toJsonString(body), headers);
        try {
            ResponseEntity<Map> resp = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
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
        } catch (Exception e) {
            log.debug("[RocketChat] login 失败 user={}", user, e);
        }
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
}
