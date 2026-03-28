package cn.iocoder.yudao.module.system.dal.mysql.im;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.im.SystemImCallDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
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

    /**
     * 查询超时未接的 RINGING 通话（create_time 早于指定时间）
     *
     * @param tenantId  租户ID，null 时不过滤
     * @param beforeTime 时间阈值
     */
    default List<SystemImCallDO> selectRingingOlderThan(Long tenantId, LocalDateTime beforeTime) {
        return selectList(new LambdaQueryWrapperX<SystemImCallDO>()
                .eq(SystemImCallDO::getStatus, "RINGING")
                .eqIfPresent(SystemImCallDO::getTenantId, tenantId)
                .lt(SystemImCallDO::getCreateTime, beforeTime));
    }

    /**
     * 查询指定用户的待接来电（状态为 RINGING 且 calleeId 匹配）
     *
     * @param calleeId 被叫用户ID
     * @param tenantId 租户ID
     */
    default List<SystemImCallDO> selectPendingCalls(Long calleeId, Long tenantId) {
        return selectList(new LambdaQueryWrapperX<SystemImCallDO>()
                .eq(SystemImCallDO::getStatus, "RINGING")
                .eq(SystemImCallDO::getCalleeId, calleeId)
                .eqIfPresent(SystemImCallDO::getTenantId, tenantId)
                .orderByDesc(SystemImCallDO::getCreateTime)
                .last("LIMIT 10"));
    }
}

