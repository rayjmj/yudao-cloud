package cn.iocoder.yudao.module.system.controller.admin.rocketchat;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatDmRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatInitRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupCreateReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupInviteReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupUserSettingsRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupUserSettingsSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatHiddenRoomsSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatDraftsSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatProxyReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatRecallPlaceholdersSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatTokenRespVO;
import cn.iocoder.yudao.module.system.service.rocketchat.RocketChatService;
import cn.iocoder.yudao.module.system.enums.ErrorCodeConstants;
import cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理后台 - Rocket.Chat 集成（获取 RC 登录 Token，供 App/Web 直连 RC；可选代理请求）
 *
 * @author yudao
 */
@Tag(name = "管理后台 - Rocket.Chat 集成")
@RestController
@RequestMapping("/system/rocket-chat")
@Validated
@Slf4j
public class RocketChatController {

    @Resource
    private RocketChatService rocketChatService;

    @GetMapping("/token")
    @Operation(summary = "获取当前用户的 Rocket.Chat 登录 Token")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:token')")
    public CommonResult<RocketChatTokenRespVO> getToken() {
        Long userId = getLoginUserId();
        RocketChatTokenRespVO vo = rocketChatService.getOrCreateToken(userId, UserTypeEnum.ADMIN.getValue());
        // 本地开发：Rocket.Chat 配置为 localhost 时，Android 模拟器无法访问（localhost 指向模拟器自身）
        // 通过请求头 X-Platform=android 识别后，将 serverUrl 替换为 10.0.2.2（Android Emulator 指向宿主机）
        if (vo != null && vo.getServerUrl() != null) {
            HttpServletRequest request = ServletUtils.getRequest();
            String platform = request != null ? request.getHeader("X-Platform") : null;
            String serverUrl = vo.getServerUrl();
            if ("android".equalsIgnoreCase(platform)
                    && (serverUrl.contains("http://localhost") || serverUrl.contains("http://127.0.0.1"))) {
                vo.setServerUrl(serverUrl
                        .replace("http://localhost", "http://10.0.2.2")
                        .replace("http://127.0.0.1", "http://10.0.2.2"));
            }
        }
        return success(vo);
    }

    @GetMapping("/init")
    @Operation(summary = "IM 聚合初始化：一次返回 token、subscriptions、roomSettings、groupDisplayNames（App 用，减少请求次数）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<RocketChatInitRespVO> getImInit() {
        Long userId = getLoginUserId();
        RocketChatInitRespVO vo = rocketChatService.getImInit(userId, UserTypeEnum.ADMIN.getValue());
        if (vo != null && vo.getToken() != null && vo.getToken().getServerUrl() != null) {
            HttpServletRequest request = ServletUtils.getRequest();
            String platform = request != null ? request.getHeader("X-Platform") : null;
            String serverUrl = vo.getToken().getServerUrl();
            if ("android".equalsIgnoreCase(platform)
                    && (serverUrl.contains("http://localhost") || serverUrl.contains("http://127.0.0.1"))) {
                vo.getToken().setServerUrl(serverUrl
                        .replace("http://localhost", "http://10.0.2.2")
                        .replace("http://127.0.0.1", "http://10.0.2.2"));
            }
        }
        return success(vo);
    }

    @PostMapping("/notify-message-sent")
    @Operation(summary = "客户端发送消息后通知，更新 lastMessage 缓存，列表返回时立即可见")
    @Parameter(name = "roomId", description = "房间 ID", required = true)
    @Parameter(name = "msg", description = "消息内容", required = true)
    @Parameter(name = "ts", description = "消息时间戳", required = false)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> notifyMessageSent(
            @RequestParam("roomId") String roomId,
            @RequestParam("msg") String msg,
            @RequestParam(value = "ts", required = false) String ts) {
        Long userId = getLoginUserId();
        rocketChatService.updateLastMessageCache(userId, UserTypeEnum.ADMIN.getValue(), roomId, msg, ts);
        return success(true);
    }

    @GetMapping("/hidden-rooms")
    @Operation(summary = "获取当前用户「不显示」的会话 roomId 列表（与 App 同步，保证 iOS/Android 一致）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<List<String>> getHiddenRoomIds() {
        Long userId = getLoginUserId();
        List<String> list = rocketChatService.getHiddenRoomIds(userId, UserTypeEnum.ADMIN.getValue());
        return success(list != null ? list : List.of());
    }

    @PutMapping("/hidden-rooms")
    @Operation(summary = "保存当前用户「不显示」的会话列表（全量覆盖）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> setHiddenRoomIds(@Valid @RequestBody RocketChatHiddenRoomsSaveReqVO req) {
        Long userId = getLoginUserId();
        List<String> rids = req.getRids() != null ? req.getRids() : List.of();
        rocketChatService.setHiddenRoomIds(userId, UserTypeEnum.ADMIN.getValue(), rids);
        return success(true);
    }

    @GetMapping("/drafts")
    @Operation(summary = "获取当前用户 IM 草稿（roomId/new:userId -> 文案）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Map<String, String>> getDrafts() {
        Long userId = getLoginUserId();
        Map<String, String> map = rocketChatService.getDrafts(userId, UserTypeEnum.ADMIN.getValue());
        return success(map != null ? map : Map.of());
    }

    @PutMapping("/drafts")
    @Operation(summary = "保存当前用户 IM 草稿（全量覆盖）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> setDrafts(@Valid @RequestBody RocketChatDraftsSaveReqVO req) {
        Long userId = getLoginUserId();
        Map<String, String> drafts = req.getDrafts() != null ? req.getDrafts() : Map.of();
        rocketChatService.setDrafts(userId, UserTypeEnum.ADMIN.getValue(), drafts);
        return success(true);
    }

    @GetMapping("/recall-placeholders")
    @Operation(summary = "获取当前用户撤回占位（JSON 字符串，key 为 roomId，value 为占位列表）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<String> getRecallPlaceholders() {
        Long userId = getLoginUserId();
        String json = rocketChatService.getRecallPlaceholdersJson(userId, UserTypeEnum.ADMIN.getValue());
        return success(json != null ? json : "{}");
    }

    @PutMapping("/recall-placeholders")
    @Operation(summary = "保存当前用户撤回占位（全量覆盖，body 为 JSON 字符串）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> setRecallPlaceholders(@Valid @RequestBody RocketChatRecallPlaceholdersSaveReqVO req) {
        Long userId = getLoginUserId();
        String json = req.getPlaceholders() != null ? req.getPlaceholders() : "{}";
        rocketChatService.setRecallPlaceholdersJson(userId, UserTypeEnum.ADMIN.getValue(), json);
        return success(true);
    }

    @GetMapping("/subscriptions")
    @Operation(summary = "获取会话列表（subscriptions.get，带 2 分钟缓存；forceRefresh=true 时跳过缓存，用于接收方即时刷新）")
    @Parameter(name = "forceRefresh", description = "是否强制跳过缓存（WebSocket subscriptions-changed 时传 true）", required = false)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<List<Map<String, Object>>> getSubscriptions(
            @RequestParam(value = "forceRefresh", required = false) Boolean forceRefresh) {
        Long userId = getLoginUserId();
        List<Map<String, Object>> list = rocketChatService.getSubscriptions(userId, UserTypeEnum.ADMIN.getValue(),
                Boolean.TRUE.equals(forceRefresh));
        return success(list);
    }

    @PostMapping("/proxy")
    @Operation(summary = "代理请求 Rocket.Chat API（Web 端免 CORS）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Object> proxy(@Valid @RequestBody RocketChatProxyReqVO req) {
        Long userId = getLoginUserId();
        Object result = rocketChatService.proxy(userId, UserTypeEnum.ADMIN.getValue(), req);
        return success(result);
    }

    @PostMapping("/create-dm")
    @Operation(summary = "发起私聊（自动为双方创建 RC 账号）")
    @Parameter(name = "targetUserId", description = "目标用户 ID", required = true, example = "2")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<RocketChatDmRespVO> createDm(@RequestParam("targetUserId") Long targetUserId) {
        Long userId = getLoginUserId();
        RocketChatDmRespVO vo = rocketChatService.createDm(userId, targetUserId, UserTypeEnum.ADMIN.getValue());
        return success(vo);
    }

    @PostMapping("/create-group")
    @Operation(summary = "发起群聊（自动为创建者及成员创建 RC 账号并建群）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<RocketChatGroupRespVO> createGroup(@Valid @RequestBody RocketChatGroupCreateReqVO req) {
        Long userId = getLoginUserId();
        String name = req.getName() != null ? req.getName().trim() : null;
        RocketChatGroupRespVO vo = rocketChatService.createGroup(userId, name, req.getMemberUserIds(), UserTypeEnum.ADMIN.getValue());
        return success(vo);
    }

    @GetMapping("/group-display-names")
    @Operation(summary = "批量获取群组展示名（会话列表展示用）")
    @Parameter(name = "roomIds", description = "群房间 ID，逗号分隔", required = true, example = "abc123,def456")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Map<String, String>> getGroupDisplayNames(@RequestParam("roomIds") String roomIds) {
        List<String> ids = roomIds != null && !roomIds.isBlank()
                ? Arrays.stream(roomIds.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct().collect(Collectors.toList())
                : List.of();
        Map<String, String> map = rocketChatService.getGroupDisplayNames(ids);
        return success(map);
    }

    @GetMapping("/group-info")
    @Operation(summary = "获取群组信息")
    @Parameter(name = "roomId", description = "群房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Object> getGroupInfo(@RequestParam("roomId") String roomId) {
        Long userId = getLoginUserId();
        Object result = rocketChatService.getGroupInfo(userId, UserTypeEnum.ADMIN.getValue(), roomId);
        return success(result);
    }

    @GetMapping("/group-members")
    @Operation(summary = "获取群/频道成员列表（p=群聊 groups.members，c=频道 channels.members）")
    @Parameter(name = "roomId", description = "房间 ID", required = true)
    @Parameter(name = "roomType", description = "房间类型：p=群聊，c=频道，不传则先尝试 groups 再 channels", required = false, example = "c")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Object> getGroupMembers(
            @RequestParam("roomId") String roomId,
            @RequestParam(value = "roomType", required = false) String roomType) {
        Long userId = getLoginUserId();
        Object result = rocketChatService.getGroupMembers(userId, UserTypeEnum.ADMIN.getValue(), roomId, roomType);
        return success(result);
    }

    @PostMapping("/group-rename")
    @Operation(summary = "修改群名称（展示名）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> renameGroup(@RequestParam("roomId") String roomId, @RequestParam("name") String name) {
        Long userId = getLoginUserId();
        boolean ok = rocketChatService.renameGroup(userId, UserTypeEnum.ADMIN.getValue(), roomId, name);
        return success(ok);
    }

    @PostMapping("/group-delete")
    @Operation(summary = "解散群聊")
    @Parameter(name = "roomId", description = "群房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> deleteGroup(@RequestParam("roomId") String roomId) {
        Long userId = getLoginUserId();
        boolean ok = rocketChatService.deleteGroup(userId, UserTypeEnum.ADMIN.getValue(), roomId);
        return success(ok);
    }

    @GetMapping("/group-user-settings")
    @Operation(summary = "获取当前用户在某群内的设置（免打扰、置顶、保存到通讯录、备注、本群昵称）")
    @Parameter(name = "roomId", description = "群房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<RocketChatGroupUserSettingsRespVO> getGroupUserSettings(@RequestParam("roomId") String roomId) {
        Long userId = getLoginUserId();
        RocketChatGroupUserSettingsRespVO vo = rocketChatService.getGroupUserSettings(userId, UserTypeEnum.ADMIN.getValue(), roomId);
        return success(vo);
    }

    @PutMapping("/group-user-settings")
    @Operation(summary = "保存当前用户在某群内的设置")
    @Parameter(name = "roomId", description = "群房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> saveGroupUserSettings(@RequestParam("roomId") String roomId,
                                                       @Valid @RequestBody RocketChatGroupUserSettingsSaveReqVO req) {
        Long userId = getLoginUserId();
        rocketChatService.saveGroupUserSettings(userId, UserTypeEnum.ADMIN.getValue(), roomId, req);
        return success(true);
    }

    @GetMapping("/user-room-settings-batch")
    @Operation(summary = "批量获取当前用户在各房间的设置（置顶、免打扰等，用于消息列表）")
    @Parameter(name = "roomIds", description = "房间 ID，逗号分隔", required = true, example = "rid1,rid2")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Map<String, RocketChatGroupUserSettingsRespVO>> getBatchUserSettings(@RequestParam("roomIds") String roomIds) {
        List<String> ids = roomIds != null && !roomIds.isBlank()
                ? Arrays.stream(roomIds.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct().collect(Collectors.toList())
                : List.of();
        Long userId = getLoginUserId();
        Map<String, RocketChatGroupUserSettingsRespVO> map = rocketChatService.getBatchUserSettings(userId, UserTypeEnum.ADMIN.getValue(), ids);
        return success(map);
    }

    @GetMapping("/group-announcement")
    @Operation(summary = "获取群公告")
    @Parameter(name = "roomId", description = "群房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<RocketChatGroupAnnouncementRespVO> getGroupAnnouncement(@RequestParam("roomId") String roomId) {
        Long userId = getLoginUserId();
        RocketChatGroupAnnouncementRespVO vo = rocketChatService.getGroupAnnouncement(userId, UserTypeEnum.ADMIN.getValue(), roomId);
        return success(vo);
    }

    @PutMapping("/group-announcement")
    @Operation(summary = "设置群公告")
    @Parameter(name = "roomId", description = "群房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> setGroupAnnouncement(@RequestParam("roomId") String roomId,
                                                      @Valid @RequestBody RocketChatGroupAnnouncementSaveReqVO req) {
        Long userId = getLoginUserId();
        boolean ok = rocketChatService.setGroupAnnouncement(userId, UserTypeEnum.ADMIN.getValue(), roomId, req);
        return success(ok);
    }

    @PostMapping("/group-invite")
    @Operation(summary = "邀请用户加入群聊")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> inviteToGroup(@Valid @RequestBody RocketChatGroupInviteReqVO req) {
        Long userId = getLoginUserId();
        boolean ok = rocketChatService.inviteToGroup(userId, UserTypeEnum.ADMIN.getValue(), req.getRoomId(), req.getMemberUserIds());
        return success(ok);
    }

    @PostMapping("/message-delete")
    @Operation(summary = "撤回/删除消息（chat.delete，仅本人消息可撤回）")
    @Parameter(name = "msgId", description = "消息 ID", required = true)
    @Parameter(name = "roomId", description = "房间 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Boolean> deleteMessage(
            @RequestParam("msgId") String msgId,
            @RequestParam("roomId") String roomId) {
        Long userId = getLoginUserId();
        Boolean ok = rocketChatService.deleteMessage(userId, UserTypeEnum.ADMIN.getValue(), msgId, roomId);
        return success(Boolean.TRUE.equals(ok));
    }

    @PostMapping("/message-update")
    @Operation(summary = "编辑消息（chat.update）")
    @Parameter(name = "msgId", description = "消息 ID", required = true)
    @Parameter(name = "roomId", description = "房间 ID", required = true)
    @Parameter(name = "text", description = "新内容", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Object> updateMessage(
            @RequestParam("msgId") String msgId,
            @RequestParam("roomId") String roomId,
            @RequestParam("text") String text) {
        Long userId = getLoginUserId();
        Object message = rocketChatService.updateMessage(userId, UserTypeEnum.ADMIN.getValue(), msgId, roomId, text);
        return success(message);
    }

    @GetMapping("/message-read-receipts")
    @Operation(summary = "获取消息已读回执（chat.getMessageReadReceipts）")
    @Parameter(name = "messageId", description = "RC 消息 ID", required = true)
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Object> getMessageReadReceipts(@RequestParam("messageId") String messageId) {
        Long userId = getLoginUserId();
        Object result = rocketChatService.getMessageReadReceipts(userId, UserTypeEnum.ADMIN.getValue(), messageId);
        return success(result);
    }

    @PostMapping("/upload")
    @Operation(summary = "上传文件到 RC 房间（代理 rooms.upload）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public CommonResult<Object> uploadFile(
            @RequestParam("roomId") String roomId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) throws IOException {
        Long userId = getLoginUserId();
        log.info("[RocketChat] upload 收到请求: userId={}, roomId={}, fileName={}, size={}, contentType={}",
                userId, roomId, file.getOriginalFilename(), file.getSize(), file.getContentType());
        // 语音消息：description 为时长（如 14"），单条最长 60 秒
        if (file.getContentType() != null && file.getContentType().toLowerCase().contains("audio")
                && StrUtil.isNotBlank(description)) {
            String numStr = description.replaceAll("[\"''秒s]", "").trim();
            if (!numStr.isEmpty()) {
                try {
                    int sec = Integer.parseInt(numStr);
                    if (sec > 60) {
                        throw ServiceExceptionUtil.exception(ErrorCodeConstants.ROCKET_CHAT_VOICE_DURATION_EXCEED);
                    }
                } catch (NumberFormatException ignored) { }
            }
        }
        Object result = rocketChatService.uploadFile(
                userId, UserTypeEnum.ADMIN.getValue(), roomId,
                file.getOriginalFilename(), file.getContentType(), file.getBytes(), description);
        log.info("[RocketChat] upload 结果: {}", result != null ? "成功" : "失败(null)");
        return success(result);
    }

    @GetMapping("/file-proxy")
    @Operation(summary = "代理下载 RC 文件（解决浏览器无法带 RC 认证头的问题）")
    @PreAuthorize("@ss.hasPermission('system:rocket-chat:proxy')")
    public ResponseEntity<byte[]> fileProxy(@RequestParam("path") String rcFilePath) {
        Long userId = getLoginUserId();
        RocketChatService.FileProxyResult result = rocketChatService.proxyFile(userId, UserTypeEnum.ADMIN.getValue(), rcFilePath);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(result.getContentType()));
        headers.set("Content-Disposition", "inline; filename=\"" + result.getFileName() + "\"");
        headers.setCacheControl("max-age=86400"); // 缓存 1 天
        return ResponseEntity.ok().headers(headers).body(result.getData());
    }
}
