package cn.iocoder.yudao.module.report.dal.mysql.lreport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportShareDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface LreportShareMapper extends BaseMapperX<LreportShareDO> {

    default LreportShareDO selectByToken(String token) {
        return selectOne(new LambdaQueryWrapperX<LreportShareDO>()
                .eq(LreportShareDO::getToken, token)
                .eq(LreportShareDO::getDeleted, false));
    }

    default List<LreportShareDO> selectByTemplateId(Long templateId) {
        return selectList(new LambdaQueryWrapperX<LreportShareDO>()
                .eq(LreportShareDO::getTemplateId, templateId)
                .eq(LreportShareDO::getDeleted, false)
                .orderByDesc(LreportShareDO::getCreateTime));
    }

    @Update("UPDATE lreport_share SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);
}
