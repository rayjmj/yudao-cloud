package cn.iocoder.yudao.module.system.dal.mysql.im;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.im.SystemImCallDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * IM 私聊/群聊通话记录 Mapper
 *
 * @author yudao
 */
@Mapper
public interface SystemImCallMapper extends BaseMapperX<SystemImCallDO> {

    default List<SystemImCallDO> selectByConversationId(String conversationId, Long tenantId) {
        return selectByConversationId(conversationId, tenantId, null);
    }

    /**
     * 按会话查询通话记录（支持条数限制，用于分页/防滥用）
     *
     * @param limit 最大条数，null 表示不限制（内部接口慎用）
     */
    default List<SystemImCallDO> selectByConversationId(String conversationId, Long tenantId, Integer limit) {
        LambdaQueryWrapperX<SystemImCallDO> wrapper = new LambdaQueryWrapperX<SystemImCallDO>()
                .eq(SystemImCallDO::getConversationId, conversationId)
                .eqIfPresent(SystemImCallDO::getTenantId, tenantId)
                .orderByDesc(SystemImCallDO::getCreateTime);
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + Math.min(limit, 500));
        }
        return selectList(wrapper);
    }

    default SystemImCallDO selectByIdAndTenantId(Long id, Long tenantId) {
        return selectOne(new LambdaQueryWrapperX<SystemImCallDO>()
                .eq(SystemImCallDO::getId, id)
                .eqIfPresent(SystemImCallDO::getTenantId, tenantId));
    }
}

