package cn.iocoder.yudao.module.bpm.dal.mysql.report;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.bpm.controller.admin.report.vo.BpmReportPageReqVO;
import cn.iocoder.yudao.module.bpm.dal.dataobject.report.BpmReportDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 汇报记录 Mapper
 */
@Mapper
public interface BpmReportMapper extends BaseMapperX<BpmReportDO> {

    default PageResult<BpmReportDO> selectPage(BpmReportPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmReportDO>()
                .eqIfPresent(BpmReportDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(BpmReportDO::getUserId, reqVO.getUserId())
                .eqIfPresent(BpmReportDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BpmReportDO::getReportDate, reqVO.getReportDateStart(), reqVO.getReportDateEnd())
                .orderByDesc(BpmReportDO::getId));
    }

    default PageResult<BpmReportDO> selectPageByUserId(Long userId, BpmReportPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmReportDO>()
                .eq(BpmReportDO::getUserId, userId)
                .eqIfPresent(BpmReportDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(BpmReportDO::getStatus, reqVO.getStatus())
                .orderByDesc(BpmReportDO::getId));
    }

}
