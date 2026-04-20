package cn.iocoder.yudao.module.report.dal.mysql.lreport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportFolderDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface LreportFolderMapper extends BaseMapperX<LreportFolderDO> {

    default List<LreportFolderDO> selectAll() {
        return selectList(new LambdaQueryWrapperX<LreportFolderDO>()
                .orderByAsc(LreportFolderDO::getParentId)
                .orderByAsc(LreportFolderDO::getSort));
    }
}
