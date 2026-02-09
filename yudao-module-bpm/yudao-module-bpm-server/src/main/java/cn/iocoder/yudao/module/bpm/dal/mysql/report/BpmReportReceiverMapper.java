package cn.iocoder.yudao.module.bpm.dal.mysql.report;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportReceiverDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 汇报接收人 Mapper
 */
@Mapper
public interface BpmReportReceiverMapper extends BaseMapperX<BpmReportReceiverDO> {

    default List<BpmReportReceiverDO> selectListByReportId(Long reportId) {
        return selectList(new LambdaQueryWrapperX<BpmReportReceiverDO>()
                .eq(BpmReportReceiverDO::getReportId, reportId));
    }

    default List<BpmReportReceiverDO> selectListByUserId(Long userId) {
        return selectList(new LambdaQueryWrapperX<BpmReportReceiverDO>()
                .eq(BpmReportReceiverDO::getUserId, userId));
    }

    default BpmReportReceiverDO selectByReportIdAndUserId(Long reportId, Long userId) {
        return selectOne(new LambdaQueryWrapperX<BpmReportReceiverDO>()
                .eq(BpmReportReceiverDO::getReportId, reportId)
                .eq(BpmReportReceiverDO::getUserId, userId));
    }

    default void deleteByReportId(Long reportId) {
        delete(new LambdaQueryWrapperX<BpmReportReceiverDO>()
                .eq(BpmReportReceiverDO::getReportId, reportId));
    }

}
