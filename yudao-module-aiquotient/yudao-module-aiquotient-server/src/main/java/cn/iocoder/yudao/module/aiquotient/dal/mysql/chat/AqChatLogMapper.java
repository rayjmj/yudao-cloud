package cn.iocoder.yudao.module.aiquotient.dal.mysql.chat;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.aiquotient.controller.admin.chat.vo.AqChatLogPageReqVO;
import cn.iocoder.yudao.module.aiquotient.dal.dataobject.chat.AqChatLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface AqChatLogMapper extends BaseMapperX<AqChatLogDO> {

    default PageResult<AqChatLogDO> selectPage(AqChatLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AqChatLogDO>()
                .eqIfPresent(AqChatLogDO::getRecordId, reqVO.getRecordId())
                .eqIfPresent(AqChatLogDO::getChatId, reqVO.getChatId())
                .eqIfPresent(AqChatLogDO::getOperation, reqVO.getOperation())
                .eqIfPresent(AqChatLogDO::getHasError, reqVO.getHasError())
                .orderByDesc(AqChatLogDO::getId));
    }

    default List<AqChatLogDO> selectListByRecordId(Long recordId) {
        return selectList(new LambdaQueryWrapperX<AqChatLogDO>()
                .eq(AqChatLogDO::getRecordId, recordId)
                .orderByAsc(AqChatLogDO::getId));
    }

    default void deleteByRecordId(Long recordId) {
        delete(AqChatLogDO::getRecordId, recordId);
    }

    default void deleteByChatId(Long chatId) {
        delete(AqChatLogDO::getChatId, chatId);
    }

}
