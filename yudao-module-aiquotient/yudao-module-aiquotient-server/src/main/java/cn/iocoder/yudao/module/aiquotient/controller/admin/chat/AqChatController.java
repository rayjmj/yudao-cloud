package cn.iocoder.yudao.module.aiquotient.controller.admin.chat;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatCreateReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatLogPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatRecordPageReqVO;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatRespVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatLogDO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatRecordDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatLogMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatRecordMapper;
import cn.iocoder.yudao.module.aiquotient.service.chat.AqChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 智能问数会话")
@RestController
@RequestMapping("/aiquotient/chat")
@Validated
public class AqChatController {

    @Resource
    private AqChatService chatService;

    @Resource
    private AqChatRecordMapper chatRecordMapper;

    @Resource
    private AqChatMapper chatMapper;

    @Resource
    private AqChatLogMapper chatLogMapper;

    @PostMapping("/create")
    @Operation(summary = "创建会话")
    public CommonResult<Long> createChat(@Valid @RequestBody AqChatCreateReqVO createReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        return success(chatService.createChat(createReqVO, userId));
    }

    @PutMapping("/rename")
    @Operation(summary = "重命名会话")
    public CommonResult<Boolean> renameChat(@RequestBody java.util.Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        String title = (String) body.get("title");
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        chatService.updateChatTitle(id, title, false, userId);
        return success(true);
    }

    @PutMapping("/pin")
    @Operation(summary = "置顶/取消置顶会话")
    public CommonResult<Boolean> pinChat(@RequestBody java.util.Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        Boolean pinned = (Boolean) body.get("pinned");
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        chatService.validateChatBelongsToUser(id, userId);
        AqChatDO updateObj = new AqChatDO();
        updateObj.setId(id);
        updateObj.setPinned(pinned);
        chatMapper.updateById(updateObj);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除会话")
    @Parameter(name = "id", description = "会话编号", required = true)
    public CommonResult<Boolean> deleteChat(@RequestParam("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        chatService.deleteChat(id, userId);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得会话列表")
    @Parameter(name = "datasourceId", description = "数据源编号")
    public CommonResult<List<AqChatRespVO>> getChatList(
            @RequestParam(value = "datasourceId", required = false) Long datasourceId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<AqChatDO> list = chatService.getChatList(userId, datasourceId);
        return success(BeanUtils.toBean(list, AqChatRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得会话详情")
    @Parameter(name = "id", description = "会话编号", required = true)
    public CommonResult<AqChatRespVO> getChat(@RequestParam("id") Long id) {
        AqChatDO chat = chatService.getChat(id);
        return success(BeanUtils.toBean(chat, AqChatRespVO.class));
    }

    @GetMapping("/record/list")
    @Operation(summary = "获得聊天记录列表")
    @Parameter(name = "chatId", description = "会话编号", required = true)
    public CommonResult<List<AqChatRecordDO>> getChatRecordList(@RequestParam("chatId") Long chatId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        chatService.validateChatBelongsToUser(chatId, userId);
        List<AqChatRecordDO> records = chatRecordMapper.selectListByChatId(chatId);
        return success(records);
    }

    @GetMapping("/record/page")
    @Operation(summary = "获得聊天记录分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-chat:query')")
    public CommonResult<PageResult<AqChatRecordDO>> getChatRecordPage(@Valid AqChatRecordPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        pageReqVO.setUserId(userId);
        PageResult<AqChatRecordDO> pageResult = chatRecordMapper.selectPage(pageReqVO);
        return success(pageResult);
    }

    @PutMapping("/record/feedback")
    @Operation(summary = "聊天记录反馈")
    @Parameter(name = "id", description = "记录编号", required = true)
    @Parameter(name = "feedback", description = "反馈: 1=点赞, -1=点踩", required = true)
    public CommonResult<Boolean> feedbackRecord(@RequestParam("id") Long id,
                                                 @RequestParam("feedback") Integer feedback) {
        AqChatRecordDO record = chatRecordMapper.selectById(id);
        if (record == null) {
            return CommonResult.error(1_041_004_000, "问答记录不存在");
        }
        // 验证归属
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        chatService.validateChatBelongsToUser(record.getChatId(), userId);
        // 更新反馈
        AqChatRecordDO updateObj = new AqChatRecordDO();
        updateObj.setId(id);
        updateObj.setFeedback(feedback);
        chatRecordMapper.updateById(updateObj);
        return success(true);
    }

    @GetMapping("/record/export")
    @Operation(summary = "导出聊天记录数据")
    @Parameter(name = "id", description = "记录编号", required = true)
    public CommonResult<java.util.Map<String, Object>> exportRecordData(@RequestParam("id") Long id) {
        AqChatRecordDO record = chatRecordMapper.selectById(id);
        if (record == null) {
            return CommonResult.error(1_041_004_000, "问答记录不存在");
        }
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        chatService.validateChatBelongsToUser(record.getChatId(), userId);
        java.util.Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("question", record.getQuestion());
        data.put("sql", record.getSqlText());
        data.put("sqlData", record.getSqlData());
        data.put("analysis", record.getAnalysis());
        data.put("predict", record.getPredict());
        data.put("chartConfig", record.getChartConfig());
        return success(data);
    }

    // ==================== 审计日志 ====================

    @GetMapping("/log/page")
    @Operation(summary = "获得审计日志分页")
    @PreAuthorize("@ss.hasPermission('ai:aq-chat:query')")
    public CommonResult<PageResult<AqChatLogDO>> getChatLogPage(@Valid AqChatLogPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        // 非管理员只能查自己的会话日志：先验证 chatId 归属
        if (pageReqVO.getChatId() != null) {
            chatService.validateChatBelongsToUser(pageReqVO.getChatId(), userId);
        } else {
            // 未指定 chatId 时，限定只返回当前用户的记录（通过 recordId 关联校验）
            if (pageReqVO.getRecordId() != null) {
                AqChatRecordDO record = chatRecordMapper.selectById(pageReqVO.getRecordId());
                if (record != null) {
                    chatService.validateChatBelongsToUser(record.getChatId(), userId);
                }
            }
        }
        PageResult<AqChatLogDO> pageResult = chatLogMapper.selectPage(pageReqVO);
        return success(pageResult);
    }

    @GetMapping("/log/list")
    @Operation(summary = "获得指定记录的审计日志列表")
    @Parameter(name = "recordId", description = "记录编号", required = true)
    public CommonResult<List<AqChatLogDO>> getChatLogListByRecordId(@RequestParam("recordId") Long recordId) {
        List<AqChatLogDO> logs = chatLogMapper.selectListByRecordId(recordId);
        return success(logs);
    }

}
