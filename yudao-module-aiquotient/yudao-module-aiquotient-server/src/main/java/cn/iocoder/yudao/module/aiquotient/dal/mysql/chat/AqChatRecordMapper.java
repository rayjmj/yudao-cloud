package cn.iocoder.yudao.module.aiquotient.dal.mysql.chat;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatRecordPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AqChatRecordMapper extends BaseMapperX<AqChatRecordDO> {

    default List<AqChatRecordDO> selectListByChatId(Long chatId) {
        return selectList(new LambdaQueryWrapperX<AqChatRecordDO>()
                .eq(AqChatRecordDO::getChatId, chatId)
                .orderByAsc(AqChatRecordDO::getId));
    }

    default List<AqChatRecordDO> selectRecentByChatId(Long chatId, int limit) {
        return selectList(new LambdaQueryWrapperX<AqChatRecordDO>()
                .eq(AqChatRecordDO::getChatId, chatId)
                .eq(AqChatRecordDO::getFinished, true)
                .orderByDesc(AqChatRecordDO::getId)
                .last("LIMIT " + limit));
    }

    default PageResult<AqChatRecordDO> selectPage(AqChatRecordPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqChatRecordDO>()
                .eqIfPresent(AqChatRecordDO::getChatId, reqVO.getChatId())
                .eqIfPresent(AqChatRecordDO::getUserId, reqVO.getUserId())
                .orderByDesc(AqChatRecordDO::getId));
    }

    default void deleteByChatId(Long chatId) {
        delete(AqChatRecordDO::getChatId, chatId);
    }

}
