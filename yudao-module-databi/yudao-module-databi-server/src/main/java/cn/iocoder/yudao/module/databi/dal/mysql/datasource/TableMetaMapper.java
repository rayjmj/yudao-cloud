package cn.iocoder.yudao.module.databi.dal.mysql.datasource;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.TableMetaDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TableMetaMapper extends BaseMapperX<TableMetaDO> {
}
