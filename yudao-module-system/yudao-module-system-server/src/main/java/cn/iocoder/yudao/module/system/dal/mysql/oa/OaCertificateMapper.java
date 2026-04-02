package cn.iocoder.yudao.module.system.dal.mysql.oa;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.oa.OaCertificateDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OaCertificateMapper extends BaseMapperX<OaCertificateDO> {
    default PageResult<OaCertificateDO> selectPage(Integer pageNo, Integer pageSize, String name, Integer status) {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(pageNo);
        pageParam.setPageSize(pageSize);
        return selectPage(pageParam, new LambdaQueryWrapperX<OaCertificateDO>()
                .likeIfPresent(OaCertificateDO::getName, name)
                .eqIfPresent(OaCertificateDO::getStatus, status)
                .orderByDesc(OaCertificateDO::getId));
    }
}
