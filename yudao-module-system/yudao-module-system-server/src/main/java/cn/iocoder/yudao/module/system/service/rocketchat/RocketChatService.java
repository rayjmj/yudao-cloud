package cn.iocoder.yudao.module.system.service.rocketchat;

import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatDmRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupAnnouncementSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupUserSettingsRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatGroupUserSettingsSaveReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatInitRespVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatProxyReqVO;
import cn.iocoder.yudao.module.system.controller.admin.rocketchat.vo.RocketChatTokenRespVO;

import java.util.List;
import java.util.Map;

/**
 * Rocket.Chat 集成 Service 接口
 *
 * @author yudao
 */
public interface RocketChatService {

    /**
     * 获取当前登录用户对应的 RC 登录 Token（若未绑定则自动创建 RC 用户并绑定）
     *
     * @param yudaoUserId 用户 ID
     * @param userType    用户类型
     * @return authToken、userId、serverUrl，未启用或失败时返回 null
     */
    RocketChatTokenRespVO getOrCreateToken(Long yudaoUserId, Integer userType);

    /**
     * 获取会话列表（subscriptions.get），带缓存减少 RC 请求
     * @param forceRefresh true 时跳过缓存，用于 WebSocket 触发后的即时刷新
     */
    List<Map<String, Object>> getSubscriptions(Long yudaoUserId, Integer userType, boolean forceRefresh);

    /**
     * 客户端发送消息后通知，更新 lastMessage 缓存，下次会话列表可立即展示
     */
    void updateLastMessageCache(Long yudaoUserId, Integer userType, String roomId, String msg, Object ts);

    /**
     * IM 聚合初始化：一次返回 token、subscriptions、roomSettings、groupDisplayNames，减少 App 端多次请求
     *
     * @param yudaoUserId 用户 ID
     * @param userType    用户类型
     * @return 聚合数据，未启用时返回 null
     */
    RocketChatInitRespVO getImInit(Long yudaoUserId, Integer userType);

    /**
     * 代理请求 Rocket.Chat API（Web 端免 CORS）
     *
     * @param yudaoUserId 用户 ID
     * @param userType    用户类型
     * @param req         请求 path、method、params
     * @return RC 接口原始响应 body，失败返回 null
     */
    Object proxy(Long yudaoUserId, Integer userType, RocketChatProxyReqVO req);

    /**
     * 发起私聊：自动确保双方都有 RC 账号，然后创建 DM 房间
     *
     * @param currentUserId 当前登录用户 ID
     * @param targetUserId  目标用户 ID
     * @param userType      用户类型
     * @return DM 房间信息（roomId、displayName），失败返回 null
     */
    RocketChatDmRespVO createDm(Long currentUserId, Long targetUserId, Integer userType);

    /**
     * 发起群聊：确保当前用户及所有成员在 RC 中有账号，然后调用 groups.create 创建群组
     *
     * @param currentUserId  当前登录用户 ID（创建者）
     * @param groupName      群名称，可为空则默认「群聊」
     * @param memberUserIds  成员用户 ID 列表（不包含创建者）
     * @param userType       用户类型
     * @return 群房间 roomId、name，失败返回 null
     */
    RocketChatGroupRespVO createGroup(Long currentUserId, String groupName, List<Long> memberUserIds, Integer userType);

    /**
     * 获取群组展示名（创建时保存的「群聊」或用户输入的名称），用于会话列表等展示
     *
     * @param roomIds 群房间 ID 列表
     * @return roomId -> displayName，仅包含有存储的
     */
    Map<String, String> getGroupDisplayNames(List<String> roomIds);

    /**
     * 群组信息（groups.info）
     */
    Map<String, Object> getGroupInfo(Long yudaoUserId, Integer userType, String roomId);

    /**
     * 群/频道成员列表（p=groups.members，c=channels.members）
     *
     * @param roomType p=群聊，c=频道，null=先尝试 groups 再 channels
     */
    Map<String, Object> getGroupMembers(Long yudaoUserId, Integer userType, String roomId, String roomType);

    /**
     * 修改群名称（展示名存本地，RC 侧用新 slug 重命名）
     */
    boolean renameGroup(Long yudaoUserId, Integer userType, String roomId, String newDisplayName);

    /**
     * 解散/删除群（rooms.delete）
     */
    boolean deleteGroup(Long yudaoUserId, Integer userType, String roomId);

    /**
     * 邀请用户加入群聊（groups.invite，自动为被邀请人创建 RC 账号）
     *
     * @param roomId         群房间 ID
     * @param memberUserIds  被邀请的用户 ID 列表
     * @return 是否全部邀请成功
     */
    boolean inviteToGroup(Long yudaoUserId, Integer userType, String roomId, List<Long> memberUserIds);

    /**
     * 上传文件到 RC 房间（代理 rooms.upload）
     *
     * @param yudaoUserId 当前登录用户 ID
     * @param userType    用户类型
     * @param roomId      RC 房间 ID
     * @param fileName    文件名
     * @param contentType 文件 MIME 类型
     * @param fileBytes   文件字节
     * @param description 可选描述（发送时作为消息文本）
     * @return RC 原始响应，失败返回 null
     */
    Object uploadFile(Long yudaoUserId, Integer userType, String roomId,
                      String fileName, String contentType, byte[] fileBytes, String description);

    /**
     * 代理下载 RC 文件（附带 RC 认证，解决浏览器跨域/鉴权问题）
     *
     * @param yudaoUserId 当前登录用户 ID
     * @param userType    用户类型
     * @param rcFilePath  RC 文件路径，如 /file-upload/abc/image.jpg
     * @return 包含 byte[]、contentType、fileName 的结果，失败返回 null
     */
    FileProxyResult proxyFile(Long yudaoUserId, Integer userType, String rcFilePath);

    /**
     * 获取当前用户在某群内的设置（免打扰、置顶、保存到通讯录、备注、本群昵称）
     */
    RocketChatGroupUserSettingsRespVO getGroupUserSettings(Long yudaoUserId, Integer userType, String roomId);

    /**
     * 保存当前用户在某群内的设置
     */
    void saveGroupUserSettings(Long yudaoUserId, Integer userType, String roomId, RocketChatGroupUserSettingsSaveReqVO req);

    /**
     * 批量获取当前用户在各房间的设置（用于消息列表置顶排序、免打扰图标）
     *
     * @param roomIds 房间 ID 列表
     * @return roomId -> 设置（mute、pin、remind 等）
     */
    java.util.Map<String, RocketChatGroupUserSettingsRespVO> getBatchUserSettings(Long yudaoUserId, Integer userType, java.util.List<String> roomIds);

    /**
     * 获取群公告
     *
     * @param roomId RC 群房间 ID
     * @return 群公告内容，未设置时 announcement 为空字符串
     */
    RocketChatGroupAnnouncementRespVO getGroupAnnouncement(Long yudaoUserId, Integer userType, String roomId);

    /**
     * 设置群公告
     *
     * @param roomId RC 群房间 ID
     * @param req    公告内容
     * @return 是否成功
     */
    boolean setGroupAnnouncement(Long yudaoUserId, Integer userType, String roomId, RocketChatGroupAnnouncementSaveReqVO req);

    /**
     * 发送自定义类型消息到 RC 房间（如 call_rejected）
     * 用于后端统一推送通话状态，主叫端订阅后可停止响铃并展示对应文案。
     *
     * @param yudaoUserId 发送方用户 ID（消息将以该用户身份发送）
     * @param userType    用户类型
     * @param roomId      RC 房间 ID（rid）
     * @param msgType     消息类型（t 字段），如 call_rejected
     * @param msgText     消息文本（msg 字段），可为空
     * @param extra       扩展数据（extra 字段）
     * @return 是否发送成功
     */
    boolean sendCustomMessage(Long yudaoUserId, Integer userType, String roomId,
                             String msgType, String msgText, Map<String, Object> extra);

    /**
     * 撤回/删除消息（chat.delete，仅本人消息可撤回）
     *
     * @param msgId    消息 ID
     * @param roomId   房间 ID
     * @return 是否成功
     */
    Boolean deleteMessage(Long yudaoUserId, Integer userType, String msgId, String roomId);

    /**
     * 编辑消息（chat.update）
     *
     * @param msgId    消息 ID
     * @param roomId   房间 ID
     * @param text     新内容
     * @return RC 返回的 message 对象，失败返回 null
     */
    Object updateMessage(Long yudaoUserId, Integer userType, String msgId, String roomId, String text);

    /**
     * 获取消息已读回执（chat.getMessageReadReceipts）
     *
     * @param messageId RC 消息 ID
     * @return RC 原始响应（含 receipts 列表），失败返回 null
     */
    Object getMessageReadReceipts(Long yudaoUserId, Integer userType, String messageId);

    /**
     * 获取当前用户「不显示」的会话 roomId 列表（与 App 同步，保证 iOS/Android 一致）
     */
    List<String> getHiddenRoomIds(Long yudaoUserId, Integer userType);

    /**
     * 保存当前用户「不显示」的会话列表（全量覆盖）
     */
    void setHiddenRoomIds(Long yudaoUserId, Integer userType, List<String> rids);

    /**
     * 获取当前用户 IM 草稿（roomId/new:userId -> 文案）
     */
    Map<String, String> getDrafts(Long yudaoUserId, Integer userType);

    /**
     * 保存当前用户 IM 草稿（全量覆盖）
     */
    void setDrafts(Long yudaoUserId, Integer userType, Map<String, String> drafts);

    /**
     * 获取当前用户撤回占位（roomId -> 占位列表 JSON）
     */
    String getRecallPlaceholdersJson(Long yudaoUserId, Integer userType);

    /**
     * 保存当前用户撤回占位（全量覆盖，传入 JSON 字符串）
     */
    void setRecallPlaceholdersJson(Long yudaoUserId, Integer userType, String placeholdersJson);

    /**
     * 同步 IM 推送偏好到 Rocket.Chat（users.setPreferences pushNotifications）
     * 当用户在 App 设置页关闭/开启「IM 聊天」推送时，后端保存偏好后调用此方法，使 RC 侧生效。
     *
     * @param yudaoUserId 用户 ID
     * @param userType    用户类型
     * @param enabled     true=接收所有 IM 推送（all），false=不接收 IM 推送（nothing）
     */
    void setPushNotificationsPreference(Long yudaoUserId, Integer userType, boolean enabled);

    /** 文件代理下载结果 */
    class FileProxyResult {
        private byte[] data;
        private String contentType;
        private String fileName;

        public FileProxyResult(byte[] data, String contentType, String fileName) {
            this.data = data;
            this.contentType = contentType;
            this.fileName = fileName;
        }
        public byte[] getData() { return data; }
        public String getContentType() { return contentType; }
        public String getFileName() { return fileName; }
    }
}
