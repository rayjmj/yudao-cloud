package cn.iocoder.yudao.module.databi.dal.mysql.audit;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.databi.controller.admin.audit.vo.AuditLogPageReqVO;
import cn.iocoder.yudao.module.databi.dal.dataobject.audit.AuditLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuditLogMapper extends BaseMapperX<AuditLogDO> {

    default PageResult<AuditLogDO> selectPage(AuditLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AuditLogDO>()
                .eqIfPresent(AuditLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(AuditLogDO::getResourceType, reqVO.getResourceType())
                .eqIfPresent(AuditLogDO::getAction, reqVO.getAction())
                .betweenIfPresent(AuditLogDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(AuditLogDO::getId));
    }

}
