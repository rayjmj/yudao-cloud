package cn.iocoder.yudao.module.bpm.dal.mysql.report;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportCommentDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 汇报评论 Mapper
 */
@Mapper
public interface BpmReportCommentMapper extends BaseMapperX<BpmReportCommentDO> {

    default List<BpmReportCommentDO> selectListByReportId(Long reportId) {
        return selectList(new LambdaQueryWrapperX<BpmReportCommentDO>()
                .eq(BpmReportCommentDO::getReportId, reportId)
                .orderByAsc(BpmReportCommentDO::getId));
    }

    default Long selectCountByReportId(Long reportId) {
        return selectCount(new LambdaQueryWrapperX<BpmReportCommentDO>()
                .eq(BpmReportCommentDO::getReportId, reportId));
    }

}
