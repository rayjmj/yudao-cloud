package cn.iocoder.yudao.module.databi.dal.mysql.datasource;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.module.databi.dal.dataobject.datasource.DatasourceDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DatasourceMapper extends BaseMapperX<DatasourceDO> {
}
