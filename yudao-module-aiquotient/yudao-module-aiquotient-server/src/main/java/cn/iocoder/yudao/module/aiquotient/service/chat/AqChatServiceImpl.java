package cn.iocoder.yudao.module.aiquotient.service.chat;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatCreateReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatDO;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatLogMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatMapper;
import cn.iocoder.yudao.module.aiquotient.dal.mysql.chat.AqChatRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_CHAT_NOT_EXISTS;
import static cn.iocoder.yudao.module.aiquotient.enums.ErrorCodeConstants.AQ_CHAT_NOT_OWNER;

@Service
@Validated
public class AqChatServiceImpl implements AqChatService {

    @Resource
    private AqChatMapper chatMapper;
    @Resource
    private AqChatRecordMapper chatRecordMapper;
    @Resource
    private AqChatLogMapper chatLogMapper;

    @Override
    public Long createChat(AqChatCreateReqVO createReqVO, Long userId) {
        AqChatDO chat = BeanUtils.toBean(createReqVO, AqChatDO.class);
        chat.setUserId(userId);
        chat.setTitleGenerated(false);
        chat.setOrigin(0);
        chatMapper.insert(chat);
        return chat.getId();
    }

    @Override
    public void updateChatTitle(Long chatId, String title, Boolean aiGenerated, Long userId) {
        validateChatBelongsToUser(chatId, userId);
        AqChatDO updateObj = new AqChatDO();
        updateObj.setId(chatId);
        updateObj.setTitle(title);
        updateObj.setTitleGenerated(aiGenerated);
        chatMapper.updateById(updateObj);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteChat(Long chatId, Long userId) {
        validateChatBelongsToUser(chatId, userId);
        chatMapper.deleteById(chatId);
        chatRecordMapper.deleteByChatId(chatId);
        chatLogMapper.deleteByChatId(chatId);
    }

    @Override
    public AqChatDO getChat(Long chatId) {
        return chatMapper.selectById(chatId);
    }

    @Override
    public AqChatDO validateChatBelongsToUser(Long chatId, Long userId) {
        AqChatDO chat = chatMapper.selectById(chatId);
        if (chat == null) {
            throw exception(AQ_CHAT_NOT_EXISTS);
        }
        if (!chat.getUserId().equals(userId)) {
            throw exception(AQ_CHAT_NOT_OWNER);
        }
        return chat;
    }

    @Override
    public List<AqChatDO> getChatList(Long userId, Long datasourceId) {
        return chatMapper.selectListByUserIdAndDatasourceId(userId, datasourceId);
    }

}
