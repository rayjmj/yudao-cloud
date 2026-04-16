package cn.iocoder.yudao.module.aiquotient.service.chat;

import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatCreateReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatDO;
import jakarta.validation.Valid;

import java.util.List;

public interface AqChatService {

    Long createChat(@Valid AqChatCreateReqVO createReqVO, Long userId);

    void updateChatTitle(Long chatId, String title, Boolean aiGenerated, Long userId);

    void deleteChat(Long chatId, Long userId);

    AqChatDO getChat(Long chatId);

    AqChatDO validateChatBelongsToUser(Long chatId, Long userId);

    List<AqChatDO> getChatList(Long userId, Long datasourceId);

}
