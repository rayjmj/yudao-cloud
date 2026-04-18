package cn.iocoder.yudao.module.databi.dal.mysql.alert;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.alert.AlertLogDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AlertLogMapper extends BaseMapperX<AlertLogDO> {
}
