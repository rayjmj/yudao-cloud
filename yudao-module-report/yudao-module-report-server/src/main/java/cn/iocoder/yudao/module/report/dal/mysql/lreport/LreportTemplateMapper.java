package cn.iocoder.yudao.module.report.dal.mysql.lreport;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.report.dal.dataobject.lreport.LreportTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface LreportTemplateMapper extends BaseMapperX<LreportTemplateDO> {

    /** 按 path 查询（租户隔离由 MyBatis-Plus 租户插件自动注入） */
    default LreportTemplateDO selectByPath(String path) {
        return selectOne(new LambdaQueryWrapperX<LreportTemplateDO>()
                .eq(LreportTemplateDO::getPath, path));
    }

    /** 查询租户内所有报表（按更新时间倒序） */
    default List<LreportTemplateDO> selectList(String keyword, String visibility, String creator) {
        return selectList(new LambdaQueryWrapperX<LreportTemplateDO>()
                .likeIfPresent(LreportTemplateDO::getName, keyword)
                .eqIfPresent(LreportTemplateDO::getVisibility, visibility)
                .eqIfPresent(LreportTemplateDO::getCreator, creator)
                .orderByDesc(LreportTemplateDO::getUpdateTime));
    }

    /** 查询当前用户有权查看的报表（public 或自己创建的） */
    default List<LreportTemplateDO> selectVisibleList(String userId) {
        return selectList(new LambdaQueryWrapperX<LreportTemplateDO>()
                .and(w -> w
                        .eq(LreportTemplateDO::getVisibility, "public")
                        .or()
                        .eq(LreportTemplateDO::getCreator, userId))
                .orderByDesc(LreportTemplateDO::getUpdateTime));
    }
}
